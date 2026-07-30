# My YouTube Subs

Widget mierzący liczbę subskrypcji na YouTube — prosty, z możliwością customizacji i skalowania do **2×1**, wraz z **powiadomieniami o każdym nowym subskrybencie**.

Repozytorium zawiera dwie części:

- **Makiety (TypeScript / React)** — interaktywne makiety widgetu w [`src/`](src/), zbudowane w [Lovable](https://lovable.dev).
- **Natywna aplikacja Android (Kotlin)** — pełna implementacja w [`android/`](android/): widget ekranu głównego (Jetpack Glance) skalowalny do 2×1 z zachowaniem najważniejszych informacji oraz powiadomienia o nowych subskrybentach (WorkManager + YouTube Data API v3). Szczegóły w [`android/README.md`](android/README.md).

## Podgląd

<p align="center">
  <img src="docs/home-screen.svg" alt="Widget 2×1 na ekranie głównym Androida" width="300">
</p>

Widget skaluje się do rozmiaru **2×1**, zachowując najważniejszą informację — logo i liczbę subskrybentów:

<p align="center">
  <img src="docs/widget-scaling.svg" alt="Skalowanie widgetu do 2×1" width="620">
</p>

Gotowe presety (układy poziomy/pionowy, tła jednolite / gradient / glass):

<p align="center">
  <img src="docs/widget-presets.svg" alt="Presety widgetu" width="620">
</p>

Powiadomienie o każdym nowym subskrybencie:

<p align="center">
  <img src="docs/notification.svg" alt="Powiadomienie o nowym subskrybencie" width="560">
</p>

## Natywna aplikacja Android

```sh
cd android
./gradlew :app:assembleDebug
```

| Warstwa | Technologia |
|---|---|
| UI konfiguracji | Jetpack Compose + Material 3 |
| Widget ekranu głównego (2×1) | Jetpack **Glance** |
| Odpytywanie w tle | **WorkManager** (co ~15 min) |
| Powiadomienia | `NotificationCompat` |
| Sieć / dane | OkHttp + kotlinx.serialization, YouTube Data API v3 |

## Makiety (Lovable)

This project was built with [Lovable](https://lovable.dev).

## Build with Lovable

Continue developing this project in the [Lovable editor](https://lovable.dev/projects/afbbc883-77a4-478c-9bf3-69113ecde2fe).

- **Ship faster**: describe what you want to build and Lovable handles the code.
- **Stay in sync**: every change made in Lovable is committed straight to this repository.
- **Full ownership**: this code is yours. Push to `main` on GitHub and your changes sync back into Lovable, ready for your next prompt.

## Development

Prefer working locally? You need Node.js and npm — [install with nvm](https://github.com/nvm-sh/nvm#installing-and-updating).

```sh
git clone <this-repository-url>
cd <repository-name>
npm i
npm run dev
```
