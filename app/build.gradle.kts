plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.nexuseye.pet"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nexuseye.pet"
        minSdk = 26
        targetSdk = 35
        versionCode = 10
        versionName = "1.0.0"
    }
}