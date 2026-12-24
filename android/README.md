# My YouTube Subs: the Android app

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

This folder contains the app. What it is for, how to install it, where to get the channel ID and the API key, and what the app connects to is described in the [main README](../README.md). Below is how the app works inside and a map of the code.

## Widget

- It is described in `res/xml/subs_widget_info.xml`: 2×1 cells at the start, stretching in both directions, from 110×40 dp to 360×200 dp.
- `widget/SubsWidget.kt` draws it with Glance in the `SizeMode.Exact` mode, so it adapts to any size you give it.
- Narrower than 170 dp or lower than 56 dp, the widget switches to the compact layout by itself: the logo and the number, whichever layout you chose. This is usually how it looks in 2×1.
- The colors, the layout and the background are the same as in the mockups. The background is drawn as a bitmap with rounded corners (`widget/WidgetRendering.kt`), so that the corners are sharp on every version of Android.
- "Glass" is a half-transparent color. A widget can't blur the wallpaper behind it.
- Numbers follow the language of the app: 1,247,893 in English, 1 247 893 in Polish. Tapping the widget opens the app.

## Checking the number of subscribers

`work/SubsSyncWorker.kt` runs about every 15 minutes, when the phone has an internet connection:

1. It reads `statistics.subscriberCount` and the name of the channel from the YouTube Data API v3.
2. It saves only these two things. Changes you make in the app while the number is being downloaded stay.
3. If the number has grown since the last reading, it shows a notification (`notify/Notifications.kt`), unless you turned them off.
4. It refreshes the widget.

After a change of channel the counting starts again: the first reading gives no notification, and a late answer about the previous channel is dropped. Limits of Android and YouTube are described in [How it counts](../README.md#how-it-counts).

## Settings

Everything is on one screen: a preview, a button that adds the widget, `Customize` (ready-made styles under `Presets`, your own under `Custom`), `Channel data`, `Language` and `Updates`. The app keeps the settings in DataStore. Until you enter a channel ID and a key, the widget shows the sample number from the mockups.

## Updates

After you open the app, at most every 6 hours, it reads the public list of releases of this repository. When there is a newer version, it shows all changes since the installed one, downloads the APK, checks its size, SHA-256, package, version and signature, and hands it to Android's installer (`update/`). It doesn't send the channel ID or the API key.

The descriptions come from [`CHANGELOG.md`](../CHANGELOG.md), so before a release add a section for the new version there and raise `versionName` and `versionCode` in `app/build.gradle.kts`.

## Build and tests

You need JDK 17 and the Android SDK (API 36). The path to the SDK goes to `local.properties` as `sdk.dir`, unless Android Studio has already written it there.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

The APK appears in `app/build/outputs/apk/debug/app-debug.apk`. The tests use Robolectric, so they need neither a phone nor an API key.

A release build is signed only if there is a `keystore.properties` file here with the lines `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. Git ignores this file and the keys.

## Code

Everything is in `app/src/main/java/com/devqube/mysubs/`.

| File or folder | What it does |
|---|---|
| `MainActivity.kt` | starts the screen, asks for permission to show notifications |
| `data/WidgetConfig.kt` | the settings and the ready-made styles, the same as in the mockups (`types.ts`, `PRESETS`) |
| `MySubsApp.kt`, `data/AppLanguage.kt` | the language of the app, the widget and the notifications; every text is a pair `tr("po polsku", "in English")` |
| `data/ConfigRepository.kt` | saving the settings and the last number |
| `data/YouTubeRepository.kt` | questions to the YouTube Data API v3 |
| `ui/` | the screen of the app, the phone drawing with the preview and the theme |
| `widget/` | the widget, its background and the way numbers are written |
| `work/` | checks in the background: `SubsSyncWorker.kt` does the work, `WorkScheduler.kt` plans it |
| `notify/Notifications.kt` | notifications, on the channel `New subscribers` |
| `update/` | updates from inside the app |

Built with Android Gradle Plugin 8.13 and Kotlin 2.1. The mockups that the app follows are in [`../src/components/youtube-widget`](../src/components/youtube-widget).
