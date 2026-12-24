import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { LanguageSwitch } from "@/components/LanguageSwitch";
import { PhoneMockup } from "@/components/youtube-widget/PhoneMockup";
import { WidgetCustomizer } from "@/components/youtube-widget/WidgetCustomizer";
import type { WidgetConfig } from "@/components/youtube-widget/types";
import { tr, useLanguage } from "@/lib/language";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: tr("siteTitle") },
      {
        name: "description",
        content: tr("siteDescription"),
      },
      { property: "og:title", content: tr("siteTitle") },
      {
        property: "og:description",
        content: tr("siteDescription"),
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
  const { tr } = useLanguage();
  const [config, setConfig] = useState<WidgetConfig>(DEFAULT_CONFIG);

  return (
    <main className="min-h-screen bg-background px-4 py-8">
      <div className="mx-auto max-w-md space-y-8">
        <div className="flex justify-center">
          <LanguageSwitch />
        </div>

        <div className="space-y-2 text-center">
          <h1 className="text-2xl font-bold tracking-tight text-foreground">
            YouTube Subscriber Widget
          </h1>
          <p className="text-sm text-muted-foreground">{tr("intro")}</p>
        </div>

        <PhoneMockup config={config} />

        <section className="rounded-2xl border bg-card p-5 shadow-sm">
          <h2 className="mb-4 text-lg font-semibold text-card-foreground">{tr("customize")}</h2>
          <WidgetCustomizer config={config} onChange={setConfig} />
        </section>
      </div>
    </main>
  );
}
