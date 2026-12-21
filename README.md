# Nutie Android Apps

누티와 누티스쿨의 Android 네이티브 셸 프로젝트입니다.

## 앱
- `nutie` — 누티 / `kr.nutie.app` / https://nutie.kr — **2.0.0부터 크롬 연결형(TWA)** (2026-12-11)
- `nutieschool` — 누티스쿨 / `kr.nutieschool.app` / https://nutieschool.kr — WebView (변경 없음)

### 누티(TWA) 동작
- 휴대폰의 크롬이 https://nutie.kr 을 주소창 없이 연다. 사이트를 고치면 앱에 바로 반영된다.
- 누티 사이트의 푸시 알림(종 → 휴대폰 알림 켜기)이 앱 이름·아이콘으로 온다(크롬 알림 위임).
- 주소창을 숨기려면 nutie.kr/.well-known/assetlinks.json 에 **플레이 콘솔 '앱 서명 키' SHA-256 지문**이 있어야 한다.
  누티 Railway 변수 `ANDROID_ASSETLINKS_SHA256` 에 지문을 넣으면 된다(여러 개면 쉼표).
- TWA를 쓸 수 없는 휴대폰은 웹뷰가 아닌 크롬 맞춤 탭(Custom Tabs)으로 연다(2026-12-21 변경).
- 빌드·서명·배포·진단 절차 전체: [docs/BUILD_AND_RELEASE.md](docs/BUILD_AND_RELEASE.md)

### 빌드(GitHub Actions: Build Nutie Android (TWA))
- 저장소 Secrets 에 `NUTIE_UPLOAD_KEYSTORE_BASE64`(업로드 키 .jks 를 base64 로), `NUTIE_UPLOAD_STORE_PASSWORD`, `NUTIE_UPLOAD_KEY_ALIAS`, `NUTIE_UPLOAD_KEY_PASSWORD` 를 넣으면 서명된 AAB 가 만들어진다.
- 결과물: Actions 실행 화면 → Artifacts → `nutie-android-번호` (debug APK, release AAB)
- versionCode 는 플레이 콘솔에 이미 올린 번호보다 커야 한다(현재 10, 플레이 콘솔 최대 업로드 7 — 2026-12-21 확인).

## 급식사진 테스트
1. Android Studio에서 프로젝트를 엽니다.
2. 실제 Android 휴대폰을 연결합니다.
3. `nutie` 또는 `nutieschool` 실행 구성을 선택해 실행합니다.
4. 로그인 후 급식사진 자동업로드 화면으로 이동합니다.
5. `사진 선택`을 누릅니다.
6. Android Photo Picker에서 삼성 갤러리에서 편집한 최신 사진이 표시되는지 확인합니다.
7. 선택 후 웹 미리보기와 실제 업로드 파일이 동일한지 확인합니다.

## Play Console
릴리스 AAB는 각 모듈별로 따로 생성합니다.
- 누티: `nutie` 모듈의 signed Android App Bundle
- 누티스쿨: `nutieschool` 모듈의 signed Android App Bundle

처음 생성하는 업로드 키(keystore)는 이후 업데이트에도 필요하므로 반드시 안전하게 보관하세요.
