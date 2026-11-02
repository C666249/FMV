plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.foldframe.atelier"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.foldframe.atelier"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-beta"
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}


/**
 * Haze 2 alpha exposes a broad Kotlin/AndroidX metadata range.
 * Keep AndroidX platform integrations on the tested AGP 8 / compileSdk 35 line
 * until the native rendering layer is moved onto the newer AGP toolchain.
 */
configurations.configureEach {
    resolutionStrategy.eachDependency {
        val versions = mapOf(
            "androidx.activity" to "1.10.1",
            "androidx.lifecycle" to "2.9.4",
            "androidx.savedstate" to "1.3.2",
            "androidx.core" to "1.16.0"
        )
        if (requested.group == "androidx.core" && requested.name == "core-viewtree") {
            useVersion("1.0.0") // artifact has independent versioning
        } else {
            versions[requested.group]?.let { useVersion(it) }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.04.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("io.coil-kt:coil-compose:2.7.0")
    // Haze 2: modular source-backed blur, experimental prerelease isolated to one surface.
    implementation("dev.chrisbanes.haze:haze:2.0.0-alpha04")
    implementation("dev.chrisbanes.haze:haze-blur:2.0.0-alpha04")
    implementation("dev.chrisbanes.haze:haze-blur-materials:2.0.0-alpha04")
    // Backdrop liquid glass: optional optical layer; experimental integration behind flag.
    // Kotlin 2.4 metadata of backdrop 2.0.1 requires newer compiler than baseline.
    // For reliable first build, optical refraction implemented in isolation after toolchain upgrade.
    debugImplementation("androidx.compose.ui:ui-tooling")
}
