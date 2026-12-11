pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com[.]android.*")
                includeGroupByRegex("com[.]google.*")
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

rootProject.name = "FortniteCloudSettingsSync"
include(":app")

// The Kotlin port of the game's settings reader, Epic sign-in and cloud storage. They are plain
// JVM modules, built by the same Gradle run as the app.
include(":settings-core", ":epic-auth", ":cloudsync")
project(":settings-core").projectDir = file("kotlin-core/settings-core")
project(":epic-auth").projectDir = file("kotlin-core/epic-auth")
project(":cloudsync").projectDir = file("kotlin-core/cloudsync")
