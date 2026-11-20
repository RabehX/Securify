pluginManagement {
    includeBuild("build-logic")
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
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        // Local Maven first, then GitHub Packages when credentials are set.
        // Scoped to io.github.rabehx so all other dependencies skip these repositories.
        mavenLocal {
            content { includeGroup("io.github.rabehx") }
        }
        val localProperties = providers.fileContents(layout.rootDirectory.file("local.properties")).asText
            .map { text -> java.util.Properties().apply { load(text.reader()) } }
            .orNull
        val gprUser = localProperties?.getProperty("gpr.user") ?: providers.environmentVariable("GITHUB_ACTOR").orNull
        val gprKey = localProperties?.getProperty("gpr.key") ?: providers.environmentVariable("GITHUB_TOKEN").orNull
        if (!gprUser.isNullOrBlank() && !gprKey.isNullOrBlank()) {
            maven("https://maven.pkg.github.com/RabehX/rei") {
                content { includeGroup("io.github.rabehx") }
                credentials {
                    username = gprUser
                    password = gprKey
                }
            }
        }

        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

// Lets build files write projects.core.data instead of project(":core:data").
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Securify"

include(":app")
include(":baselineprofile")
include(":core:common")
include(":core:data")
include(":core:datastore")
include(":core:designsystem")
include(":core:model")
include(":core:network")
