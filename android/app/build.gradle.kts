import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val telegramProperties = Properties().apply {
    val file = rootProject.file("telegram.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun telegramConfig(name: String): String =
    telegramProperties.getProperty(name)?.trim().orEmpty()

val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun keystoreConfig(name: String, env: String): String? =
    keystoreProperties.getProperty(name)?.trim()?.takeIf { it.isNotEmpty() }
        ?: System.getenv(env)?.trim()?.takeIf { it.isNotEmpty() }

android {
    namespace = "com.skaone.invoice"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.skaone.invoice"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "TELEGRAM_BOT_TOKEN", "\"${telegramConfig("TELEGRAM_BOT_TOKEN")}\"")
        buildConfigField("String", "TELEGRAM_CHAT_ID", "\"${telegramConfig("TELEGRAM_CHAT_ID")}\"")
        buildConfigField("String", "TELEGRAM_TOPIC_ID", "\"${telegramConfig("TELEGRAM_TOPIC_ID")}\"")
    }

    signingConfigs {
        create("release") {
            val storeFilePath = keystoreConfig("storeFile", "ANDROID_KEYSTORE_PATH")
            val storePass = keystoreConfig("storePassword", "ANDROID_KEYSTORE_PASSWORD")
            val alias = keystoreConfig("keyAlias", "ANDROID_KEY_ALIAS")
            val keyPass = keystoreConfig("keyPassword", "ANDROID_KEY_PASSWORD")

            if (storeFilePath != null && storePass != null && alias != null && keyPass != null) {
                storeFile = rootProject.file(storeFilePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        release {
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile != null) {
                signingConfig = releaseSigning
            }
            isMinifyEnabled = false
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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("dev.chrisbanes.haze:haze:1.1.1")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.11.0")

    implementation("androidx.security:security-crypto:1.1.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
