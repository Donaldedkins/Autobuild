plugins {
    id("com.android.application")
}
android {
    namespace = "com.anora3d.mobile"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.anora3d.mobile"
        minSdk = 28
        targetSdk = 28
        versionCode = 4
        versionName = "0.4.0"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
