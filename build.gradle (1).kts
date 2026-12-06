plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "kz.schoolwidget"
    compileSdk = 35

    defaultConfig {
        applicationId = "kz.schoolwidget"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "3.0"
    }
}
