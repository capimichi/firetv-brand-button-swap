plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.capimichi.firetvbuttonswap"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.capimichi.firetvbuttonswap"
        minSdk = 26
        // Fire OS 7 is based on Android 9 (API 28). Keeping targetSdk at 28
        // avoids background-activity-start restrictions introduced later.
        targetSdk = 28
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    lint {
        // Not distributed through Google Play; targetSdk 28 is deliberate.
        disable += "ExpiredTargetSdkVersion"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
