import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

// 自动递增 versionCode + versionName。每次 build：
//   patch + 1；满了 20 → patch 归零、minor + 1
//   minor 满了 20 → minor 归零、major + 1
// versionCode 同步单调递增（Android 要求）。

val (appVersionCode, appVersionName) = computeNextVersion()

fun computeNextVersion(): Pair<Int, String> {
    val versionFile = rootProject.file("app/version.properties")
    val versionProps = Properties().apply {
        if (versionFile.exists()) versionFile.inputStream().use { load(it) }
    }
    val baseMajor = versionProps.getProperty("major", "1").toInt()
    val baseMinor = versionProps.getProperty("minor", "0").toInt()
    val basePatch = versionProps.getProperty("patch", "0").toInt()
    val baseCode = versionProps.getProperty("code", "1").toInt()

    val nextPatch = basePatch + 1
    var newMajor = baseMajor
    var newMinor = baseMinor
    var newPatch = nextPatch
    if (nextPatch >= 20) {
        newPatch = 0
        val candidateMinor = baseMinor + 1
        if (candidateMinor >= 20) {
            newMinor = 0
            newMajor = baseMajor + 1
        } else {
            newMinor = candidateMinor
        }
    }

    val newCode = baseCode + 1
    versionProps.setProperty("major", newMajor.toString())
    versionProps.setProperty("minor", newMinor.toString())
    versionProps.setProperty("patch", newPatch.toString())
    versionProps.setProperty("code", newCode.toString())
    versionFile.parentFile.mkdirs()
    versionFile.outputStream().use { stream ->
        versionProps.store(stream, null)
    }
    return Pair(newCode, "$newMajor.$newMinor.$newPatch")
}

android {
    namespace = "com.xiaoya.alisttv"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.xiaoya.alisttv"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = appVersionCode
        versionName = appVersionName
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
        debug {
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Core
    implementation(libs.androidx.core.ktx)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Compose for TV
    implementation(libs.androidx.tv.material)
    implementation(libs.androidx.tv.foundation)

    // Activity / Navigation
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    // Media3
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.ui.compose)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.common)

    // Network
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Lifecycle
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
