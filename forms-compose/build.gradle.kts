import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.maven.publish)
    alias(libs.plugins.dokka)
}

kotlin {
    explicitApi()
    jvmToolchain(17)
    android {
        namespace = "io.github.ahmadrahahleh91.formx.compose"
        compileSdk = 36
        minSdk = 23
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    jvm()
    iosArm64()
    iosSimulatorArm64()
    sourceSets {
        commonMain.dependencies {
            api(project(":formx-core"))
            api(libs.compose.runtime.mpp)
            implementation(libs.compose.runtime.saveable.mpp)
            implementation(libs.compose.foundation.mpp)
            implementation(libs.compose.ui.mpp)
            api(libs.compose.ui.unit.mpp)
        }
    }
}

mavenPublishing {
    pom {
        name.set("FormX: ${project.name}")
        description.set("Compose Multiplatform state and field bindings for FormX.")
    }
}
