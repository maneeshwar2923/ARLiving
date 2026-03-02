plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.aishwaryaresidences"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aishwaryaresidences"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

dependencies {
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Navigation Component (Unit 4 - Fragments & Navigation)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // Lifecycle - ViewModel & LiveData (Unit 5 - MVVM Architecture)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Fragment KTX
    implementation(libs.androidx.fragment.ktx)

    // RecyclerView & CardView (Unit 3 - Views, Unit 5 - Lists)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.cardview)

    // Retrofit for Supabase REST API (Unit 5 - Backend Integration)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // OkHttp for network logging
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    // Gson for JSON serialization
    implementation(libs.gson)

    // Coroutines for async operations
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // QR Code Generation
    implementation(libs.zxing.core)
}