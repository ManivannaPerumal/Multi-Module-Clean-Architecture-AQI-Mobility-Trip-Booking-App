plugins {
    id("convention.android.library.compose")
}

android {
    namespace = "com.mvldev.assignment.core.ui"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.compose.material.icons.extended)
}
