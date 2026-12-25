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
        versionName = providers.gradleProperty("anis.versionName").orNull ?: "0.5.0"
    }

    // The release key never lives in the repo. CI passes it in environment variables
    // (from GitHub secrets). Locally, set anis.keystorePath in ~/.gradle/gradle.properties
    // and keep the password in the macOS Keychain as "Anis release keystore", or set
    // anis.keystorePassword. Without a keystore, release builds come out unsigned.
    fun secret(env: String, property: String) =
        providers.environmentVariable(env).orElse(providers.gradleProperty(property)).orNull
    val releaseKeystore = secret("ANIS_KEYSTORE_PATH", "anis.keystorePath")
    signingConfigs {
        if (releaseKeystore != null) {
            val password = secret("ANIS_KEYSTORE_PASSWORD", "anis.keystorePassword")
                ?: providers.exec {
                    commandLine("security", "find-generic-password", "-s", "Anis release keystore", "-w")
                }.standardOutput.asText.get().trim()
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = password
                keyAlias = secret("ANIS_KEY_ALIAS", "anis.keyAlias") ?: "anis"
                keyPassword = secret("ANIS_KEY_PASSWORD", "anis.keyPassword") ?: password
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
    implementation(libs.androidx.work.runtime)
    implementation(libs.wear.compose.material3)
    implementation(libs.wear.compose.foundation)
    implementation(libs.wear.compose.navigation)
    implementation(libs.wear.ongoing)
    implementation(libs.wear)
    implementation(libs.wear.complications)
    implementation(libs.wear.tiles)
    implementation(libs.wear.protolayout)
    implementation(libs.wear.protolayout.expression)
    implementation(libs.androidx.concurrent.futures)
    implementation(libs.adhan)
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
