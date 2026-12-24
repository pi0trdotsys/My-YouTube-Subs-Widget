# My YouTube Subs: aplikacja na Androida

[🇬🇧 English](README.md) · 🇵🇱 Polski

W tym folderze jest aplikacja. Do czego służy, jak ją zainstalować, skąd wziąć ID kanału i klucz API i z czym się łączy, opisuje [główny README](../README.pl.md). Niżej jest to, jak działa w środku, i mapa kodu.

## Widget

- Opisuje go `res/xml/subs_widget_info.xml`: na początku 2×1 pola, rozciąganie w obu kierunkach, od 110×40 dp do 360×200 dp.
- Rysuje go `widget/SubsWidget.kt` przez Glance w trybie `SizeMode.Exact`, więc dopasowuje się do każdego rozmiaru, który mu nadasz.
- Gdy jest węższy niż 170 dp albo niższy niż 56 dp, sam przechodzi w układ kompaktowy: logo i liczba, bez względu na wybrany układ. Tak zwykle wygląda w 2×1.
- Kolory, układ i tło są takie jak w makietach. Tło jest rysowane jako bitmapa z zaokrąglonymi rogami (`widget/WidgetRendering.kt`), żeby rogi były ostre na każdej wersji Androida.
- „Glass” to półprzezroczysty kolor. Widget nie może rozmyć tapety pod sobą.
- Zapis liczb idzie za językiem aplikacji: 1 247 893 po polsku, 1,247,893 po angielsku. Dotknięcie widgetu otwiera aplikację.

## Sprawdzanie liczby subskrybentów

`work/SubsSyncWorker.kt` działa co około 15 minut, gdy telefon ma połączenie z internetem:

1. Czyta `statistics.subscriberCount` i nazwę kanału z YouTube Data API v3.
2. Zapisuje tylko te dwie rzeczy. Zmiany wprowadzone w aplikacji w trakcie pobierania zostają.
3. Jeśli liczba wzrosła od ostatniego odczytu, pokazuje powiadomienie (`notify/Notifications.kt`), o ile nie są wyłączone.
4. Odświeża widget.

Po zmianie kanału liczenie zaczyna się od nowa: pierwszy odczyt nie daje powiadomienia, a spóźniona odpowiedź o poprzednim kanale jest pomijana. Ograniczenia Androida i YouTube'a opisuje część [Jak to liczy](../README.pl.md#jak-to-liczy).

## Ustawienia

Wszystko jest na jednym ekranie: podgląd, przycisk dodający widget, `Customizacja` (wygląd: gotowe style w `Presety`, własny w `Custom`), `Dane kanału`, `Język` i `Aktualizacje`. Aplikacja trzyma ustawienia w DataStore. Dopóki nie wpiszesz ID kanału i klucza, widget pokazuje przykładową liczbę z makiet.

## Aktualizacje

Po otwarciu, najwyżej co 6 godzin, aplikacja czyta publiczną listę wydań tego repozytorium. Gdy jest nowsza wersja, pokazuje wszystkie zmiany od zainstalowanej, pobiera plik APK, sprawdza jego rozmiar, sumę SHA-256, pakiet, wersję i podpis i przekazuje go instalatorowi Androida (`update/`). Nie wysyła przy tym ID kanału ani klucza API.

Opisy zmian pochodzą z [`CHANGELOG.md`](../CHANGELOG.md), więc przed wydaniem dopisz tam sekcję nowej wersji i podnieś `versionName` oraz `versionCode` w `app/build.gradle.kts`.

## Budowanie i testy

Potrzebujesz JDK 17 i Android SDK (API 36). Ścieżkę do SDK wpisz w `local.properties` jako `sdk.dir`, chyba że Android Studio już to zrobiło.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Plik APK pojawia się w `app/build/outputs/apk/debug/app-debug.apk`. Testy używają Robolectric, więc nie potrzebują telefonu ani klucza API.

Kompilacja wydania jest podpisywana tylko wtedy, gdy jest tu plik `keystore.properties` z wierszami `storeFile`, `storePassword`, `keyAlias` i `keyPassword`. Git pomija ten plik i klucze.

## Kod

Wszystko jest w `app/src/main/java/com/devqube/mysubs/`.

| Plik lub folder | Co robi |
|---|---|
| `MainActivity.kt` | uruchamia ekran, prosi o zgodę na powiadomienia |
| `data/WidgetConfig.kt` | ustawienia i gotowe style, takie same jak w makietach (`types.ts`, `PRESETS`) |
| `MySubsApp.kt`, `data/AppLanguage.kt` | język aplikacji, widgetu i powiadomień; każdy tekst to para `tr("po polsku", "in English")` |
| `data/ConfigRepository.kt` | zapis ustawień i ostatniej liczby |
| `data/YouTubeRepository.kt` | zapytania do YouTube Data API v3 |
| `ui/` | ekran aplikacji, rysunek telefonu z podglądem i motyw |
| `widget/` | widget, jego tło i zapis liczb |
| `work/` | sprawdzanie w tle: `SubsSyncWorker.kt` wykonuje pracę, `WorkScheduler.kt` ją planuje |
| `notify/Notifications.kt` | powiadomienia, na kanale `Nowi subskrybenci` |
| `update/` | aktualizacje z wnętrza aplikacji |

Budowane przez Android Gradle Plugin 8.13 i Kotlin 2.1. Makiety, na których opiera się aplikacja, są w [`../src/components/youtube-widget`](../src/components/youtube-widget).
