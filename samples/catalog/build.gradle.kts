plugins {
    id("reactiveforms.android.application.compose")
}

android {
    namespace = "io.github.ahmadrahahleh91.formx.catalog"
    defaultConfig { applicationId = "io.github.ahmadrahahleh91.formx.catalog" }
}

dependencies {
    implementation(project(":samples:catalog:shared"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
