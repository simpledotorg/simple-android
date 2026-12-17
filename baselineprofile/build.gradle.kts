plugins {
  alias(libs.plugins.android.test)
  alias(libs.plugins.androidx.baselineprofile)
}

android {
  namespace = "org.simple.clinic.baselineprofile"

  val compileSdkVersion: Int = rootProject.extra["compileSdkVersion"] as Int
  val targetSdkVersion: Int = rootProject.extra["targetSdkVersion"] as Int

  compileSdk = compileSdkVersion

  defaultConfig {
    minSdk = 28
    targetSdk = targetSdkVersion

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  targetProjectPath = ":app"

  flavorDimensions += "track"
  productFlavors {
    create("security") {
      dimension = "track"
      testInstrumentationRunnerArguments["targetAppId"] = "org.simple.clinic.security"
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  kotlin {
    compilerOptions {
      jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
  }
}

baselineProfile {
  useConnectedDevices = true
}

dependencies {
  implementation(libs.androidx.test.junit)
  implementation(libs.androidx.test.uiautomator)
  implementation(libs.androidx.benchmark.macro.junit4)
}
