pluginManagement {
    includeBuild("gradle/build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://www.jitpack.io")
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("mihonx") {
            from(files("gradle/mihon.versions.toml"))
        }
    }

    @Suppress("UnstableApiUsage")
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenCentral()
        maven(url = "https://www.jitpack.io")
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "AKARI"

// Mihon application foundation modules used by the existing Android sources.
include(":app")
include(":core:archive")
include(":core:common")
include(":core:metro")
include(":core:navigation")
include(":core:media-contract")
include(":core:database")
include(":core:designsystem")
include(":core-metadata")
include(":data")
include(":domain")
include(":i18n")
include(":icons:custom-material-symbols")
include(":icons:material-symbols")
include(":icons:simple-icons")
include(":presentation-core")
include(":presentation-widget")
include(":source-api")
include(":source-local")
include(":telemetry")

// Akari-specific feature modules.
include(":feature:ai-core")
include(":feature:ai-workspace")
include(":feature:web-intelligence")
include(":feature:extension-builder")
include(":feature:manga-ocr")
include(":feature:readers")
include(":feature:cloud-backup")
