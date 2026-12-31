import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// A release is signed only when android/keystore.properties exists (storeFile, storePassword, keyAlias, keyPassword). It is
// never committed; without it `assembleRelease` makes an unsigned APK.
val keystoreProps = rootProject.file("keystore.properties").takeIf { it.exists() }?.let { f -> Properties().apply { f.inputStream().use { load(it) } } }

android {
    namespace = "dev.nanodash.logger"
    compileSdk { version = release(37) { minorApiLevel = 1 } }   // Compose 1.13 requires 37.1

    defaultConfig {
        applicationId = "io.github.levi2m.nanodash"   // fixed once published; the Kotlin namespace above is separate and can stay
        minSdk = 26
        targetSdk = 37
        versionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1   // CI passes its run number so every release is newer
        versionName = providers.gradleProperty("nanodash.versionName").get()   // from gradle.properties
    }

    signingConfigs {
        if (keystoreProps != null) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // A test build installs next to the real app instead of over it (a different signature cannot update it, and uninstalling would delete the tracks).
        debug {
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (keystoreProps != null) signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        compose = true
    }

    // Android's build tools add an encrypted dependency list to the signing block, which only Google Play reads.
    // F-Droid's scanner rejects it, and our dependencies are public anyway (the licence list and verification-metadata.xml).
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.activity.compose)
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.android)
}
