plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.legalaidchatbot"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.legalaidchatbot"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        dataBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // Standard UI (updated versions from your list)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Lifecycle components for ViewModels (new from your list)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.2")

    // Navigation (updated versions from your list)
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

    // For Circular Image/Custom shapes (new from your list)
    implementation("de.hdodenhof:circleimageview:3.1.0")

    // Retained existing dependencies
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.recyclerview:recyclerview-selection:1.2.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // Firebase - I AM ADDING THESE
    implementation(platform("com.google.firebase:firebase-bom:33.1.1"))
    implementation("com.google.firebase:firebase-auth")
    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)
    implementation(libs.places)
    implementation("com.google.maps.android:maps-utils-ktx:3.4.0") // Added for SphericalUtil

    // Test dependencies (retained)
    testImplementation(libs.junit) // Assuming libs.junit is defined in your libs.versions.toml
    androidTestImplementation(libs.androidx.junit) // Assuming libs.androidx.junit is defined
    androidTestImplementation(libs.androidx.espresso.core) // Assuming libs.androidx.espresso.core is defined
}
