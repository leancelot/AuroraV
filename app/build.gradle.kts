plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "app.aurorav.next"
    compileSdk = 37
    buildToolsVersion = "36.1.0"
    defaultConfig {
        applicationId = "app.aurorav.next"
        minSdk = 28
        targetSdk = 37
        versionCode = 17
        versionName = "1.0.0-novo"
    }
    // App novo isolado: fontes proprias, sem codigo do Grace.
    sourceSets {
        getByName("main") {
            kotlin.directories.clear()
            kotlin.directories.add(file("src-novo/java").path)
            java.directories.clear()
            res.directories.clear()
            res.directories.add(file("src-novo/res").path)
            manifest.srcFile("src-novo/AndroidManifest.xml")
        }
        getByName("test") {
            kotlin.directories.clear()
            kotlin.directories.add(file("src-novo/test").path)
            java.directories.clear()
        }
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
            optimization { enable = true }
            if (!System.getenv("AURORA_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("aurora")
            }
        }
        release {
            optimization { enable = true }
            if (!System.getenv("AURORA_KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("aurora")
            }
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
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
