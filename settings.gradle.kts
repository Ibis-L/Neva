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

rootProject.name = "phone-assistant"

include(":app")
include(":core:model")
include(":core:security")
include(":core:data")
include(":brain:cloud")
include(":orchestrator")
include(":hands:direct")
include(":senses")
include(":governor")
include(":reports")
