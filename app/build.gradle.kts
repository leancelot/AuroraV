plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "app.aurorav.next"
    compileSdk = 37
    defaultConfig {
        applicationId = "app.aurorav.next"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0-novo"
    }
    // App novo isolado: fontes proprias, sem codigo do Grace.
    sourceSets {
        getByName("main") {
            java.srcDirs("src-novo/java")
            res.srcDirs("src-novo/res")
            manifest.srcFile("src-novo/AndroidManifest.xml")
        }
        getByName("test") { java.setSrcDirs(listOf("src-novo/test")) }
        getByName("androidTest") { java.setSrcDirs(emptyList<java.io.File>()) }
    }
    signingConfigs {
        create("aurora") {
            val ksPath = System.getenv("AURORA_KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("AURORA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("AURORA_KEY_ALIAS") ?: "aurora"
                keyPassword = System.getenv("AURORA_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        // CI existente roda assembleDebug: debug otimizado e assinado com a
        // chave fixa quando o segredo esta presente.
        debug {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules-novo.pro")
            if (!System.getenv("AURORA_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("aurora")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules-novo.pro")
            if (!System.getenv("AURORA_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("aurora")
            }
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true }
}
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
}
