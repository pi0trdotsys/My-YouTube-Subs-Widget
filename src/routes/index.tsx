import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { PhoneMockup } from "@/components/youtube-widget/PhoneMockup";
import { WidgetCustomizer } from "@/components/youtube-widget/WidgetCustomizer";
import type { WidgetConfig } from "@/components/youtube-widget/types";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "YouTube Subscriber Widget — Makiety" },
      {
        name: "description",
        content:
          "Interaktywne makiety widgetu YouTube Subscribers na ekran główny Androida z opcjami customizacji.",
      },
      { property: "og:title", content: "YouTube Subscriber Widget — Makiety" },
      {
        property: "og:description",
        content:
          "Interaktywne makiety widgetu YouTube Subscribers na ekran główny Androida z opcjami customizacji.",
      },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: Index,
});

const DEFAULT_CONFIG: WidgetConfig = {
  count: 1_247_893,
  layout: "horizontal",
  showLabel: true,
  largeNumber: false,
  background: "solid",
  bgColor: "#FF0000",
  textColor: "#FFFFFF",
  accentColor: "#FFFFFF",
  usePreset: "youtube-red",
};

function Index() {
  const [config, setConfig] = useState<WidgetConfig>(DEFAULT_CONFIG);

  return (
    <main className="min-h-screen bg-background px-4 py-8">
      <div className="mx-auto max-w-md space-y-8">
        <div className="space-y-2 text-center">
          <h1 className="text-2xl font-bold tracking-tight text-foreground">
            YouTube Subscriber Widget
          </h1>
          <p className="text-sm text-muted-foreground">
            Makieta widgetu 2×1 na ekran główny Androida. Dostosuj kolory i układ.
          </p>
        </div>

        <PhoneMockup config={config} />

        <section className="rounded-2xl border bg-card p-5 shadow-sm">
          <h2 className="mb-4 text-lg font-semibold text-card-foreground">
            Customizacja
          </h2>
          <WidgetCustomizer config={config} onChange={setConfig} />
        </section>
      </div>
    </main>
  );
}
