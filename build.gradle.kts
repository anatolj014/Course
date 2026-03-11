plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    id("org.jetbrains.kotlin.kapt") version "1.9.22" apply false  // Добавляем kapt с версией, совместимой с Kotlin

    id("com.google.dagger.hilt.android") version "2.48" apply false // Добавляем Hilt plugin
}

