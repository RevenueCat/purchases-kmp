@file:Suppress("UnstableApiUsage")

import org.gradle.api.artifacts.repositories.InclusiveRepositoryContentDescriptor

/**
 * Groups hosted on Google's Maven repository (https://dl.google.com/dl/android/maven2/).
 *
 * Using `exclusiveContent` for `google()` achieves two things without maintaining an allowlist of
 * every Maven Central group:
 * 1. Only these Google/Android groups are fetched from `google()`.
 * 2. Gradle automatically excludes these groups from `mavenCentral()` and `gradlePluginPortal()`,
 *    so unsigned `<trusted-artifacts>` groups can never be fetched from a non-Google repository.
 */
fun InclusiveRepositoryContentDescriptor.googleHostedGroups() {
    includeGroupByRegex("androidx\\..*")
    includeGroupByRegex("com\\.android($|\\..*)")
    includeGroupByRegex("com\\.google\\.android\\..*")
    includeGroup("com.google.firebase")
    includeGroupByRegex("com\\.google\\.firebase\\..*")
    includeGroup("com.google.testing.platform")
}

pluginManagement {
    repositories {
        exclusiveContent {
            forRepository {
                google {
                    mavenContent { releasesOnly() }
                }
            }
            filter { googleHostedGroups() }
        }
        // Check Maven Central before gradlePluginPortal() so shared plugin dependencies
        // (e.g. compose-gradle-plugin, stax2-api) resolve from Maven Central where PGP
        // signatures are present, rather than unsigned copies on plugins.gradle.org.
        mavenCentral {
            mavenContent { releasesOnly() }
        }
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        exclusiveContent {
            forRepository {
                google {
                    mavenContent { releasesOnly() }
                }
            }
            filter { googleHostedGroups() }
        }
        mavenCentral {
            mavenContent { releasesOnly() }
        }
    }
}
