plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
}

val appVersion = rootProject.file("version.txt").readText().trim()
val versionParts = appVersion.split(".").map { it.toInt() }
val optimize = providers.gradleProperty("optimize").getOrElse("true").toBoolean()

android {
  namespace = "com.blazeftl.vsqs"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.blazeftl.vsqs"
    minSdk = 24
    targetSdk = 36
    versionCode = versionParts[0] * 100 + versionParts[1] * 10 + versionParts[2]
    versionName = appVersion
  }

  // Committed key on purpose: every APK gets the same signature without repository secrets.
  signingConfigs {
    create("ci") {
      storeFile = rootProject.file("ci.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = optimize
      isShrinkResources = optimize
      isCrunchPngs = optimize
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("ci")
    }
    debug {
      signingConfig = signingConfigs.getByName("ci")
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
  }

  if (optimize) {
    androidResources { localeFilters += "en" }
    packaging {
      resources {
        excludes += setOf("META-INF/*.version", "META-INF/{AL2.0,LGPL2.1}", "DebugProbesKt.bin", "kotlin-tooling-metadata.json", "kotlin/**")
      }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = false
  }
  lint {
    checkReleaseBuilds = false
  }
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.kotlinx.coroutines.android)
  debugImplementation(libs.androidx.compose.ui.tooling)
}
