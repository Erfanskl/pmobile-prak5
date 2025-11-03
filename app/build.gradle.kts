plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.erfan.post5"
    compileSdk = 36 // Perbaikan: Gunakan nomor versi SDK yang stabil, contoh 34

    defaultConfig {
        applicationId = "com.erfan.post5"
        minSdk = 24
        targetSdk = 36 // Perbaikan: Samakan dengan compileSdk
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
        sourceCompatibility = JavaVersion.VERSION_1_8 // Diubah ke 1.8 untuk kompatibilitas lebih luas
        targetCompatibility = JavaVersion.VERSION_1_8 // Diubah ke 1.8 untuk kompatibilitas lebih luas
    }
    kotlinOptions {
        jvmTarget = "1.8" // Samakan dengan compileOptions
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Dependensi untuk UI dari Material Design, CardView, dan RecyclerView
    implementation(libs.material) // Perbaikan: Ini adalah dependensi yang benar untuk Material
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.recyclerview)
    implementation(libs.circleimageview)

    // Baris di bawah ini dihapus karena salah dan duplikat
    // implementation(libs.xcom.material)

    // Dependensi untuk Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
