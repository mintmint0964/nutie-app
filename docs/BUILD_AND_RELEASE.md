# 누티 안드로이드 앱(TWA) 빌드·배포 안내

컴퓨터를 바꾸거나 초기화해도 이 문서만 보고 다시 빌드·출시할 수 있게 정리했습니다. (최종 정리: 2026-12-21)

## 1. 기본 정보

| 항목 | 값 |
|---|---|
| 패키지명 | `kr.nutie.app` (바꾸면 플레이 스토어에서 다른 앱이 됨 — 절대 변경 금지) |
| 방식 | TWA(크롬 연결형). 화면은 휴대폰 크롬이 그림 |
| 시작 주소 | `https://nutie.kr/?utm_source=android_app` (`nutie/src/main/res/values/strings.xml`의 `launch_url`) |
| TWA를 못 쓸 때 | 크롬 맞춤 탭(Custom Tabs)으로 엶. 웹뷰로는 열지 않음(`FALLBACK_STRATEGY=customtabs`) |
| 앱 아이콘 | `nutie/src/main/res/mipmap-*/ic_launcher.png`, `ic_launcher_round.png` |
| 알림 아이콘 | `nutie/src/main/res/drawable/ic_notification.xml` |
| 현재 버전 | versionCode **10** / versionName **2.0.0** |
| 플레이 콘솔 업로드 기록(2026-12-21 확인) | 1.0.0(1, 2), 1.0.2(3), 1.0.3(4), 1.0.4(5), 1.0.5(6), 1.0.6(7) — **가장 큰 버전코드 7** |

새로 올릴 때마다 `nutie/build.gradle.kts`의 `versionCode`를 직전 업로드보다 1 이상 크게, `versionName`도 함께 올립니다.

## 2. 서명 키 (가장 중요)

플레이 앱 서명(Google Play로 보호됨)을 씁니다. 키는 두 종류입니다.

| 키 | 누가 보관 | SHA-256 |
|---|---|---|
| 앱 서명 키(현재) | 구글이 보관(분실 걱정 없음) | `FB:34:31:BF:3D:DA:7C:57:D0:87:EC:EE:BF:2C:9E:7A:08:A7:50:99:A8:A1:DB:BC:83:3E:DB:92:C7:32:B1:BE` |
| 이전 앱 서명 키(2026-09-14) | 구글이 보관 | `15:5F:A4:63:59:CB:4A:AB:63:6A:2F:E0:22:E7:AB:DC:31:61:64:CD:C8:85:B0:67:D2:28:91:43:D6:7F:86:8A` |
| 업로드 키(새 키, 2026-12-21 재설정 요청) | **운영자가 보관** — 레노버 노트북 `C:\Users\mintm\NutieSigning\nutie-upload.jks`, 별칭 `nutie-upload` | `54:11:A6:1F:47:A1:5F:E8:C4:0F:BB:87:BF:F3:95:3D:F7:E6:8C:D8:C0:76:82:F2:CA:2F:8A:5C:7D:22:D1:BE` |
| 업로드 키(예전, 분실) | 이전 노트북 초기화로 분실 | `3C:E9:55:34:81:CD:54:3E:B6:B5:6B:CA:45:34:66:8C:2F:09:6E:27:58:E2:2C:AE:F1:11:51:40:FC:16:07:2D` |

- AAB는 **업로드 키**로 서명해서 올립니다. 위 업로드 키 지문과 다른 키로 서명하면 플레이 콘솔이 업로드를 거부합니다.
- 내 .jks가 맞는 키인지 확인: `keytool -list -v -keystore 파일.jks` → SHA256 값이 위 업로드 키 지문과 같아야 함.
- 업로드 키를 잃어버렸으면: 플레이 콘솔 → 누티 → 테스트 및 출시 → 설정 → 앱 무결성 → 앱 서명 → 업로드 키 **재설정 요청**. 새 키를 만들고(`keytool -genkeypair -v -keystore nutie-upload.jks -alias nutie-upload -keyalg RSA -keysize 2048 -validity 10000`), `keytool -export -rfc -keystore nutie-upload.jks -alias nutie-upload -file upload_certificate.pem`로 만든 인증서를 올립니다. 승인까지 보통 1~2일.
- **백업 필수**: .jks 파일과 비밀번호를 ① 외장 SSD ② 비밀번호 관리자(또는 개인 클라우드 비공개 폴더) 두 곳 이상에 보관. 저장소(GitHub)에는 절대 올리지 않습니다(.gitignore에 *.jks 등록됨).

## 3. 사이트 연결(Digital Asset Links)

- 주소창 없이 열리려면 `https://nutie.kr/.well-known/assetlinks.json`에 **앱 서명 키** 지문이 있어야 합니다.
- 누티 Railway 운영 서비스 변수 `ANDROID_ASSETLINKS_SHA256` (여러 개면 쉼표). 2026-12-21 현재·이전 앱 서명 키 지문 두 개 등록 완료(쉼표로 구분, 업로드 키 지문은 넣지 않음).
- 패키지명을 바꿔야 할 때만 `ANDROID_PACKAGE_NAME` (기본값 kr.nutie.app).
- 서버 코드: Nutie 저장소 `server/index.js`의 `/.well-known/assetlinks.json` — 지문을 대문자로 바꾸고 `AA:BB:…`(32바이트) 형식만 통과시킴. 형식이 틀리면 `[]`가 나옴.
- 구글 쪽 확인(최대 1시간 캐시):
  `https://digitalassetlinks.googleapis.com/v1/assetlinks:check?source.web.site=https://nutie.kr&relation=delegate_permission/common.handle_all_urls&target.android_app.package_name=kr.nutie.app&target.android_app.certificate.sha256_fingerprint=<앱 서명 키 SHA-256>` → `"linked": true`면 정상.

