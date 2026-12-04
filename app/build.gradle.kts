plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.anora3d.mobile"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.anora3d.mobile"
        minSdk = 28
        targetSdk = 28
        versionCode = 5
        versionName = "0.4.1"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
