plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

import groovy.json.JsonSlurper

// All config-driven parameters from config.json
val configFile = file("src/main/assets/config.json")
val config = if (configFile.exists()) {
    JsonSlurper().parse(configFile) as? Map<*, *> ?: emptyMap<String, Any>()
} else {
    emptyMap<String, Any>()
}

val appName     = (config["app_name"] as? String) ?: "My App"
val packageName = (config["package_name"] as? String) ?: "com.example.webviewapp"
val versionName = (config["version_name"] as? String) ?: "1.0"
val versionCode = ((config["version_code"] as? Number)?.toInt()) ?: 1

android {
    namespace = packageName
    compileSdk = 35

    defaultConfig {
        applicationId = packageName
        minSdk = 24
        targetSdk = 35
        versionCode = versionCode
        versionName = versionName

        resValue("string", "app_name", appName)
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    @Suppress("DEPRECATION")
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.webkit:webkit:1.12.1")
}
