plugins {
    id("convention.android.application")
    alias(libs.plugins.secrets)
}

android {
    namespace = "com.mvldev.assignment"
    defaultConfig {
        applicationId = "com.mvldev.assignment"
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "com.mvldev.assignment.HiltTestRunner"
    }
}

secrets {
    propertiesFileName = "secrets.properties"
    defaultPropertiesFileName = "secrets.defaults.properties"
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
    implementation(project(":feature:booking"))
    implementation(project(":feature:cache"))
    implementation(project(":feature:detail"))
    implementation(project(":feature:history"))
    implementation(project(":feature:map"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigation.compose)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(project(":core:testing"))
    kspAndroidTest(libs.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
