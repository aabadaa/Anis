plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.anis"
    // The one-handed gesture platform API is Wear OS 7 (API 37).
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.anis"
        // Wear OS 3: Galaxy Watch 4 and newer. The pinch turns itself off below Wear OS 7.
        minSdk = 30
        targetSdk = 36
        // The release workflow passes these from the tag and the run number,
        // so every GitHub release installs as an update over the one before.
        versionCode = providers.gradleProperty("anis.versionCode").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("anis.versionName").orNull ?: "0.1.0"
    }

    // The release key comes from the environment (GitHub secrets in CI) and never
    // lives in the repo. Without it, release builds come out unsigned.
    val releaseKeystore = providers.environmentVariable("ANIS_KEYSTORE_PATH").orNull
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = providers.environmentVariable("ANIS_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANIS_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANIS_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.wear.compose.material3)
    implementation(libs.wear.compose.foundation)
    implementation(libs.wear.compose.navigation)
    implementation(libs.wear.ongoing)
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.androidx.compose)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.assertk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
