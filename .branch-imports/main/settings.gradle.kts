pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AKARI"

include(":app")
include(":core:common")
include(":core:media-contract")
include(":core:database")
include(":core:designsystem")
include(":feature:ai-core")
include(":feature:ai-workspace")
include(":feature:web-intelligence")
include(":feature:extension-builder")
include(":feature:manga-ocr")
include(":feature:readers")
include(":feature:cloud-backup")
