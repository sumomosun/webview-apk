buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://developer.huawei.com/repo/") }
    }
    dependencies {
        classpath("com.huawei.agconnect:agcp:1.9.1.300")
    }
}

plugins {
    id("com.android.application") version "你的版本" apply false
    id("org.jetbrains.kotlin.android") version "你的版本" apply false
}
