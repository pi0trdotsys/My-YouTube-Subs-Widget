<div align="center">

# My YouTube Subs Widget

**Widget na ekran główny Androida z liczbą subskrybentów YouTube i powiadomieniem, gdy ktoś nowy zasubskrybuje.**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/actions/workflows/ci.yml)
[![Wydanie](https://img.shields.io/github/v/release/pi0trdotsys/My-YouTube-Subs-Widget)](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![Licencja](https://img.shields.io/github/license/pi0trdotsys/My-YouTube-Subs-Widget)](LICENSE)

[**Pobierz**](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest) · [Lista zmian](CHANGELOG.md) · [Budowa aplikacji](android/README.pl.md) · [Zgłoś problem](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/issues)

</div>

Widget pokazuje liczbę subskrybentów bez otwierania YouTube'a. Aplikacja pyta o nią YouTube co około 15 minut i daje znać, gdy wzrośnie. Potrzebujesz ID kanału i własnego klucza do API YouTube'a; [tutaj jest opis, skąd je wziąć](#id-kanału-i-klucz-api).

W telefonie aplikacja nazywa się **My YouTube Subs** i jest po polsku i po angielsku.

## Zrzuty ekranu

| Podgląd w aplikacji | W ciemnym motywie |
|---|---|
| <img src="docs/screenshots/pl/app.png" width="270" alt="Aplikacja: rysunek telefonu z czerwonym widgetem, logo YouTube, liczba 1 247 893 i słowo subskrybentów"> | <img src="docs/screenshots/pl/app-dark.png" width="270" alt="Ten sam ekran w ciemnym motywie"> |

Cztery gotowe style widgetu na ekranie głównym, tutaj w rozmiarze 4×2:

| YouTube Red | Dark Mode |
|---|---|
| <img src="docs/screenshots/pl/widget-red.png" width="380" alt="Czerwony widget z logo YouTube, liczbą 1 247 893 i słowem subskrybentów"> | <img src="docs/screenshots/pl/widget-dark.png" width="380" alt="Czarny widget z czerwonym logo"> |
| **Minimal White** | **Glass** |
| <img src="docs/screenshots/pl/widget-white.png" width="380" alt="Biały widget z czerwonym logo i ciemnym tekstem"> | <img src="docs/screenshots/pl/widget-glass.png" width="380" alt="Półprzezroczysty widget z logo nad liczbą"> |

Powiadomienie o nowym subskrybencie:

<img src="docs/screenshots/pl/notification.png" width="480" alt="Powiadomienie: Nowy subskrybent! Pixel Kitchen ma teraz 84 214 subskrybentów">

Kanał i liczby są zmyślone.

## Funkcje

- **Liczba subskrybentów na ekranie głównym:** widget zaczyna od rozmiaru 2×1 i można go rozciągać w obu kierunkach. Nawet najmniejszy pokazuje logo i liczbę.
- **Powiadomienia o nowych subskrybentach:** każde mówi, ile osób przybyło i ile jest ich teraz razem. Można je wyłączyć.
- **Sprawdzanie w tle:** co około 15 minut, także po ponownym uruchomieniu telefonu, a po dotknięciu **Odśwież teraz** od razu.
- **Cztery gotowe style:** YouTube Red, Dark Mode, Minimal White i Glass.
- **Własny wygląd:** układ poziomy, pionowy lub kompaktowy, tło jednolite, gradient lub półprzezroczyste, trzy kolory, większa liczba oraz słowo „subskrybentów” widoczne albo ukryte.
- **Podgląd w aplikacji:** każdą zmianę od razu widać na rysunku telefonu.
- **Po polsku i po angielsku:** aplikacja, widget i powiadomienia mówią językiem telefonu albo tym, który wybierzesz w części **Język**.
- **Aktualizacje z wnętrza aplikacji:** najpierw widzisz wszystkie zmiany, potem aplikacja pobiera, sprawdza i instaluje nową wersję.

## Jak zacząć

### Instalacja

1. Na telefonie z Androidem 8 lub nowszym pobierz plik APK z [najnowszego wydania](https://github.com/pi0trdotsys/My-YouTube-Subs-Widget/releases/latest).
2. Otwórz plik. Android zapyta, czy przeglądarka może instalować aplikacje; zezwól i potwierdź.
3. Otwórz aplikację i zezwól na powiadomienia, jeśli Android o nie zapyta.
4. W części **Dane kanału** wpisz [ID kanału i klucz API](#id-kanału-i-klucz-api), potem dotknij **Zapisz i odśwież**. Dopóki YouTube nie poda liczby, widget pokazuje „—”. Jeśli liczba się nie pojawi, powód jest w tym samym miejscu w aplikacji.
5. Dotknij **Dodaj widget do ekranu głównego**. Jeśli nie ma takiego przycisku, przytrzymaj puste miejsce na ekranie głównym, otwórz listę widgetów i znajdź na niej aplikację.

### Aktualizacja

Aplikacja szuka nowej wersji po otwarciu, najwyżej co 6 godzin. Raz na dobę sprawdza też w tle, także gdy nikt jej nie otwiera, i wysyła jedno powiadomienie na wersję: z listą zmian i przyciskiem **Zaktualizuj**. Powiadomienia wyłączysz przełącznikiem w sekcji **Aktualizacje**. Przed aktualizacją wypisuje wszystkie zmiany od Twojej wersji, także z pominiętych wydań. Potem pobiera plik APK, sprawdza jego sumę SHA-256, nazwę pakietu, wersję i podpis i oddaje go Androidowi. Za pierwszym razem Android zapyta, czy My YouTube Subs może instalować aplikacje. Ustawienia i widget zostają, a po aktualizacji aplikacja raz pokazuje, co nowego.

Możesz też sprawdzić to samodzielnie w części **Aktualizacje** na dole ekranu, gdzie zostaje historia zmian.

Wersja 1.0.0 nie umie się aktualizować. Zainstaluj raz nowy plik APK na starą aplikację.

### Budowanie ze źródeł

Potrzebujesz JDK 17 i Android SDK (API 36).

```sh
git clone https://github.com/pi0trdotsys/My-YouTube-Subs-Widget.git
cd My-YouTube-Subs-Widget/android
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Jeśli Gradle nie znajduje SDK, utwórz plik `android/local.properties` z wierszem `sdk.dir=...`; Git go pomija. Własna kompilacja ma inny podpis niż wydana, więc najpierw odinstaluj wydaną aplikację. To usuwa jej ustawienia.

## ID kanału i klucz API

- **ID kanału** zaczyna się od `UC`, na przykład `UC_x5XG1OV2P6uZZ5FSM9Ttw`. Jest częścią adresów takich jak `youtube.com/channel/UC...`. ID własnego kanału znajdziesz też w [ustawieniach zaawansowanych](https://support.google.com/youtube/answer/3250431?hl=pl) YouTube'a.
- **Klucz API** pochodzi z [Google Cloud Console](https://console.cloud.google.com/). Utwórz projekt, otwórz **APIs & Services**, włącz **YouTube Data API v3**, a potem w **Credentials** utwórz **API key**. Ogranicz go tam do tego jednego API, żeby nie nadawał się do niczego innego.

## Jak to liczy

- Aplikacja porównuje liczbę z YouTube'a z ostatnią zapisaną. Powiadomienie pojawia się tylko wtedy, gdy liczba wzrosła. Pierwszy odczyt i zmiana kanału go nie dają.
- Android pozwala na taką pracę w tle najwyżej co 15 minut i może ją opóźnić, żeby oszczędzać baterię. Powiadomienie przychodzi przy następnym sprawdzeniu, a nie w chwili, gdy ktoś zasubskrybuje.
- YouTube zaokrągla liczbę w dół do trzech cyfr i zer, więc 12 345 subskrybentów widać jako 12 300. Dokładną liczbę i powiadomienie o każdej osobie mają tylko kanały, które nie doszły do 1000 subskrybentów.
- Bez internetu zostaje ostatnia liczba, a aplikacja próbuje ponownie później.

## Prywatność

- Aplikacja łączy się z dwoma miejscami. API YouTube'a, które należy do Google, dostaje ID kanału i Twój klucz. GitHub dostaje pytanie o listę wydań tego projektu, a aktualizację aplikacja pobiera z niego, gdy dotkniesz przycisku; nie wysyła tam ani ID kanału, ani klucza. Oba widzą adres IP, jak każda strona.
- ID kanału, klucz i wygląd widgetu są zapisane w telefonie, bez szyfrowania. Jeśli w telefonie włączona jest kopia zapasowa Androida, może je objąć.
- Nie ma konta ani analityki.

## Technologie

- **Aplikacja na Androida:** Kotlin, Jetpack Compose (Material 3), Glance do widgetu, WorkManager do sprawdzania w tle, DataStore, OkHttp, kotlinx.serialization
- **Dane:** YouTube Data API v3
- **Wersje Androida:** od 8.0 (`minSdk 26`), budowana dla Androida 16 (`targetSdk 36`)
- **Makiety webowe:** TypeScript, React, TanStack Start i Router, Tailwind CSS, Vite, zrobione w [Lovable](https://lovable.dev)
- **GitHub Actions:** testy, budowanie, kontrole bezpieczeństwa i wydania

## Dla deweloperów

| Ścieżka | Co jest w środku |
|---|---|
| [`android/`](android/README.pl.md) | aplikacja, z opisem widgetu, sprawdzania i kodu |
| `src/` | interaktywne makiety webowe widgetu, z przykładową liczbą |
| `docs/screenshots/` | obrazy pokazane wyżej, po angielsku (`en`) i po polsku (`pl`) |
| [`CHANGELOG.md`](CHANGELOG.md) | zmiany w każdej wersji; ten sam tekst aplikacja pokazuje przed aktualizacją i po niej |

Testy aplikacji nie potrzebują telefonu ani klucza API, więc nie sprawdzają połączenia z YouTube'em:

```sh
cd android
./gradlew testDebugUnitTest
```

Żeby wydać wersję, podnieś `versionName` i `versionCode` w `android/app/build.gradle.kts`, opisz zmiany w `CHANGELOG.md`, scal i uruchom workflow **Release** w GitHub Actions.

Makiety powstały pierwsze i na ich podstawie zbudowano aplikację. Potrzebują [Node.js](https://github.com/nvm-sh/nvm#installing-and-updating) i otwierają się pod adresem `http://localhost:8080`:

```sh
npm i
npm run dev
```

Można je też edytować w [Lovable](https://lovable.dev/projects/afbbc883-77a4-478c-9bf3-69113ecde2fe). Zmiany zrobione tam trafiają do tego repozytorium, a każdy push na `main` wraca do Lovable, więc nie przepisuj historii tej gałęzi.

## Status projektu

Aktywny. Znane ograniczenia:

- Aplikacja nie mówi, że ID kanału albo klucz jest błędny. Liczba po prostu się nie zmienia, a na początku jest to liczba przykładowa.
- Kanałom od 1000 subskrybentów YouTube zaokrągla liczbę.
- Makiety w `src/` pokazują tylko przykładową liczbę i nie łączą się z YouTube'em.

## Licencja

MIT, zobacz [LICENSE](LICENSE).
