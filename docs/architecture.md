# 구조

코드는 `app/src/main/java/dev/linkwall/` 아래에 있다.

| 폴더 | 하는 일 |
|---|---|
| `link/` | 공유 텍스트에서 지원하는 사이트의 주소를 찾는다. |
| `video/` | yt-dlp(youtubedl-android)로 영상을 받아 보관한다. 실패하면 yt-dlp 를 업데이트하고 한 번 더 시도한다. |
| `condition/` | 시간과 장소 규칙. `VideoChooser` 가 지금 맞는 규칙의 영상을, 없으면 평소 영상을 고른다. |
| `wallpaper/` | 화면별로 지정한 영상을 라이브 배경화면으로 재생한다. 지정한 영상이 없는 화면에는 휴대폰 기본 배경을 그린다. |
| `ui/` | 화면. 아래 탭 3개(화면, 영상, 조건)와 영상 상세, 조건 편집으로 나뉜다. 가로로 돌리면 탭이 옆에 선다. |

## 시간·장소 조건

- 한 규칙에 시간과 장소를 모두 켜면 둘 다 맞아야 한다. 규칙이 겹치면 목록 위쪽(나중에 만든 것)이 이긴다.
- 위치는 배경화면이나 잠금화면이 보일 때만, 3분에 한 번까지 확인한다. 30분 넘게 확인하지 못하면 모르는 것으로 본다.
- '위치 항상 허용' 권한은 쓰지 않는다. 안드로이드 9 실기기와 16 에뮬레이터에서, 앱을 끈 채 배경화면만으로 위치가 확인되는 것을 보았다.

## 테스트와 빌드

```bash
./gradlew testDebugUnitTest assembleDebug
```

APK 는 CPU 종류별로 `app/build/outputs/apk/debug/` 에 생긴다. 요즘 휴대폰은 `app-arm64-v8a-debug.apk` 를 쓴다.

JDK 21과 Android SDK 가 필요하다. USB 디버깅을 켠 휴대폰을 연결했다면 `./gradlew installDebug` 로 바로 설치할 수 있다.

GitHub 에 올리는 APK 는 `./gradlew assembleRelease` 로 만든다. 서명 정보는 프로젝트 루트의 `github-keystore.properties`(git 제외)에서 읽고, 파일이 없으면 서명 없이 빌드된다.
