@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        mavenCentral {
            mavenContent { releasesOnly() }
        }
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        mavenCentral {
            mavenContent { releasesOnly() }
        }
        gradlePluginPortal()
    }
}

rootProject.name = "build-settings"
