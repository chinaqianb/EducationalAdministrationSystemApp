plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.10"
    //json序列化的插件
}

android {
    namespace = "com.example.educationaladministrationsystem"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.educationaladministrationsystem"
        minSdk = 26
        targetSdk = 36
        versionCode = 31
        versionName = "1.4.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
androidComponents {
    onVariants(selector().withBuildType("debug")) { variant ->
        variant.outputs.forEach { output ->
            // 强制类型转换，以访问可写的 outputFileName 属性
            val variantOutput = output as com.android.build.api.variant.impl.VariantOutputImpl


            variantOutput.outputFileName.set("EAS-debug-${output.versionName.get()}.apk")
        }
    }
    onVariants(selector().withBuildType("release")) { variant ->
        variant.outputs.forEach { output ->
            // 强制类型转换，以访问可写的 outputFileName 属性
            val variantOutput = output as com.android.build.api.variant.impl.VariantOutputImpl


            variantOutput.outputFileName.set("EAS-${output.versionName.get()}.apk")
        }
    }
}


dependencies {
    //lucide-icon库
    implementation("com.composables:icons-lucide-android:2.2.1")
    //导航
    implementation("androidx.navigation:navigation-compose:2.8.5")
    //声明式api接口
    implementation("com.squareup.retrofit2:retrofit:3.0.0")//客户端
    implementation("com.squareup.retrofit2:converter-scalars:2.9.0")
    //拦截器
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:3.0.0")
    //http客户端
    implementation("com.squareup.okhttp3:okhttp:5.4.0")
    implementation("com.squareup.okhttp3:logging-interceptor:5.4.0")
    //json解析
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")
    //本地存储
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    //MVVM
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.0")
    //coil
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-gif:2.7.0")
    //markdown
    implementation("com.mikepenz:multiplatform-markdown-renderer:0.38.0")
    implementation("com.mikepenz:multiplatform-markdown-renderer-m3:0.38.0")
    //更新app库
    implementation("io.github.chiclaim:downloader:1.0.2")
    //ksoup
    // Required core library
    implementation("com.fleeksoft.ksoup:ksoup:0.2.6")
    implementation("com.fleeksoft.ksoup:ksoup-network:0.2.6")
    //widget
    implementation("androidx.glance:glance:1.2.0")
    implementation("androidx.glance:glance-appwidget:1.2.0")
    implementation("androidx.glance:glance-material3:1.2.0")
    //worker
    implementation("androidx.work:work-runtime-ktx:2.12.0")

    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation("androidx.activity:activity-compose:1.8.0")
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}