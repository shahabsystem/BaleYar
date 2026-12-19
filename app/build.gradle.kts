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
}
