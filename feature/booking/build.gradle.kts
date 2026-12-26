plugins {
    id("convention.android.library.compose")
    id("convention.android.hilt")
}

android {
    namespace = "com.mvldev.assignment.feature.booking"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
}
