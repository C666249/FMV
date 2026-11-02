plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "__PACKAGE__"
    compileSdk = 35
    defaultConfig {
        applicationId = "__PACKAGE__"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    flavorDimensions += "channel"
    productFlavors {
        create("stable") { dimension = "channel" }
        create("beta") {
            dimension = "channel"
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta"
        }
        create("cloud") {
            dimension = "channel"
            applicationIdSuffix = ".cloud"
            versionNameSuffix = "-cloud"
        }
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
    kotlinOptions { jvmTarget = "17" }
}
