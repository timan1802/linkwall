# 링크월페이퍼 Play 출시 체크리스트

## 빌드 (0.1.0 / versionCode 1)
- [x] 패키지명 `uk.hellotoday.linkwall`. **첫 업로드 뒤에는 못 바꾼다**
- [x] 업로드 키 `D:/keys/linkwall/linkwall-upload.jks`, 비밀번호는 `keystore.properties`(git 제외)
- [ ] 업로드 키와 `keystore.properties` 백업
- [x] `./gradlew testDebugUnitTest lintDebug bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`
- [x] R8 켬
- [x] 에뮬레이터(API 36) 릴리스 APK: 영상 고르기, 공유로 가져오기, 배경 적용, 주소 검색, 조건 저장, 읽을 수 없는 파일 안내
- [x] 갤럭시 S23(안드로이드 17) 릴리스 APK (2026-12-31): 120MB 4K 영상, 배경화면과 잠금화면 재생, 장소 조건 전환, 앱을 닫은 뒤 위치 확인
- [ ] 실기기에서 재부팅 뒤 재생 확인

## Play Console
- [x] 처리방침 페이지 배포 (`docs/privacy-policy.md`, 2027-01-01 HTTP 200)
- [x] 앱 만들기: 기본 언어 en-US, 앱, 무료 (앱 ID 4975107387783964149)
- [x] 스토어 등록정보 11개 언어 (`docs/store/`). 이미지는 영어와 한국어만 있고 나머지는 영어 이미지를 쓴다
- [x] AI 애셋 선언: 아이콘과 그래픽 이미지에 AI 라벨. 스크린샷은 실제 화면이라 제외
- [x] 앱 콘텐츠 선언, 콘텐츠 등급
- [x] 국가: 전체 (177개 국가/지역과 기타 국가)
- [x] 프로덕션 0.1.0 검토 제출 (2027-01-01)
- [ ] 검토 결과 확인

### 제출한 앱 콘텐츠 답변
- 광고 없음, 로그인 없음, 광고 ID 미사용, 정부·금융·건강 해당 없음
- 위치: 포그라운드 권한만 선언. `ACCESS_BACKGROUND_LOCATION` 없음
- 데이터 보안: 수집·공유 안 함. 영상과 위치는 기기 안에서만 처리한다. 주소 검색어는 시스템 Geocoder 가 제공자(대부분 Google)로 보내는데, 앱이 보내는 것이 아니라고 판단했다
- 타겟층: 만 18세 이상

## 스토어 등록정보

[docs/store/listing-ko.md](store/listing-ko.md)
