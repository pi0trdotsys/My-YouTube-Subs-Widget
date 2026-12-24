# My YouTube Subs Widget

**2×1 widget with YouTube subscriber count and new-sub notifications · Widżet 2×1 z liczbą subskrybentów YouTube i powiadomieniami o nowych**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![License](https://img.shields.io/github/license/pi0trdotsys/My-YouTube-Subs-Widget)](LICENSE) [![CI](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml)

A widget that tracks your YouTube subscriber count - simple, customisable and scalable down to **2×1**, with **a notification for every new subscriber**.

The repository has two parts:

- **Mockups (TypeScript / React)** - interactive widget mockups in [`src/`](src/), built in [Lovable](https://lovable.dev).
- **Native Android app (Kotlin)** - a full implementation in [`android/`](android/): a home-screen widget (Jetpack Glance) scalable to 2×1 while keeping the most important information, and new-subscriber notifications (WorkManager + YouTube Data API v3). Details in [`android/README.md`](android/README.md).

## Screenshots

<p align="center">
  <img src="docs/home-screen.svg" alt="2×1 widget on the Android home screen" width="300">
</p>

The widget scales down to **2×1**, keeping the most important information - the logo and the subscriber count:

<p align="center">
  <img src="docs/widget-scaling.svg" alt="Widget scaling to 2×1" width="620">
</p>

Ready-made presets (horizontal/vertical layouts; solid, gradient or glass backgrounds):

<p align="center">
  <img src="docs/widget-presets.svg" alt="Widget presets" width="620">
</p>

A notification for every new subscriber:

<p align="center">
  <img src="docs/notification.svg" alt="New subscriber notification" width="560">
</p>

## Features

- Home-screen widget with the YouTube subscriber count, scalable to 2×1.
- Customisation: horizontal/vertical layouts and solid, gradient or glass backgrounds.
- A notification for every new subscriber.
- Background polling about every 15 minutes.
- Updates from inside the Android app, always with the full list of changes, including those of skipped versions.

## Tech stack

| Layer | Technology |
|---|---|
| Configuration UI | Jetpack Compose + Material 3 |
| Home-screen widget (2×1) | Jetpack **Glance** |
| Background polling | **WorkManager** (about every 15 min) |
| Notifications | `NotificationCompat` |
| Network / data | OkHttp + kotlinx.serialization, YouTube Data API v3 |
| Mockups | React, TanStack Start / Router, Tailwind CSS, TypeScript, Vite |

## Getting started

Native Android app:

```sh
cd android
./gradlew :app:assembleDebug
```

A prebuilt APK is available from [Releases](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest).

Mockups (Lovable project) - you need Node.js and npm ([install with nvm](https://github.com/nvm-sh/nvm#installing-and-updating)):

```sh
git clone https://github.com/pi0trdotsys/My-YouTube-Subs-Widget.git
cd My-YouTube-Subs-Widget
npm i
npm run dev
```

## Project status

Active

## License

MIT - see [LICENSE](LICENSE)

---

## Build with Lovable

This project was built with [Lovable](https://lovable.dev). Continue developing it in the [Lovable editor](https://lovable.dev/projects/afbbc883-77a4-478c-9bf3-69113ecde2fe).

- **Ship faster**: describe what you want to build and Lovable handles the code.
- **Stay in sync**: every change made in Lovable is committed straight to this repository.
- **Full ownership**: this code is yours. Push to `main` on GitHub and your changes sync back into Lovable, ready for your next prompt.
