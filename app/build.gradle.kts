plugins {
    id("com.android.application")
    alias(libs.plugins.kotlin.android)
}

kotlin {
    jvmToolchain(17)
}

android {
    namespace = "com.android.practice.food"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.android.practice.food"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        dataBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.activity.ktx)
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")

    // 单元三：ViewPager2 管理一级页面，fragment-ktx 提供 activityViewModels。
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.fragment:fragment-ktx:1.8.9")

    // 任务四：登录接口所需网络请求、JSON 解析与加载动画库。
    implementation("com.google.code.gson:gson:2.13.2")
    implementation("com.squareup.okhttp3:okhttp:5.2.0")
    implementation("com.airbnb.android:lottie:6.6.10")

    // 单元四：加载本地图片和网络图片，以及头像裁剪。
    implementation("com.github.bumptech.glide:glide:5.0.5")
    implementation("androidx.transition:transition:1.6.0")
    implementation("com.github.yalantis:ucrop:2.2.11")

    // 单元五：商铺列表、ViewModel 协程与下拉刷新。
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.2.0")
}
