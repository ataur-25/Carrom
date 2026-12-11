plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.carromaimpro"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.carromaimpro"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
