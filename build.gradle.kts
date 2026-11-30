@file:Suppress("UnstableApiUsage")

import com.vanniktech.maven.publish.MavenPublishBaseExtension
import com.vanniktech.maven.publish.MavenPublishPlugin
import com.vanniktech.maven.publish.SonatypeHost
import dev.iurysouza.modulegraph.Orientation
import io.gitlab.arturbosch.detekt.Detekt

buildscript {
    dependencies {
        classpath(platform("io.netty:netty-bom:${libs.versions.netty.get()}"))
        constraints {
            listOf("bcprov", "bcpkix", "bcutil").forEach { artifact ->
                classpath("org.bouncycastle:$artifact-jdk18on:${libs.versions.bouncycastle.get()}")
            }
        }
    }
}

plugins {
    //trick: for the same plugin versions in all sub-modules
    alias(libs.plugins.android.application).apply(false)
    alias(libs.plugins.android.library).apply(false)
    alias(libs.plugins.jetbrains.compose).apply(false)
    alias(libs.plugins.compose.compiler).apply(false)
    alias(libs.plugins.kotlin.multiplatform).apply(false)
    alias(libs.plugins.poko).apply(false)
    alias(libs.plugins.kotlinx.binaryCompatibilityValidator)
    alias(libs.plugins.adamko.dokkatoo.html)
    alias(libs.plugins.arturbosch.detekt).apply(false)
    alias(libs.plugins.vanniktech.mavenPublish).apply(false)
    alias(libs.plugins.iurysouza.modulegraph)
}

allprojects {
    group = "com.revenuecat.purchases"
    version = rootProject.libs.versions.revenuecat.kmp.get()

    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.freemarker" && requested.name == "freemarker") {
                useVersion(rootProject.libs.versions.freemarker.get())
            }
            if (requested.group == "io.netty" && requested.version?.startsWith("4.1.") == true) {
                useVersion(rootProject.libs.versions.netty.get())
            }
            if (requested.group == "org.bouncycastle" && requested.name.endsWith("-jdk18on")) {
                useVersion(rootProject.libs.versions.bouncycastle.get())
            }
        }
    }

    plugins.withType<MavenPublishPlugin> {
        configure<MavenPublishBaseExtension> {
            publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL, automaticRelease = true)
            signAllPublications()

            // We override the artifact ID of :revenuecatui for consistency with the other SDKs. We
            // could not name our Gradle module :ui, because this somehow conflicts with compose.ui
            // in the iosMain source set. We can retry this at a later time.
            val artifactIdSuffix = when (project.name) {
                "revenuecatui" -> "ui"
                else -> project.name
            }

            coordinates(
                groupId = group.toString(),
                artifactId = "purchases-kmp-$artifactIdSuffix",
                version = version.toString()
            )
            pom {
                name.set("purchases-kmp-(${project.name})")
                description.set("Mobile subscriptions in hours, not months.")
                inceptionYear.set("2024")
                url.set("https://github.com/RevenueCat/purchases-kmp")
                licenses {
                    license {
                        name.set("The MIT License (MIT)")
                        url.set("http://opensource.org/licenses/MIT")
                        distribution.set("repo")
                    }
                }
                developers {
                    developer {
                        id.set("revenuecat")
                        name.set("RevenueCat, Inc.")
                        url.set("https://www.revenuecat.com/")
                    }
                }
                scm {
                    url.set("https://github.com/RevenueCat/purchases-kmp")
                    connection.set("scm:git:git://github.com/RevenueCat/purchases-kmp.git")
                    developerConnection.set("scm:git:ssh://git@github.com/RevenueCat/purchases-kmp.git")
                }
            }
        }

        // Register a Detekt task for all published modules.
        with(this@allprojects) {
            projectDir
                .resolve("src")
                .listFiles { child -> child.isDirectory }
                .orEmpty()
                .also { sourceDirectories ->
                    tasks.registerDetektTask(
                        taskName = "detektAll",
                        taskDescription = "Runs Detekt on all source sets.",
                        reportName = "all",
                        sourceDirs = files(sourceDirectories)
                    )

                    sourceDirectories.forEach { sourceDir ->
                        val sourceSet = sourceDir.name
                        tasks.registerDetektTask(
                            taskName = "detekt${sourceSet.capitalized()}",
                            taskDescription = "Runs Detekt on the $sourceSet source set.",
                            reportName = "$name${sourceSet.capitalized()}",
                            sourceDirs = files(sourceDir)
                        )
                    }
                }
        }
    }
}

