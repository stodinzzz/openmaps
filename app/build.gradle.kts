plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.stodinzzz.openmaps"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.stodinzzz.openmaps"
        minSdk = 26
        targetSdk = 37
        val ciRun = (project.findProperty("ciRunNumber") as String?)?.toIntOrNull()
        versionCode = ciRun?.let { 1000 + it } ?: 1
        versionName = ciRun?.let { "0.1.0.nightly.$it" } ?: "0.1.0"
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
    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.coroutines.android)

    implementation(project(":designsystem"))
    implementation(project(":core-map"))
    implementation(project(":core-search"))
    implementation(project(":core-routing"))
    implementation(project(":car"))
}
