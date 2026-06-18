pluginManagement {
    includeBuild("buildSrc")
    includeBuild("gradle/convention")
    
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
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MoeLedger"

// Core modules
include(":core:common")
include(":core:data")
include(":core:domain")
include(":core:database")
include(":core:network")
include(":core:ui")
include(":core:plugin")

// Feature modules
include(":feature:auth")
include(":feature:home")
include(":feature:transaction")
include(":feature:category")
include(":feature:account")
include(":feature:budget")
include(":feature:report")
include(":feature:export")
include(":feature:settings")
include(":feature:sync")
include(":feature:debt")
include(":feature:ai")
include(":feature:stats")

// Plugin
include(":plugin-registry")

// App module
include(":app")
