pluginManagement {
    includeBuild("build-logic/convention")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "formx-kmp"

include(":formx-core")

project(":formx-core").projectDir = file("forms-core")

include(":formx-compose")

project(":formx-compose").projectDir = file("forms-compose")

include(":formx-compose-testing")

project(":formx-compose-testing").projectDir = file("forms-compose-testing")

include(":formx-material3")

project(":formx-material3").projectDir = file("forms-material3")

include(":formx-testing")

project(":formx-testing").projectDir = file("forms-testing")

include(":samples:catalog")

include(":samples:catalog:shared")
