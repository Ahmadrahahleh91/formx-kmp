plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.dokka) apply false
    alias(libs.plugins.spotless)
}


// Set coordinates before the publishing plugin finalizes them.
val formxGroup = providers.gradleProperty("GROUP").get()
val formxVersion = providers.gradleProperty("VERSION_NAME").get()

allprojects {
    group = formxGroup
    version = formxVersion
}

spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build", "**/build/**", "**/.gradle", "**/.gradle/**")
        ktfmt("0.64").kotlinlangStyle()
    }
    kotlinGradle {
        target("**/*.gradle.kts")
        targetExclude("**/build", "**/build/**", "**/.gradle", "**/.gradle/**")
        ktfmt("0.64").kotlinlangStyle()
    }
    format("text") {
        target("**/*.md", "**/*.yml", "**/*.yaml", "**/*.toml", "**/*.properties")
        targetExclude("**/build", "**/build/**", "**/.gradle", "**/.gradle/**")
        trimTrailingWhitespace()
        endWithNewline()
    }
}

tasks.register("verifyDocumentation") {
    group = "verification"
    description = "Generates Dokka documentation for every published artifact."
    dependsOn(
        ":formx-core:dokkaGenerate",
        ":formx-compose:dokkaGenerate",
        ":formx-compose-testing:dokkaGenerate",
        ":formx-material3:dokkaGenerate",
        ":formx-testing:dokkaGenerate",
    )
}
