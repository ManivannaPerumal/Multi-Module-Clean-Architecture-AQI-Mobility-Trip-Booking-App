plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.secrets) apply false
    alias(libs.plugins.kover)
}

dependencies {
    kover(project(":core:domain"))
    kover(project(":core:data"))
    kover(project(":core:ui"))
    kover(project(":feature:map"))
    kover(project(":feature:detail"))
    kover(project(":feature:booking"))
    kover(project(":feature:history"))
    kover(project(":feature:cache"))
}

kover {
    reports {
        filters {
            excludes {
                classes(
                    "*JsonAdapter",
                    "*JsonAdapter\$*",
                    "*_Factory",
                    "*_Factory\$*",
                    "*_HiltModules*",
                    "*Hilt_*",
                    "*_MembersInjector",
                    "*.R",
                    "*.R\$*",
                    "*.BuildConfig",
                    "*.di.*"
                )
            }
        }
    }
}
