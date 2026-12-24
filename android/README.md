# My YouTube Subs — natywna aplikacja Android (Kotlin)

Natywna implementacja makiet z `../src/components/youtube-widget` (TypeScript).
Widget ekranu głównego z licznikiem subskrybentów YouTube — **skalowalny do 2×1**
z zachowaniem najważniejszej informacji — oraz **powiadomienia o nowych subskrybentach**.

## Stos technologiczny

| Warstwa | Technologia |
|---|---|
| UI konfiguracji | Jetpack Compose + Material 3 |
| Widget ekranu głównego | Jetpack **Glance** (Compose dla widgetów) |
| Odpytywanie w tle | **WorkManager** (co ~15 min) |
| Powiadomienia | `NotificationCompat` + kanał „Nowi subskrybenci” |
| Trwałość ustawień | DataStore (Preferences) |
| Sieć / API | OkHttp + kotlinx.serialization, YouTube Data API v3 |

Minimalne SDK: **26** (Android 8.0). Kompilacja: `compileSdk 36`, AGP 8.13, Kotlin 2.1.20.

## Budowanie

```bash
cd android
./gradlew :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`. Wymaga zainstalowanego Android SDK
(ścieżka w `local.properties` → `sdk.dir`).

Testy synchronizacji (Robolectric, bez telefonu i bez klucza API):

```bash
./gradlew :app:testDebugUnitTest
```

## Widget 2×1 i skalowanie

- Zdefiniowany w `res/xml/subs_widget_info.xml`: `targetCellWidth=2`, `targetCellHeight=1`,
  `resizeMode="horizontal|vertical"`, minimalny rozmiar 110×40 dp.
- Renderowany przez `widget/SubsWidget.kt` w trybie `SizeMode.Exact` — dostosowuje się do
  dowolnego rozmiaru nadanego przez użytkownika.
- **Przy najmniejszym rozmiarze (≈2×1) automatycznie przechodzi w tryb kompaktowy**
  (logo YouTube + liczba subskrybentów), niezależnie od wybranego układu — zachowuje
  najważniejszą informację.
- Tło (jednolite / gradient / glass), kolory i układ odzwierciedlają makiety;
  tło rysowane jest jako bitmapa z zaokrąglonymi rogami (`widget/WidgetRendering.kt`),
  by rogi były ostre na każdej wersji Androida.

## Powiadomienia o nowych subskrybentach

`work/SubsSyncWorker.kt` cyklicznie pobiera `statistics.subscriberCount` z YouTube Data API v3,
porównuje z ostatnią znaną wartością i przy przyroście wyświetla powiadomienie
(`notify/Notifications.kt`) oraz odświeża widget. Zapisuje przy tym tylko licznik i nazwę kanału,
więc zmiany wprowadzone w aplikacji w trakcie pobierania zostają. Po zmianie kanału liczenie
zaczyna się od nowa: pierwszy pomiar nie daje powiadomienia.

Ważne ograniczenia platformy / API:
- **WorkManager wymusza minimalny odstęp 15 minut** dla pracy cyklicznej — powiadomienie
  pojawia się przy najbliższym odpytaniu, nie w tej samej sekundzie co subskrypcja.
- **YouTube API zaokrągla `subscriberCount`** dla większych kanałów (do 3 cyfr znaczących),
  więc precyzja „co do jednego subskrybenta” działa realnie tylko dla małych kanałów.
  Aplikacja powiadamia o wykrytym przyroście (np. „+1” lub „+N nowych subskrybentów”).

## Aktualizacje

Po otwarciu, najwyżej co 6 godzin, aplikacja czyta publiczną listę wydań tego repozytorium. Gdy jest nowsza wersja,
pokazuje wszystkie zmiany od zainstalowanej, pobiera APK, sprawdza rozmiar, SHA-256, pakiet, wersję i podpis, a potem
przekazuje go instalatorowi Androida (`update/`). Nie wysyła przy tym żadnych danych o kanale ani klucza API.

Opisy zmian pochodzą z [`CHANGELOG.md`](../CHANGELOG.md): przed wydaniem dopisz tam sekcję nowej wersji i podnieś
`versionName` oraz `versionCode` w `app/build.gradle.kts`.

## Konfiguracja danych kanału

W aplikacji (sekcja „Dane kanału”) podaj:
1. **ID kanału** — np. `UC_x5XG1OV2P6uZZ5FSM9Ttw` (widoczne w URL `youtube.com/channel/UC...`).
2. **Klucz API** — utwórz w [Google Cloud Console](https://console.cloud.google.com/):
   projekt → *APIs & Services* → włącz **YouTube Data API v3** → *Credentials* → *API key*.

Bez tych danych widget pokazuje przykładową liczbę z makiety; po zapisaniu aplikacja
od razu odpytuje API i włącza cykliczne odświeżanie.

## Struktura kodu

```
app/src/main/java/com/devqube/mysubs/
├─ MainActivity.kt            # host Compose, prośba o zgodę na powiadomienia
├─ data/
│  ├─ WidgetConfig.kt         # model + presety (odpowiednik types.ts / PRESETS)
│  ├─ ConfigRepository.kt     # DataStore
│  └─ YouTubeRepository.kt    # YouTube Data API v3
├─ ui/
│  ├─ MainScreen.kt, Customizer.kt, PhoneMockup.kt, WidgetPreview.kt, MainViewModel.kt
│  └─ theme/Theme.kt
├─ widget/
│  ├─ SubsWidget.kt           # widget Glance (adaptacja do 2×1)
│  ├─ SubsWidgetReceiver.kt
│  └─ WidgetRendering.kt      # formatowanie liczby + bitmapa tła
├─ work/
│  ├─ SubsSyncWorker.kt       # odpytywanie + wykrywanie przyrostu + powiadomienie
│  └─ WorkScheduler.kt
├─ notify/Notifications.kt
└─ update/                    # aktualizacje z wnętrza aplikacji (wydania na GitHubie)
```
