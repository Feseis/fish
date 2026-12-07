import java.util.Properties

plugins {
    id("com.android.application")
}

val keystoreProps = Properties().apply {
    val file = rootProject.file("key.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.feseis.fish"
    compileSdk = 36
    buildToolsVersion = "36.1.0"

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    defaultConfig {
        applicationId = "me.feseis.fish"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 高德 Key 不入库：由根目录 key.properties 提供；缺失时打包仍可通过，但地图不可用
        manifestPlaceholders["amapKey"] = keystoreProps.getProperty("amapKey") ?: ""
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (keystoreProps.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":contract"))
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.activity:activity:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // 员工工作台下拉刷新
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    // 令牌与账号快照加密存储
    implementation("androidx.security:security-crypto:1.1.0")
    // 仅用编码把支付宝 qr_code 渲染成图片，不引入相机与扫描
    implementation("com.google.zxing:core:3.5.3")
    // 支付宝 App 支付，用于直接拉起沙箱支付宝
    implementation("com.alipay.sdk:alipaysdk-android:15.8.42@aar")
    // 3dmap 包已内置定位 SDK，单独再加 com.amap.api:location 会产生重复类
    implementation("com.amap.api:3dmap:10.0.600")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
