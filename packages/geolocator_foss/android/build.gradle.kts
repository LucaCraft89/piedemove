group = "com.piedemove.geolocator_foss"
version = "14.0.3"

// Applied by id, no buildscript block: the app's own settings.gradle.kts
// declares the Android and Kotlin Gradle plugins, and this library builds with
// those. LocationManager only: no com.google.android.gms, no Firebase.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.piedemove.geolocator_foss"

    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        minSdk = 24
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}
