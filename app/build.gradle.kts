plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.west.smartfridge"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.west.smartfridge"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // 图标扩展库（底部导航栏要用）
    implementation("androidx.compose.material:material-icons-extended")

    // ================== 【高保真 UI 与网络请求 新增依赖】 ==================
    // 1. 网络请求库 Retrofit 和 Gson
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // 2. 网络图片加载库 Coil
    implementation("io.coil-kt:coil-compose:2.4.0")

    // 3. ML Kit 二维码/条形码识别库（用于扫码自动填词）
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    // 4. 【新增】Jetpack Navigation Compose（用于实现页面跳转和共享元素动画）
    implementation("androidx.navigation:navigation-compose:2.7.7")
    // ======================================================================

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}