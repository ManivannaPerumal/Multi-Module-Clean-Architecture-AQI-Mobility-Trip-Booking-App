plugins {
    id("convention.android.library")
    id("convention.android.hilt")
    alias(libs.plugins.secrets)
}

android {
    namespace = "com.mvldev.assignment.data"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        buildConfigField("String", "BASE_URL", "\"https://mock.local/\"")
        buildConfigField("String", "WAQI_BASE_URL", "\"https://api.waqi.info/\"")
        buildConfigField("String", "BDC_BASE_URL", "\"https://api-bdc.net/\"")
    }
}

secrets {
    propertiesFileName = "secrets.properties"
    defaultPropertiesFileName = "secrets.defaults.properties"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.moshi)
    ksp(libs.moshi.kotlin.codegen)
    implementation(libs.okhttp)
    implementation(libs.play.services.location)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.moshi)

    debugImplementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
