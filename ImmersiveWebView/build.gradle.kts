plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.zebra.immersivewebview"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zebra.immersivewebview"
        minSdk = 29
        targetSdk = 36
        versionCode = 9
        versionName = "1.9"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // buildFeatures block (for BuildConfig)
    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            // Optional: configure debug build type
        }
    }

    // Configure APK output naming
    applicationVariants.all {
        outputs.all {
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            val versionName = defaultConfig.versionName
            val versionCode = defaultConfig.versionCode
            val buildType = buildType.name

            // Format: ImmersiveWebView-v1.8-release.apk or ImmersiveWebView-v1.8-debug.apk
            output.outputFileName = "ImmersiveWebView-v${versionName}-${buildType}.apk"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
