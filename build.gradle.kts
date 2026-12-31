plugins {
    alias(libs.plugins.android.application) apply false
    // El complemento de Android ya trae Kotlin: esta línea solo decide con qué versión compila
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
}
