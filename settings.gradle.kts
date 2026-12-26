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

rootProject.name = "Settings"

include(":app")
include(":core:model")
include(":core:common")
include(":core:capabilities")
include(":core:permissions")
include(":core:data")
include(":core:domain")
include(":core:designsystem")
include(":feature:home")
include(":feature:search")
include(":feature:connectivity")
include(":feature:display")
include(":feature:sound")
include(":feature:notifications")
include(":feature:privacy")
include(":feature:security")
include(":feature:battery")
include(":feature:storage")
include(":feature:applications")
include(":feature:accessibility")
include(":feature:general")
include(":feature:about")
include(":feature:identity")
