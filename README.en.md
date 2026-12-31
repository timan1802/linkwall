<div align="center">

<img src="docs/images/icon.png" width="112" alt="LinkWall icon">

# LinkWall

An Android app that turns videos from TikTok, YouTube and Instagram into your home and lock screen wallpaper

[한국어](README.md) | English

</div>

<p align="center">
  <img src="docs/images/screens-en.png" width="30%" alt="The videos now showing on the lock screen and home screen">
  <img src="docs/images/videos-en.png" width="30%" alt="A box for pasting a link and the list of saved videos">
  <img src="docs/images/condition-en.png" width="30%" alt="The rule editor with days, times and a place">
</p>

While watching a video, tap **Share** and choose LinkWall. You don't have to download and move files yourself, and there are no ads or payments.

## Features

- **Add videos from the share menu**: choose LinkWall in the TikTok, YouTube or Instagram share menu, or paste a link.
- **A different video on each screen**: set the home screen and lock screen together or separately.
- **Videos that change with time and place**: create rules such as only at home after work, or only on weekend mornings.
- **Back to your default wallpaper**: a screen without a video shows your phone's default wallpaper.

## How to use

1. In TikTok, YouTube or Instagram, tap **Share** on a video and choose **LinkWall**.
2. When the video is ready, tap **Home and lock screens**, **Home screen** or **Lock screen**.
3. The first time, Android asks you to confirm. Tap **Set wallpaper** to finish.

To change videos by time or place, tap **Create a time or place rule** on the video screen. If you turn on both time and place, the video plays only when both match. If rules overlap, the one higher in the list plays.

## Install

LinkWall needs Android 8.0 or later.

1. On your phone, open the [latest release](https://github.com/timan1802/linkwall/releases/latest).
2. Download the file ending in `arm64-v8a.apk`. It works on most current phones. If it won't install on an older phone, download `armeabi-v7a.apk`.
3. Open the file. If Android warns about unknown apps, allow installs from the browser you are using.

To build it yourself, see the [architecture notes](docs/architecture.md#테스트와-빌드) (in Korean).

## Good to know

- Only public videos work. Videos over 10 minutes and live streams don't.
- The wallpaper plays without sound.
- Getting a video can fail when a site changes. The app then updates its extractor (yt-dlp) and tries once more. For YouTube this can take a few minutes.
- Downloading videos may go against a site's terms. Use only videos you made or have permission to use.
- This is a personal project and is not affiliated with TikTok, YouTube or Instagram.

## Privacy

- There are no accounts, ads or analytics. Videos and rules are stored only on your phone.
- Location is checked only if you create a place rule, at most about every 3 minutes, while the screen is visible. It is compared on your phone and no location history is kept.
- When you search for a place by address, the address is sent to your phone's address search service, which is Google on most phones.

## Feedback and development

Report bugs and ideas in [Issues](https://github.com/timan1802/linkwall/issues). To explore the code, start with the [architecture notes](docs/architecture.md) (in Korean).

## License

[GPL-3.0](LICENSE). LinkWall uses [yt-dlp](https://github.com/yt-dlp/yt-dlp) and [youtubedl-android](https://github.com/JunkFood02/youtubedl-android) to get videos.
