plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.stodinzzz.openmaps.core.map"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        minSdk = 26
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    api(libs.maplibre.compose)
    api(libs.maplibre.vulkan)
}