## 4. 빌드 (GitHub Actions — 컴퓨터에 안드로이드 스튜디오가 없어도 됨)

1. GitHub → nutie-app → Actions → **Build Nutie Android (TWA)** → Run workflow (브랜치 선택).
2. 결과:
   - 업로드 키 비밀값이 **없으면**: 서명 전 AAB가 `ci-builds` 브랜치 `nutie/nutie-release-unsigned.aab`로 올라감(+ `BUILD_INFO.txt`에 어떤 커밋인지 기록).
   - 비밀값이 **있으면**: 서명된 AAB가 실행 화면 Artifacts(`nutie-android-번호`)에 생김.
3. 서명 전 AAB를 내 컴퓨터에서 서명(JDK의 jarsigner):
   ```
   jarsigner -verbose -sigalg SHA256withRSA -digestalg SHA-256 -keystore nutie-upload.jks nutie-release-unsigned.aab nutie-upload
   jarsigner -verify nutie-release-unsigned.aab   (jar verified 확인)
   keytool -printcert -jarfile nutie-release-unsigned.aab   (SHA256이 업로드 키 지문과 같은지 확인)
   ```
   - 레노버 노트북에서는 `C:\Users\mintm\NutieSigning\sign-nutie-aab.bat`을 더블클릭하면 해시 확인 → 키 확인 → 서명 → 검증까지 자동으로 하고, 비밀번호만 직접 입력합니다(새 AAB를 받으면 스크립트 안의 파일명·해시를 바꿔야 함).
4. (선택) GitHub에서 바로 서명하려면 저장소 Settings → Secrets → Actions에 `NUTIE_UPLOAD_KEYSTORE_BASE64`(.jks를 base64), `NUTIE_UPLOAD_STORE_PASSWORD`, `NUTIE_UPLOAD_KEY_ALIAS`, `NUTIE_UPLOAD_KEY_PASSWORD` 등록.

## 5. 플레이 콘솔 올리기

1. 테스트 및 출시 → 내부 테스트 → 새 버전 만들기 → AAB 업로드 → 출시 노트 → 검토 후 출시.
2. 휴대폰에 **예전 웹뷰 앱(1.0.x)이 깔려 있으면 먼저 삭제**하고, 내부 테스트 참여 링크로 새로 설치.

## 6. 실제로 TWA로 열렸는지 확인(진단)

| 보이는 것 | 뜻 |
|---|---|
| 주소창 없음, 크롬 메뉴 없음 | 정상 TWA(사이트 연결 인증 성공) |
| 위에 얇은 주소 표시줄(nutie.kr)이 보임 | TWA는 떴지만 사이트 연결 인증 실패 → 3번 확인 |
| 주소창 + 닫기(X) 버튼 | TWA 미지원 브라우저 → 크롬 맞춤 탭(Custom Tabs)으로 열림 |

서버 기록(Railway → nutie → production → HTTP 로그, 또는 RailQL `http{client_ua:Android}`)의 브라우저 정보(User-Agent):
- `NutieAndroid/1.1` 포함 → **예전 웹뷰 앱(1.0.x)** 이 아직 실행 중
- `; wv)` 포함 → 웹뷰(누티 2.0.0은 웹뷰를 쓰지 않으므로 다른 앱의 인앱 브라우저)
- 일반 크롬 표시(`Chrome/…`, `wv` 없음) → 크롬(TWA 또는 크롬 브라우저)
- 앱 설치 직후 `GoogleAssociationService`가 `/.well-known/assetlinks.json`을 가져가면 연결 인증을 시도한 것
- Google 애널리틱스에서 소스 `android_app`(시작 주소의 utm_source)으로 들어온 방문 = 앱(TWA·맞춤 탭)에서 연 방문

USB로 PC에 연결해 확인하는 방법: 휴대폰 개발자 옵션 → USB 디버깅 → PC 크롬 `chrome://inspect` → 누티 앱 페이지가 보이면 크롬에서 실행 중(TWA). `adb shell pm get-app-links kr.nutie.app`에서 `nutie.kr: verified`면 링크 인증 성공.

## 7. 기존 웹뷰 앱(1.0.x) 대비 기능

| 기능 | 2.0.0(TWA)에서 |
|---|---|
| 로그인(일반·카카오·네이버·구글) | 크롬 쿠키 사용. 구글 로그인은 웹뷰에서 막히던 것이 크롬에서는 정상 |
| 사진 업로드 | 크롬의 파일 선택(안드로이드 사진 선택기) 사용 |
| 파일 다운로드 | 크롬 다운로드 관리자 사용(예전 웹뷰 앱은 다운로드 처리 기능이 없었음) |
| 외부 링크 | 다른 사이트는 앱 안에서 주소 표시줄과 함께 열림, 닫으면 누티로 복귀 |
| 뒤로가기 | 크롬 방문 기록대로 뒤로, 첫 화면에서 누르면 앱 종료 |
| 푸시 알림 | 크롬 알림 위임으로 앱 이름·아이콘 표시 |

## 8. 컴퓨터를 새로 설정할 때 준비물

- Git, JDK 17 이상(서명·키 확인용 keytool/jarsigner) — 빌드는 GitHub Actions가 하므로 안드로이드 스튜디오는 선택
- 백업해 둔 업로드 키(.jks)와 비밀번호
- GitHub(mintmint0964), 플레이 콘솔, Railway 계정 로그인
