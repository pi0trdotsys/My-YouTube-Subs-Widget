import type { Language } from "@/lib/i18n";
import { useLanguage } from "@/lib/language";
import { cn } from "@/lib/utils";
import type { WidgetConfig } from "./types";

interface YouTubeSubscriberWidgetProps {
  config: WidgetConfig;
  className?: string;
}

function formatCount(count: number, language: Language): string {
  return count.toLocaleString(language === "pl" ? "pl-PL" : "en-US");
}

function YouTubeLogo({ color }: { color: string }) {
  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className="shrink-0"
      style={{ color }}
    >
      <path
        d="M23.498 6.186a3.016 3.016 0 0 0-2.122-2.136C19.505 3.545 12 3.545 12 3.545s-7.505 0-9.377.505A3.017 3.017 0 0 0 .502 6.186C0 8.07 0 12 0 12s0 3.93.502 5.814a3.016 3.016 0 0 0 2.122 2.136c1.871.505 9.376.505 9.376.505s7.505 0 9.377-.505a3.015 3.015 0 0 0 2.122-2.136C24 15.93 24 12 24 12s0-3.93-.502-5.814zM9.545 15.568V8.432L15.818 12l-6.273 3.568z"
        fill="currentColor"
      />
    </svg>
  );
}

export function YouTubeSubscriberWidget({ config, className }: YouTubeSubscriberWidgetProps) {
  const { language, tr } = useLanguage();
  const { count, layout, showLabel, largeNumber, background, bgColor, textColor, accentColor } =
    config;

  const backgroundStyle =
    background === "gradient"
      ? { background: `linear-gradient(135deg, ${bgColor}, ${adjustColor(bgColor, -20)})` }
      : background === "glass"
        ? { backgroundColor: `${bgColor}80` }
        : { backgroundColor: bgColor };

  return (
    <div
      className={cn(
        "relative flex aspect-[2/1] w-full items-center overflow-hidden rounded-3xl border transition-all",
        background === "glass" && "backdrop-blur-xl",
        className,
      )}
      style={{
        ...backgroundStyle,
        color: textColor,
        borderColor: background === "glass" ? `${textColor}20` : "transparent",
        boxShadow:
          background === "glass"
            ? "0 8px 32px rgba(0, 0, 0, 0.12)"
            : "0 10px 40px -12px rgba(0, 0, 0, 0.2)",
      }}
    >
      {layout === "horizontal" && (
        <div className="flex w-full items-center gap-4 px-6 py-4">
          <div className={cn("shrink-0", largeNumber ? "h-14 w-14" : "h-11 w-11")}>
            <YouTubeLogo color={accentColor} />
          </div>
          <div className="flex min-w-0 flex-col">
            <span
              className={cn(
                "font-bold leading-none tracking-tight",
                largeNumber ? "text-4xl" : "text-3xl",
              )}
            >
              {formatCount(count, language)}
            </span>
            {showLabel && (
              <span className="mt-1 text-sm font-medium opacity-80">
                {tr("subscribers", count)}
              </span>
            )}
          </div>
        </div>
      )}

      {layout === "vertical" && (
        <div className="flex w-full flex-col items-center justify-center gap-2 px-4 py-4 text-center">
          <div className={cn("shrink-0", largeNumber ? "h-12 w-12" : "h-9 w-9")}>
            <YouTubeLogo color={accentColor} />
          </div>
          <span
            className={cn(
              "font-bold leading-none tracking-tight",
              largeNumber ? "text-4xl" : "text-3xl",
            )}
          >
            {formatCount(count, language)}
          </span>
          {showLabel && (
            <span className="text-xs font-medium opacity-80">{tr("subscribers", count)}</span>
          )}
        </div>
      )}

      {layout === "compact" && (
        <div className="flex w-full items-center justify-center gap-3 px-6 py-4">
          <div className={cn("shrink-0", largeNumber ? "h-9 w-9" : "h-7 w-7")}>
            <YouTubeLogo color={accentColor} />
          </div>
          <span
            className={cn(
              "font-bold leading-none tracking-tight",
              largeNumber ? "text-3xl" : "text-2xl",
            )}
          >
            {formatCount(count, language)}
          </span>
        </div>
      )}
    </div>
  );
}

function adjustColor(hex: string, amount: number): string {
  const clean = hex.replace("#", "");
  const r = Math.max(0, Math.min(255, parseInt(clean.slice(0, 2), 16) + amount));
  const g = Math.max(0, Math.min(255, parseInt(clean.slice(2, 4), 16) + amount));
  const b = Math.max(0, Math.min(255, parseInt(clean.slice(4, 6), 16) + amount));
  return `#${[r, g, b].map((c) => c.toString(16).padStart(2, "0")).join("")}`;
}
