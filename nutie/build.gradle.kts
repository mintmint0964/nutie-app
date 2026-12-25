plugins {
    id("com.android.application")
}

android {
    namespace = "kr.nutie.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "kr.nutie.app"
        minSdk = 24
        targetSdk = 36
        // 2026-12-11: 웹뷰 앱(1.0.x) → 크롬 연결형(TWA) 2.0.0. 플레이 콘솔에 올린 버전보다 커야 한다.
        // 2026-12-21 플레이 콘솔 확인: 지금까지 올린 가장 큰 versionCode 는 7(1.0.6). 10은 아직 미업로드.
        // 2026-12-21: 구글 플레이는 2026-08-31부터 새 업로드에 targetSdk 36(Android 16) 이상을 요구한다.
        // 2026-12-25: 10(2.0.0)은 비공개 테스트에 올라가 있음.
        versionCode = 11
        versionName = "2.0.1"
    }

    // 서명: GitHub Actions 비밀값(업로드 키)이 있으면 release 빌드에 서명한다. 없으면 서명 없이 빌드.
    val keystorePath = System.getenv("NUTIE_UPLOAD_KEYSTORE")
    signingConfigs {
        if (!keystorePath.isNullOrBlank()) {
            create("upload") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("NUTIE_UPLOAD_STORE_PASSWORD")
                keyAlias = System.getenv("NUTIE_UPLOAD_KEY_ALIAS")
                keyPassword = System.getenv("NUTIE_UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (!keystorePath.isNullOrBlank()) signingConfig = signingConfigs.getByName("upload")
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // 구글 크롬 팀의 TWA 도우미 라이브러리(LauncherActivity·알림 위임·웹뷰 대체)
    // 2.7 부터 크롬이 열리면 시작 화면이 바로 닫힌다. 2.5.0 은 로딩 그림이 뒤에 남고, 앱 아이콘을 눌러도 마지막 화면만 다시 보였다.
    implementation("com.google.androidbrowserhelper:androidbrowserhelper:2.8.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    // 오래된 kotlin-stdlib-jdk7/jdk8 과 새 kotlin-stdlib 가 겹치지 않도록 버전을 맞춘다
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.8.22"))
}
