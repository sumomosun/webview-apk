import groovy.json.JsonSlurper
import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

apply(plugin = "com.huawei.agconnect")

val configFile = file("src/main/assets/config.json")
val config: Map<String, Any?> = if (configFile.exists()) {
    JsonSlurper().parse(configFile) as? Map<String, Any?> ?: emptyMap()
} else {
    emptyMap()
}

val appName = (config["app_name"] as? String) ?: "My App"
val packageName = (config["package_name"] as? String) ?: "com.sumomosun.chatroom"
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
}

dependencies {
    implementation("com.huawei.hms:push:6.13.0.301")
    implementation("com.huawei.hms:base:6.13.0.301")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
}
