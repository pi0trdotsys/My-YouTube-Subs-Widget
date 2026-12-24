/**
 * All texts of the mockups in Polish and English.
 * Names of the styles (YouTube Red, Dark Mode) stay the same in both.
 */

export const LANGUAGES = ["pl", "en"] as const;
export type Language = (typeof LANGUAGES)[number];

/** A text, or its forms for different numbers. `{n}` stands for the number. */
export type Text = string | ({ other: string } & Partial<Record<Intl.LDMLPluralRule, string>>);

const en = {
  // Page
  siteTitle: "YouTube Subscriber Widget — Mockups",
  siteDescription:
    "Interactive mockups of a YouTube subscriber widget for the Android home screen, with options to customize it.",
  intro: "A mockup of a 2×1 widget for the Android home screen. Pick the colors and the layout.",
  customize: "Customize",
  language: "Language",
  languageAuto: "System default",

  // Widget
  subscribers: { one: "subscriber", other: "subscribers" },

  // Customizer
  presets: "Presets",
  custom: "Custom",
  layout: "Layout",
  layoutHorizontal: "Horizontal",
  layoutVertical: "Vertical",
  layoutCompact: "Compact",
  background: "Background",
  backgroundSolid: "Solid",
  backgroundGradient: "Gradient",
  backgroundGlass: "Glass",
  colors: "Colors",
  colorText: "Text",
  colorAccent: "Accent",
  options: "Options",
  showLabel: "Show the “subscribers” label",
  largeNumber: "Larger number",

  // Error pages
  notFound: "Page not found",
  notFoundDetails: "The page you're looking for doesn't exist or has been moved.",
  loadFailed: "This page didn't load",
  loadFailedDetails: "Something went wrong on our end. You can try refreshing or head back home.",
  tryAgain: "Try again",
  goHome: "Go home",
} satisfies Record<string, Text>;

export type TextKey = keyof typeof en;

const pl: Record<TextKey, Text> = {
  // Page
  siteTitle: "YouTube Subscriber Widget — Makiety",
  siteDescription:
    "Interaktywne makiety widgetu YouTube Subscribers na ekran główny Androida z opcjami customizacji.",
  intro: "Makieta widgetu 2×1 na ekran główny Androida. Dostosuj kolory i układ.",
  customize: "Customizacja",
  language: "Język",
  languageAuto: "Jak w systemie",

  // Widget
  subscribers: {
    one: "subskrybent",
    few: "subskrybentów",
    many: "subskrybentów",
    other: "subskrybentów",
  },

  // Customizer
  presets: "Presety",
  custom: "Custom",
  layout: "Układ",
  layoutHorizontal: "Poziomy",
  layoutVertical: "Pionowy",
  layoutCompact: "Kompakt",
  background: "Tło",
  backgroundSolid: "Jednolite",
  backgroundGradient: "Gradient",
  backgroundGlass: "Glass",
  colors: "Kolory",
  colorText: "Tekst",
  colorAccent: "Akcent",
  options: "Opcje",
  showLabel: "Pokaż etykietę „subskrybentów”",
  largeNumber: "Większa liczba",

  // Error pages
  notFound: "Nie ma takiej strony",
  notFoundDetails: "Strona, której szukasz, nie istnieje albo została przeniesiona.",
  loadFailed: "Strona się nie wczytała",
  loadFailedDetails: "Coś poszło nie tak po naszej stronie. Odśwież stronę albo wróć na początek.",
  tryAgain: "Spróbuj ponownie",
  goHome: "Strona główna",
};

export const TEXTS: Record<Language, Record<TextKey, Text>> = { pl, en };

export function translate(language: Language, key: TextKey, n?: number): string {
  const text = TEXTS[language][key];
  const form =
    typeof text === "string"
      ? text
      : (text[new Intl.PluralRules(language).select(n ?? 0)] ?? text.other);
  return n === undefined ? form : form.replace("{n}", String(n));
}

export const LANGUAGE_COOKIE = "youtube-subs-lang";

/** The language picked by the visitor, or null when the page should follow the system. */
export function chosenLanguage(cookies: string | null | undefined): Language | null {
  const value = new RegExp(`(?:^|;\\s*)${LANGUAGE_COOKIE}=(\\w+)`).exec(cookies ?? "")?.[1];
  return LANGUAGES.find((language) => language === value) ?? null;
}

/** Polish for Polish, English for any other language. Takes `Accept-Language` or a single tag. */
export function systemLanguage(preferred: string | null | undefined): Language {
  return /^\s*pl\b/i.test(preferred ?? "") ? "pl" : "en";
}

export function requestLanguage(request: Request): Language {
  return (
    chosenLanguage(request.headers.get("cookie")) ??
    systemLanguage(request.headers.get("accept-language"))
  );
}
