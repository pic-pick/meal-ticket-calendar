# 식권 캘린더 배포 체크리스트

최종 점검일: 2026-07-22

## 현재 상태

- 앱 번들 생성 확인: `app/build/outputs/bundle/release/app-release.aab`
- `targetSdk = 36`, `compileSdk = 36`
- 기기 내부 저장소만 사용하며 네트워크, 로그인, 광고 SDK를 사용하지 않음
- 앱 내부 개인정보 처리방침 화면 추가 완료

## 1. 업로드 키 준비

Google Play 업로드용 키스토어를 만든 뒤 루트에 `keystore.properties`를 생성합니다.

```bash
cp keystore.properties.example keystore.properties
mkdir -p release
keytool -genkeypair \
  -v \
  -keystore release/mealticket-upload.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

그 다음 `keystore.properties`의 비밀번호 값을 실제 값으로 수정합니다.

## 2. 릴리스 번들 생성

```bash
./gradlew --no-daemon clean bundleRelease
```

생성 파일:

- `app/build/outputs/bundle/release/app-release.aab`

`keystore.properties`가 있으면 업로드 키로 서명되고, 없으면 Play 업로드용으로 쓰지 말아야 합니다.

## 3. 개인정보 처리방침 공개 URL 준비

Play Console에는 공개된 개인정보 처리방침 링크가 필요합니다. `docs/privacy-policy.md` 내용을 실제 연락처로 수정한 뒤 공개 URL로 게시하세요.

## 4. Play Console 등록 순서

1. Play Console에서 새 앱 생성
2. 기본 언어와 앱 이름 입력
3. `app-release.aab` 업로드
4. App content에서 Data safety 작성
5. Store listing에 설명, 아이콘, 스크린샷 등록
6. Internal testing으로 먼저 배포
7. 확인 후 Production 릴리스 생성

## 5. 스토어 등록 메모

- 현재 코드 기준으로 Data safety는 "수집/공유 없음"에 가깝지만, 제출 전 사용 SDK와 권한을 다시 확인해야 합니다.
- 최소 2장의 스크린샷이 필요하고, 노출 최적화를 위해 1080px 이상 스크린샷 4장 이상 준비하는 편이 좋습니다.
- 버전을 다시 올릴 때는 `versionCode`를 반드시 증가시켜야 합니다.
