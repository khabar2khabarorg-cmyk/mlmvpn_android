plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mohsenvpn"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.mohsenvpn"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        jniLibs {
            // Keep executable Aether and the JNI bridge as extracted files under nativeLibraryDir.
            useLegacyPackaging = true
        }
    }

    buildFeatures { buildConfig = true }
}
