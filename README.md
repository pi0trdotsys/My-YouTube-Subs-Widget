<div align="center">

# My YouTube Subs Widget

**An Android home-screen widget with your YouTube subscriber count, and a notification when somebody new subscribes.**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/pi0trdotsys/My-YouTube-Subs-Widget)](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![License](https://img.shields.io/github/license/pi0trdotsys/My-YouTube-Subs-Widget)](LICENSE)

[**Download**](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest) · [Changelog](CHANGELOG.md) · [How the app is built](android/README.md) · [Report a problem](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/issues)

</div>

The widget shows the number of subscribers without opening YouTube. The app asks YouTube for it about every 15 minutes and tells you when it has grown. You need the ID of the channel and your own key to the YouTube API; [here is where to get them](#channel-id-and-api-key).

On the phone the app is called **My YouTube Subs**. It speaks English and Polish.

## Screenshots

| Preview in the app | In dark mode |
|---|---|
| <img src="docs/screenshots/en/app.png" width="270" alt="The app: a drawing of a phone with the red widget, the YouTube logo, the number 1,247,893 and the word subscribers"> | <img src="docs/screenshots/en/app-dark.png" width="270" alt="The same screen in dark mode"> |

Four ready-made styles of the widget on the home screen, here in size 4×2:

| YouTube Red | Dark Mode |
|---|---|
| <img src="docs/screenshots/en/widget-red.png" width="380" alt="Red widget with the YouTube logo, the number 1,247,893 and the word subscribers"> | <img src="docs/screenshots/en/widget-dark.png" width="380" alt="Black widget with a red logo"> |
| **Minimal White** | **Glass** |
| <img src="docs/screenshots/en/widget-white.png" width="380" alt="White widget with a red logo and dark text"> | <img src="docs/screenshots/en/widget-glass.png" width="380" alt="Half-transparent widget with the logo above the number"> |

A notification about a new subscriber:

<img src="docs/screenshots/en/notification.png" width="480" alt="Notification: New subscriber! Pixel Kitchen now has 84,214 subscribers">

The channel and the numbers are made up.

## Features

- **Subscriber count on the home screen:** the widget starts at 2×1 and can be stretched in both directions. Even the smallest one keeps the logo and the number.
- **Notifications about new subscribers:** each one says how many people have joined and what the total is now. You can turn them off.
- **Checks in the background:** about every 15 minutes, also after the phone restarts, and at once when you tap **Refresh now**.
- **Four ready-made styles:** YouTube Red, Dark Mode, Minimal White and Glass.
- **Your own look:** horizontal, vertical or compact layout, a solid, gradient or semi-transparent background, three colors, a larger number, and the word "subscribers" shown or hidden.
- **Preview in the app:** every change shows at once on a drawing of a phone.
- **English and Polish:** the app, the widget and the notifications follow the language of the phone, or the one you choose under **Language**.
- **Updates from inside the app:** you see every change first, then the app downloads, checks and installs the new version.

## Getting started

### Install

1. On a phone with Android 8 or newer, download the APK from the [latest release](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest).
2. Open the file. Android asks whether your browser may install apps; allow it and confirm.
3. Open the app and allow notifications if Android asks about them.
4. Under **Channel data** enter the [channel ID and the API key](#channel-id-and-api-key), then tap **Save and refresh**. Until YouTube sends a number, the widget shows “—”. If it does not come, the reason is in the same place in the app.
5. Tap **Add the widget to the home screen**. If there is no such button, press and hold an empty spot on the home screen, open the widget list and find the app there.

### Update

The app looks for a new version when you open it, at most every 6 hours. About once a day it also checks in the background, even if you never open it, and sends one notification per version, with the list of changes and an **Update** button. A switch in the **Updates** section turns the notifications off. Before the update it lists every change since your version, including the versions you skipped. Then it downloads the APK, checks its SHA-256, package name, version and signature, and hands it to Android. The first time, Android asks whether My YouTube Subs may install apps. Your settings and the widget stay, and after the update the app shows once what is new.

You can also check yourself under **Updates** at the bottom of the screen, where the history of changes is kept.

Version 1.0.0 can't update itself. Install the new APK over the old one once.

### Build from source

You need JDK 17 and the Android SDK (API 36).

```sh
git clone https://github.com/pi0trdotsys/My-YouTube-Subs-Widget.git
cd My-YouTube-Subs-Widget/android
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

If Gradle can't find the SDK, create `android/local.properties` with the line `sdk.dir=...`; Git ignores this file. Your own build is signed with a different key than the released one, so uninstall the released app first. This deletes its settings.

## Channel ID and API key

- **Channel ID** starts with `UC`, for example `UC_x5XG1OV2P6uZZ5FSM9Ttw`. It is a part of addresses like `youtube.com/channel/UC...`. You can also find the ID of your own channel in the [advanced settings](https://support.google.com/youtube/answer/3250431) of YouTube.
- **API key** comes from the [Google Cloud console](https://console.cloud.google.com/). Create a project, open **APIs & Services**, enable **YouTube Data API v3**, then create an **API key** under **Credentials**. Restrict it there to this one API, so that it is of no use for anything else.

## How it counts

- The app compares the number from YouTube with the last one it saved. A notification comes only when the number has grown. The first reading and a change of channel don't give one.
- Android allows such work in the background at most every 15 minutes and may delay it to save the battery. A notification comes with the next check, not at the moment somebody subscribes.
- YouTube rounds the number down to three digits followed by zeros, so 12,345 subscribers appear as 12,300. Only channels with fewer than 1000 subscribers get an exact number and a notification about every single person.
- Without an internet connection the last number stays, and the app tries again later.

## Privacy

- The app connects to two places. Google's YouTube API gets the channel ID and your key. GitHub is asked for the list of this project's releases, and an update is downloaded when you tap the button; it gets neither the channel ID nor the key. Both see your IP address, like any website.
- The channel ID, the key and the look of the widget are stored on the phone, without encryption. If Android's own backup is turned on, it may include them.
- There is no account and no analytics.

## Tech stack

- **Android app:** Kotlin, Jetpack Compose (Material 3), Glance for the widget, WorkManager for the checks in the background, DataStore, OkHttp, kotlinx.serialization
- **Data:** YouTube Data API v3
- **Android versions:** from 8.0 (`minSdk 26`), built for Android 16 (`targetSdk 36`)
- **Web mockups:** TypeScript, React, TanStack Start and Router, Tailwind CSS, Vite, made in [Lovable](https://lovable.dev)
- **GitHub Actions:** tests, builds, security checks and releases

## Development

| Path | What is inside |
|---|---|
| [`android/`](android/README.md) | the app, with a description of the widget, the checks and the code |
| `src/` | interactive web mockups of the widget, with a sample number |
| `docs/screenshots/` | the pictures shown above, in English (`en`) and in Polish (`pl`) |
| [`CHANGELOG.md`](CHANGELOG.md) | changes in every version, in Polish and since 1.1.0 also in English; the app shows the same text before and after an update |

Tests of the app need neither a phone nor an API key, so they don't check the connection with YouTube:

```sh
cd android
./gradlew testDebugUnitTest
```

To release a version, raise `versionName` and `versionCode` in `android/app/build.gradle.kts`, describe the changes in `CHANGELOG.md`, merge, and run the **Release** workflow in GitHub Actions.

The mockups came first and the app was built from them. They need [Node.js](https://github.com/nvm-sh/nvm#installing-and-updating) and open at `http://localhost:8080`:

```sh
npm i
npm run dev
```

They can also be edited in [Lovable](https://lovable.dev/projects/afbbc883-77a4-478c-9bf3-69113ecde2fe). Changes made there are committed to this repository, and every push to `main` goes back to Lovable, so don't rewrite the history of that branch.

## Project status

Active. Known limitations:

- The app doesn't say when the channel ID or the key is wrong. The number simply doesn't change, and at the beginning that is the sample one.
- For channels with 1000 subscribers or more the number is rounded by YouTube.
- The mockups in `src/` show only a sample number and don't connect to YouTube.

## License

MIT, see [LICENSE](LICENSE).
