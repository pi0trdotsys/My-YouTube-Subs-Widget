## Cel

Przygotować zestaw makiet (interaktywny prototyp) widgetu "YouTube Subscribers" przeznaczonego na ekran główny smartfona z Androidem. Widget ma proporcję 2:1, pokazuje mockowaną liczbę subskrypcji i pozwala dostosować kolory/tło oraz układ elementów.

## Założenia

- Widget jest wizualnym prototypem osadzonym w istniejącej aplikacji webowej (nie natywnym widgetem Androida).
- Dane są mockowane (przykładowa liczba subskrypcji, np. 1 247 893).
- Główny podgląd renderuje widget w skali 1:1 na tle symulowanego ekranu głównego Androida.
- Customizacja dotyczy dwóch obszarów: kolory/tło oraz układ elementów.

## Struktura makiet

### 1. Ekran startowy / podgląd ekranu głównego

```text
+--------------------------------+
|  12:34  [symulacja status bar] |
+--------------------------------+
|  [ikona]  [ikona]  [ikona]     |
|                                |
|  +----------------------+      |
|  |  [logo]  1 247 893   |      |  <-- widget 2x1
|  |         subscribers  |      |
|  +----------------------+      |
|                                |
|  [ikona]  [ikona]  [ikona]     |
+--------------------------------+
|  [Przejdź do customizacji]     |
+--------------------------------+
```

### 2. Panel customizacji

Dwa zagnieżdżone ekrany dostępne z ekranu podglądu:

**A. Kolory i tło**

- Predefiniowane palety: YouTube Red, Dark, Minimal White, Pastel, Glassmorphism.
- Przełącznik tła: jednolite / gradient / przezroczyste (glass).
- Picker koloru tekstu głównego i koloru akcentu (logo YouTube).

**B. Układ elementów**

- Warianty rozmieszczenia:
  - Horizontal: logo z lewej, liczba + etykieta z prawej.
  - Vertical: logo na górze, liczba poniżej, etykieta na dole.
  - Compact: logo + liczba w jednej linii, etykieta ukryta.
- Przełącznik widoczności: pokaż/ukryj etykietę "subscribers".
- Wybór wielkości liczby: domyślna / większa.

### 3. Warianty widgetu 2:1 do zaprezentowania

- **YouTube Red**: czerwone tło, biała liczba, czerwone logo, etykieta "subscribers".
- **Dark Mode**: ciemne tło, biała liczba, czerwone logo.
- **Minimal White**: białe tło, czarna liczba, czerwone logo, subtelna ramka.
- **Glass**: półprzezroczyste tło z rozmyciem, biała liczba, czerwone logo.

## Techniczny zakres implementacji

- Nowa strona pod ścieżką `/youtube-widget` (zamienia placeholder na `/` lub działa jako osobna strona, do ustalenia).
- Komponent `YouTubeSubscriberWidget` przyjmujący propsy: `variant`, `layout`, `count`, `showLabel`, `background`, `textColor`, `accentColor`.
- Komponent `PhoneMockup` renderujący ramkę smartfona, tapetę ekranu głównego i siatkę ikon aplikacji.
- Komponent `WidgetCustomizer` z formularzem zmiany wariantów i podglądem na żywo.
- Mockowe dane: stała liczba subskrypcji z formatowaniem (spacje jako separator tysięcy).
- Brak integracji z YouTube Data API — dane są statyczne.

## Kryteria ukończenia

- Podgląd na urządzeniu mobilnym pokazuje widget w skali 1:1 na tle ekranu głównego.
- Panel customizacji pozwala przełączać kolory/tło i układ elementów z natychmiastowym podglądem.
- Widget zachowuje proporcje 2:1 przy różnych szerokościach ekranu.
- Makiet jest 3–4 warianty wizualne zaprezentowane jako gotowe presety.

## Co NIE wchodzi w zakres

- Natywny widget Androida (APK / Jetpack Glance).
- Prawdziwa integracja z YouTube Data API.
- Persistencja ustawień customizacji (localStorage można dodać opcjonalnie, ale nie jest wymagany dla makiet).
