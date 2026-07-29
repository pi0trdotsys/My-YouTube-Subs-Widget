import { cn } from "@/lib/utils";
import { YouTubeSubscriberWidget } from "./YouTubeSubscriberWidget";
import type { WidgetConfig } from "./types";

interface PhoneMockupProps {
  config: WidgetConfig;
  className?: string;
}

function AppIcon({ color, letter }: { color: string; letter: string }) {
  return (
    <div
      className="grid h-12 w-12 place-items-center rounded-2xl text-sm font-bold text-white shadow-sm"
      style={{ backgroundColor: color }}
    >
      {letter}
    </div>
  );
}

export function PhoneMockup({ config, className }: PhoneMockupProps) {
  return (
    <div
      className={cn(
        "relative mx-auto w-full max-w-[360px] overflow-hidden rounded-[3rem] border-8 border-foreground/10 bg-background shadow-2xl",
        className
      )}
      style={{ aspectRatio: "9/19" }}
    >
      {/* Wallpaper */}
      <div
        className="absolute inset-0"
        style={{
          background:
            "linear-gradient(160deg, #dbeafe 0%, #ede9fe 40%, #fce7f3 100%)",
        }}
      />

      {/* Status bar */}
      <div className="absolute left-0 right-0 top-0 z-10 flex h-10 items-center justify-between px-6 pt-2 text-xs font-semibold text-foreground/80">
        <span>12:34</span>
        <div className="flex items-center gap-1.5">
          <span className="h-2.5 w-2.5 rounded-full bg-foreground/80" />
          <span className="h-2.5 w-2.5 rounded-full bg-foreground/60" />
          <div className="flex h-3 w-6 items-center rounded-sm border border-foreground/60 px-0.5">
            <div className="h-1.5 w-3/4 rounded-[1px] bg-foreground/80" />
          </div>
        </div>
      </div>

      {/* App grid */}
      <div className="relative z-0 flex h-full flex-col px-6 pt-20">
        <div className="grid grid-cols-4 gap-x-4 gap-y-6">
          <AppIcon color="#3b82f6" letter="M" />
          <AppIcon color="#10b981" letter="W" />
          <AppIcon color="#f59e0b" letter="P" />
          <AppIcon color="#8b5cf6" letter="S" />

          <AppIcon color="#ef4444" letter="Y" />
          <AppIcon color="#06b6d4" letter="T" />
          <AppIcon color="#ec4899" letter="I" />
          <AppIcon color="#6366f1" letter="D" />

          <AppIcon color="#14b8a6" letter="C" />
          <AppIcon color="#f97316" letter="R" />
          <AppIcon color="#84cc16" letter="N" />
          <AppIcon color="#d946ef" letter="A" />
        </div>

        {/* Widget placeholder area */}
        <div className="mt-8 px-1">
          <YouTubeSubscriberWidget config={config} />
        </div>

        <div className="mt-6 grid grid-cols-4 gap-x-4 gap-y-6">
          <AppIcon color="#0ea5e9" letter="L" />
          <AppIcon color="#f43f5e" letter="G" />
          <AppIcon color="#22c55e" letter="F" />
          <AppIcon color="#a855f7" letter="B" />
        </div>
      </div>

      {/* Bottom nav hint */}
      <div className="absolute bottom-2 left-1/2 z-10 h-1 w-28 -translate-x-1/2 rounded-full bg-foreground/20" />
    </div>
  );
}
