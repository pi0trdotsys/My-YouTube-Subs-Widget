# My YouTube Subs Widget

**2×1 widget with YouTube subscriber count and new-sub notifications · Widżet 2×1 z liczbą subskrybentów YouTube i powiadomieniami o nowych**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![License](https://img.shields.io/github/license/pi0trdotsys/My-YouTube-Subs-Widget)](LICENSE) [![CI](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml)

Widget mierzący liczbę subskrypcji na YouTube - prosty, z możliwością customizacji i skalowania do **2×1**, wraz z **powiadomieniami o każdym nowym subskrybencie**.

Repozytorium zawiera dwie części:

- **Makiety (TypeScript / React)** - interaktywne makiety widgetu w [`src/`](src/), zbudowane w [Lovable](https://lovable.dev).
- **Natywna aplikacja Android (Kotlin)** - pełna implementacja w [`android/`](android/): widget ekranu głównego (Jetpack Glance) skalowalny do 2×1 z zachowaniem najważniejszych informacji oraz powiadomienia o nowych subskrybentach (WorkManager + YouTube Data API v3). Szczegóły w [`android/README.md`](android/README.md).

## Podgląd

<p align="center">
  <img src="docs/home-screen.svg" alt="Widget 2×1 na ekranie głównym Androida" width="300">
</p>

Widget skaluje się do rozmiaru **2×1**, zachowując najważniejszą informację - logo i liczbę subskrybentów:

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

## Funkcje

- Widget ekranu głównego z liczbą subskrybentów YouTube, skalowalny do 2×1.
- Customizacja: układy poziomy/pionowy oraz tła jednolite, gradient lub glass.
- Powiadomienie o każdym nowym subskrybencie.
- Odpytywanie w tle co ~15 min.
- Aktualizacje z wnętrza aplikacji na Androida, zawsze z pełną listą zmian, także z pominiętych wersji.

## Stos technologiczny

| Warstwa | Technologia |
|---|---|
| UI konfiguracji | Jetpack Compose + Material 3 |
| Widget ekranu głównego (2×1) | Jetpack **Glance** |
| Odpytywanie w tle | **WorkManager** (co ~15 min) |
| Powiadomienia | `NotificationCompat` |
| Sieć / dane | OkHttp + kotlinx.serialization, YouTube Data API v3 |
| Makiety | React, TanStack Start / Router, Tailwind CSS, TypeScript, Vite |

## Uruchomienie

Natywna aplikacja Android:

```sh
cd android
./gradlew :app:assembleDebug
```

Gotowy plik APK jest w [Releases](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest).

Makiety (projekt Lovable) - potrzebne są Node.js i npm ([instalacja przez nvm](https://github.com/nvm-sh/nvm#installing-and-updating)):

```sh
git clone https://github.com/pi0trdotsys/My-YouTube-Subs-Widget.git
cd My-YouTube-Subs-Widget
npm i
npm run dev
```

## Status projektu

Aktywny

## Licencja

MIT - zob. [LICENSE](LICENSE)

---

## Build with Lovable

Projekt zbudowano w [Lovable](https://lovable.dev). Możesz go dalej rozwijać w [edytorze Lovable](https://lovable.dev/projects/afbbc883-77a4-478c-9bf3-69113ecde2fe).

- **Szybciej**: opisz, co chcesz zbudować, a Lovable zajmie się kodem.
- **Synchronizacja**: każda zmiana w Lovable trafia prosto do tego repozytorium.
- **Pełna własność**: kod należy do Ciebie. Wypchnij zmiany na `main` w GitHubie, a zsynchronizują się z Lovable.
