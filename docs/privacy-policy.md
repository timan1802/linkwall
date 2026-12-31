# 개인정보처리방침 (링크월페이퍼 Play 버전)

- 공개 URL (Play Console에 입력): `https://hellotoday.uk/linkwall/privacy`
- 앱 안의 링크: 화면 탭 맨 아래 (`ui/PrivacyPolicyLink.kt`)
- 원본 파일: `D:/안녕오늘/html/linkwall/privacy.html` (사이트 저장소)
- 배포 (확인 후에만): `D:\안녕오늘\html`에서 `.\deploy.ps1 -Project linkwall` (미리보기 `-DryRun`)

권한, 외부 통신, 저장 항목, 백업 규칙이 바뀌면 처리방침도 고치고 시행일을 갱신한다.

| 처리방침 내용 | 근거 |
|---|---|
| 앱에 인터넷 권한 없음, 주소 검색은 시스템 Geocoder | `AndroidManifest.xml`, `condition/LocationReader.kt` |
| 위치는 장소 조건이 있을 때만, 3분에 한 번까지, 저장 안 함 | `condition/VideoChooser.kt` |
| 고르거나 공유한 영상만 복사 | `video/VideoImporter.kt` |
| 기기 저장 항목 | `condition/RuleStore.kt`, `wallpaper/SlotStore.kt` |
| 백업·기기 이전 제외 | `res/xml/data_extraction_rules.xml` |
