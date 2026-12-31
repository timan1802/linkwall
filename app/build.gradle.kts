import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

/**
 * GitHub 에 올리는 APK 의 서명 정보. 프로젝트 루트의 github-keystore.properties(git 제외)에서 읽는다.
 * 파일이 없으면 릴리스는 서명 없이 빌드된다.
 */
val keystorePropertiesFile: File = rootProject.file("github-keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) keystorePropertiesFile.reader(Charsets.UTF_8).use { load(it) }
}

android {
    namespace = "dev.linkwall"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.linkwall"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.1.2"
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("github") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("github")
        }
    }

    // yt-dlp 실행 환경(Python)이 ABI 마다 들어 있어, APK 를 나눠 크기를 줄인다.
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = false
        }
    }
    packaging {
        // youtubedl-android 는 .so 로 포장된 실행 파일을 설치 폴더에서 직접 실행하므로 압축이 풀려 있어야 한다.
        jniLibs.useLegacyPackaging = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    androidResources {
        // Android 13+ 의 앱별 언어 설정에 지원 언어를 올린다. 기본 언어는 res/resources.properties.
        generateLocaleConfig = true
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.video)
    implementation(libs.media3.exoplayer)
    implementation(libs.youtubedl.library)

    testImplementation(libs.junit)
    testImplementation(libs.json)
}
