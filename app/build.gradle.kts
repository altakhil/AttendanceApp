plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt")
}

android {
    namespace = "com.attendanceapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.attendanceapp"
        minSdk = 26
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    //Naviagtion
    implementation ("androidx.navigation:navigation-compose:2.7.4")

    //Material 3
    implementation ("androidx.compose.material3:material3")

    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Room components
    implementation("androidx.room:room-runtime:2.6.1")
    implementation(libs.material) // Latest stable version
    kapt("androidx.room:room-compiler:2.6.1") // Annotation processor for Room

    // Room Kotlin Extensions & Coroutines support
    implementation("androidx.room:room-ktx:2.6.1")

    //calendar ui
    implementation("com.kizitonwose.calendar:compose:2.3.0")

    //excel file manager
    implementation("org.apache.poi:poi-ooxml:5.2.3")

    //some issue idk
    implementation("org.slf4j:slf4j-android:1.7.36")

    // android work manager
    implementation("androidx.work:work-runtime-ktx:2.8.1")


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}