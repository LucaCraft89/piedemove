import java.util.Properties

plugins {
    id("com.android.application")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

// Release signing: android/key.properties (storeFile, storePassword, keyAlias,
// keyPassword) or the PM_KEYSTORE_PATH / PM_KEYSTORE_PASSWORD / PM_KEY_ALIAS /
// PM_KEY_PASSWORD environment variables (CI secrets). Neither present: a
// release build (assemble/bundle/package ...Release) FAILS, because a debug-
// signed APK/AAB can never be replaced by key-signed updates. Explicit opt-out
// for smoke builds and testers' betas: PM_ALLOW_DEBUG_SIGNING=true (env) or
// -PpmAllowDebugSigning=true, which signs with the debug key and warns.
// Debug and profile builds (`flutter run`) are unaffected.
val keystoreProperties = Properties().apply {
    val f = rootProject.file("key.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun signingValue(key: String, env: String): String? =
    keystoreProperties.getProperty(key) ?: System.getenv(env)

val releaseStoreFile: String? = signingValue("storeFile", "PM_KEYSTORE_PATH")
val allowDebugSigning: Boolean =
    System.getenv("PM_ALLOW_DEBUG_SIGNING") == "true" ||
        project.findProperty("pmAllowDebugSigning") == "true"

// Checked once the task graph is known, so only release builds can trip it.
gradle.taskGraph.whenReady {
    val releaseBuild = allTasks.any {
        Regex("^(assemble|bundle|package)\\w*Release$").matches(it.name)
    }
    if (releaseBuild && releaseStoreFile == null && !allowDebugSigning) {
        throw GradleException(
            "piedemove: no release keystore configured. Set android/key.properties or " +
                "PM_KEYSTORE_PATH/PM_KEYSTORE_PASSWORD/PM_KEY_ALIAS/PM_KEY_PASSWORD, " +
                "or set PM_ALLOW_DEBUG_SIGNING=true to sign with the debug key on purpose " +
                "(never for anything published)."
        )
    }
}

android {
    namespace = "com.piedemove.piedemove"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    // Native libraries compressed in the APK (the download was 94 MB with
    // three ABIs stored uncompressed; IzzyOnDroid takes ~30 MB). Android
    // unpacks them at install: a little more space on the phone, not more data.
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        // Fixed for good: changing it would make the phone see a different app.
        applicationId = "com.piedemove.piedemove"
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = signingValue("storePassword", "PM_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "PM_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "PM_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (releaseStoreFile != null) {
                signingConfigs.getByName("release")
            } else {
                logger.warn("piedemove: no release keystore configured, signing release with the debug key")
                signingConfigs.getByName("debug")
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}
