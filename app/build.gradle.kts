plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.edubelkurs"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.edubelkurs"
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
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.fragment)
    implementation(libs.material)
    implementation(libs.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(libs.rxjava)
    implementation("com.patrykandpatrick.vico:compose:3.3.1")
    // Если в проекте используется дизайн Material 3:
    implementation("com.patrykandpatrick.vico:compose-m3:1.13.0")
    // В build.gradle.kts (:app) в блоке dependencies:
    implementation("com.patrykandpatrick.vico:views:2.0.0-alpha.28") // Укажите вашу версию
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    implementation("co.yml:ycharts:2.1.0")
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    // Retrofit 2 для сетевых запросов к нашему Ktor серверу
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    // Конвертер Gson (чтобы Android понимал JSON, который отдает сервер)
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

}