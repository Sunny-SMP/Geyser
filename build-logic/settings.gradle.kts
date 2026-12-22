@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        // The plugin portal redirects to Maven Central, which rate-limits GitHub Actions. Paper's repo mirrors it.
        maven("https://repo.papermc.io/repository/maven-public/")
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"

// Allow to download JVMs for toolchains
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version ("1.0.0")
}
