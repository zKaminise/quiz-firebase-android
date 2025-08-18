pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        // Add the JetBrains Compose repository here.
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "quiz-firebase-android"
include(":app")
