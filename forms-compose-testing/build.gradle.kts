plugins {
    id("reactiveforms.android.library.compose")
    id("reactiveforms.documentation")
    alias(libs.plugins.maven.publish)
}

android {
    namespace = "io.github.ahmadrahahleh91.formx.composetesting"
}

dependencies {
    api(project(":formx-compose"))
    api(libs.androidx.compose.ui.test.junit4)
}

mavenPublishing {
    pom {
        name.set("FormX: ${project.name}")
        description.set("Android Compose UI semantics assertions for FormX.")
    }
}
