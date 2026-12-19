plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

android {
    namespace = "ir.hamed.baleyar"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.hamed.baleyar"
        minSdk = 30
        targetSdk = 35
        versionCode = 3
        versionName = "0.3.0"
    }

    // هماهنگ‌سازی نسخه Java و Kotlin برای جلوگیری از خطای JVM target
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
