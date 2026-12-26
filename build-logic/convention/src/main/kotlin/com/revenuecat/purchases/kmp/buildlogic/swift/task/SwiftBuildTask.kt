package com.revenuecat.purchases.kmp.buildlogic.swift.task

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import javax.inject.Inject

/**
 * Gradle task that compiles a Swift package target and produces:
 * - A static library (.a file)
 * - An Objective-C header (-Swift.h)
 * - A module.modulemap for cinterop
 */
@CacheableTask
abstract class SwiftBuildTask @Inject constructor(
    private val execOperations: ExecOperations
) : DefaultTask() {

    /** The Swift target to build (e.g. "RevenueCat") */
    @get:Input
    abstract val swiftTarget: Property<String>

    /** The Swift SDK to use (e.g. "iphonesimulator", "iphoneos") */
    @get:Input
    abstract val sdk: Property<String>

    /** The Swift triple to use (e.g. "arm64-apple-ios-simulator") */
    @get:Input
    abstract val triple: Property<String>

    /** The name of the generated header file (e.g. "RevenueCat-Swift.h") */
    @get:Input
    abstract val headerName: Property<String>

    /** The name of the static library (e.g. "libRevenueCat.a") */
    @get:Input
    abstract val libraryName: Property<String>

    /** The module name for the modulemap (e.g. "RevenueCat") */
    @get:Input
    abstract val moduleName: Property<String>

    /** The Swift build configuration ("debug" or "release") */
    @get:Input
    abstract val configuration: Property<String>

    /** The Swift package directory */
    @get:Internal
    abstract val packageDir: DirectoryProperty

    /** The Package.swift file. Tracked for cache invalidation on package structure changes. */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val packageSwiftFile: RegularFileProperty

    /** The Package.resolved file. SwiftPM writes none for packages without remote dependencies. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val packageResolvedFile: ConfigurableFileCollection

    /** The Swift target's source directory (for tracking incremental builds) */
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val targetSourceDir: DirectoryProperty

    /**
     * Source directories of cross-project Swift target dependencies. Ensures the build cache
     * is invalidated when a dependency target's source changes (e.g. RevenueCat sources
     * affecting RevenueCatUI compilation).
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val transitiveDepSourceDirs: ConfigurableFileCollection

    /** The output directory for built artifacts */
    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    /** The scratch directory for Swift */
    @get:Internal
    abstract val scratchDir: DirectoryProperty

    /** Additional Swift compiler arguments (from SwiftSettings). */
    @get:Input
    @get:Optional
    abstract val swiftSettingsArgs: ListProperty<String>

    /**
     * Header files from cross-project Swift target dependencies. When present, each header is
     * copied into [outputDir] and listed alongside the target's own header in the generated
     * `module.modulemap`. This merges the dependency types into this target's Clang module so
     * that `@class` forward declarations in the target header are resolved with full
     * `@interface` definitions, which is required for cinterop to generate usable Kotlin
     * bindings.
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val dependencyHeaders: ConfigurableFileCollection

    @TaskAction
    fun build() {
        val targetOutputDir = outputDir.get().asFile
        targetOutputDir.mkdirs()

        val scratchPath = scratchDir.get().asFile
        val sdkPath = getSdkPath(sdk.get())
        val tripleValue = triple.get()
        val targetName = swiftTarget.get()
        val configValue = configuration.get()
        val extraSwiftArgs = swiftSettingsArgs.getOrElse(emptyList())
        val buildSystemArgs = if (supportsBuildSystemOption()) {
            listOf("--build-system", LEGACY_BUILD_SYSTEM)
        } else {
            emptyList()
        }

        execOperations.exec {
            workingDir = packageDir.get().asFile
            // Avoids trying to use the iOS SDK to parse the Package.swift when building from Xcode.
            // Swift compilation still uses the correct SDK because of the -Xswiftc -sdk arguments.
            // This environment change is only scoped to this subprocess.
            environment("SDKROOT", "")
            commandLine(
                listOf("xcrun", "swift", "build") + buildSystemArgs + listOf(
                    "--target", targetName,
                    "--configuration", configValue,
                    "--triple", tripleValue,
                    "--scratch-path", scratchPath.absolutePath,
                    "--force-resolved-versions",
                    "-Xswiftc", "-sdk",
                    "-Xswiftc", sdkPath,
                    "-Xcc", "-isysroot",
                    "-Xcc", sdkPath,
                    "-Xswiftc", "-emit-objc-header",
                    "-Xswiftc", "-emit-objc-header-path",
                    "-Xswiftc", targetOutputDir.resolve(headerName.get()).absolutePath
                ) + extraSwiftArgs
            )
        }

        // Collect all .o files and create a static library with libtool
        val buildPath = scratchPath.resolve("$tripleValue/$configValue")
        val objectFiles = buildPath.resolve("$targetName.build")
            .walkTopDown()
            .filter { it.extension == "o" }
            .toList()

        if (objectFiles.isEmpty()) {
            error("No object files found in ${buildPath.resolve("$targetName.build")}")
        }

        execOperations.exec {
            commandLine(
                listOf(
                    "libtool", "-static", "-o",
                    targetOutputDir.resolve(libraryName.get()).absolutePath
                ) + objectFiles.map { it.absolutePath }
            )
        }

        // Copy dependency headers and build a modulemap that includes them before the
        // target header. This ensures that @class forward declarations for dependency types
        // are resolved with full @interface definitions from the dependency headers, which
        // is required for cinterop to generate usable Kotlin bindings.
        val depHeaderNames = mutableListOf<String>()
        for (depHeader in dependencyHeaders.files) {
            check(depHeader.exists()) {
                "Expected dependency header at ${depHeader.absolutePath} but it was not produced. " +
                    "This usually means the dependency's compileSwift task didn't emit '${depHeader.name}'."
            }
            val destName = depHeader.name
            check(destName !in depHeaderNames) {
                "Duplicate dependency header name '$destName' — two dependencies produce the same header file."
            }
            depHeader.copyTo(targetOutputDir.resolve(destName), overwrite = true)
            depHeaderNames.add(destName)
        }

        val allHeaders = depHeaderNames + headerName.get()
        val headerDirectives = allHeaders.joinToString("\n") { """    header "$it"""" }
        val modulemapContent = "module ${moduleName.get()} {\n$headerDirectives\n    export *\n}"
        targetOutputDir.resolve("module.modulemap").writeText(modulemapContent)
    }

    /**
     * Whether the installed SwiftPM understands `--build-system`.
     *
     * Swift 6.4 (Xcode 27) made `swiftbuild` the default build system. That backend ignores
     * `--triple`, so it compiles for the host (macOS) while the `-Xcc -isysroot` passed by
     * [build] still points at the Apple target SDK, and the build dies with `could not build
     * module 'Foundation'`. It also writes object files to `.build/out/Intermediates.noindex/...`
     * instead of the `<scratch>/<triple>/<configuration>` layout [build] collects from.
     * Pinning the `native` build system keeps both behaviours. Toolchains older than Swift 6.1
     * don't know the option at all, so only pass it where it exists.
     */
    private fun supportsBuildSystemOption(): Boolean {
        val output = ByteArrayOutputStream()
        execOperations.exec {
            commandLine("xcrun", "swift", "build", "--help")
            standardOutput = output
            errorOutput = ByteArrayOutputStream()
            isIgnoreExitValue = true
        }
        return output.toString().contains("--build-system")
    }

    private fun getSdkPath(sdk: String): String {
        val output = ByteArrayOutputStream()
        execOperations.exec {
            commandLine("xcrun", "--sdk", sdk, "--show-sdk-path")
            standardOutput = output
        }
        return output.toString().trim()
    }

    private companion object {
        const val LEGACY_BUILD_SYSTEM = "native"
    }
}
