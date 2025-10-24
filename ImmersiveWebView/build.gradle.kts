plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.zebra.immersivewebview"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zebra.immersivewebview.printemps"
        minSdk = 29
        targetSdk = 36
        versionCode = 8
        versionName = "1.8"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // buildFeatures block (for enabling AIDL)
    buildFeatures {
        aidl = true
    }

    // sourceSets block (for configuring AIDL source directory)
    sourceSets {
        getByName("main") {
            // Note: In Kotlin DSL, use srcDirs += for appending or
            // use the assignment operator = to replace the list.
            // Using += is safer to keep existing entries.
            aidl.srcDirs(
                "src/main/aidl"
            )
            // If you wanted to completely REPLACE all source directories, use:
            // aidl.setSrcDirs(listOf("src/main/aidl"))
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation(libs.emdkProfileManagerHelper)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