apiValidation {
    ignoredProjects.addAll(listOf("apiTester", "composeApp", "MaestroTestApp", "SDKUpdateTester", "mappings", "watchosTester"))

    @OptIn(kotlinx.validation.ExperimentalBCVApi::class)
    klib {
        enabled = true
    }
}

dependencies {
    dokkatoo(projects.core)
    dokkatoo(projects.either)
    dokkatoo(projects.models)
    dokkatoo(projects.result)
    dokkatoo(projects.revenuecatui)
}

moduleGraphConfig {
    fun Dependency.readmePath() = "./$name/README.md"
    fun Dependency.heading() = "## :${name} module dependency graph"
    val topToBottom = Orientation.TOP_TO_BOTTOM
    // Intentional root for all modules, so we always show the entire graph.
    val rootModuleRegex = ".*revenuecatui.*"

    listOf(
        projects.core,
        projects.mappings,
        projects.models,
        projects.revenuecatui,
    ).forEach { project ->
        // All graphs are equal, but we need to specify 1 main graph. So :core it is.
        if (project == projects.core) {
            readmePath.set(project.readmePath())
            heading = project.heading()
            orientation.set(topToBottom)
            rootModulesRegex.set(rootModuleRegex)
        } else graph(
            readmePath = project.readmePath(),
            heading = project.heading(),
        ) {
            orientation = topToBottom
            rootModulesRegex = rootModuleRegex
        }
    }
}

private fun TaskContainer.registerDetektTask(
    taskName: String,
    taskDescription: String,
    reportName: String,
    sourceDirs: ConfigurableFileCollection,
) =
    register<Detekt>(taskName) {
        description = taskDescription
        setSource(sourceDirs.map { it.resolve("kotlin") })
        config = files("$rootDir/config/detekt/detekt.yml")
        reports {
            html.outputLocation = file("build/reports/detekt/$reportName.html")
            xml.outputLocation = file("build/reports/detekt/$reportName.xml")
        }
    }

private fun CharSequence.capitalized(): String =
    toString().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

/**
 * Best-effort bootstrap for external dependency verification metadata.
 *
 * This cannot discover detached, IDE, host-specific, or publication-only configurations. After
 * running it, also run the real task that reported a verification failure.
 */
tasks.register("resolveAllDependencies") {
    group = "verification"
    description = "Resolves external dependencies across subprojects to bootstrap verification metadata."
    notCompatibleWithConfigurationCache("Resolves all project configurations across allprojects at execution time.")
    doLast {
        val excludedConfigurations = setOf(
            "androidApis",
            "androidJdkImage",
            "kotlinNativeBundleConfiguration",
        )
        val skippedConfigurations = mutableListOf<String>()

        allprojects.forEach { proj ->
            proj.configurations
                .filter { it.isCanBeResolved }
                .forEach { config ->
                    if (config.name in excludedConfigurations || config.name.endsWith("CInterop")) {
                        skippedConfigurations += "${proj.path}:${config.name}"
                    } else {
                        val artifacts = config.incoming.artifactView {
                            componentFilter {
                                it is org.gradle.api.artifacts.component.ModuleComponentIdentifier
                            }
                        }
                        artifacts.files.files
                    }
                }
        }

        logger.lifecycle(
            "Skipped ${skippedConfigurations.size} host/toolchain configurations. " +
                "Run the real failing task after this bootstrap.",
        )
    }
}
