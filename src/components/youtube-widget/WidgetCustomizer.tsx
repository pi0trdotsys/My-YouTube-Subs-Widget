import { useLanguage } from "@/lib/language";
import { cn } from "@/lib/utils";
import { Label } from "@/components/ui/label";
import { Switch } from "@/components/ui/switch";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import type { WidgetConfig, WidgetPreset } from "./types";

interface WidgetCustomizerProps {
  config: WidgetConfig;
  onChange: (config: WidgetConfig) => void;
  className?: string;
}

const PRESETS: WidgetPreset[] = [
  {
    id: "youtube-red",
    name: "YouTube Red",
    config: {
      layout: "horizontal",
      showLabel: true,
      largeNumber: false,
      background: "solid",
      bgColor: "#FF0000",
      textColor: "#FFFFFF",
      accentColor: "#FFFFFF",
      usePreset: "youtube-red",
    },
  },
  {
    id: "dark-mode",
    name: "Dark Mode",
    config: {
      layout: "horizontal",
      showLabel: true,
      largeNumber: false,
      background: "solid",
      bgColor: "#18181B",
      textColor: "#FFFFFF",
      accentColor: "#FF0000",
      usePreset: "dark-mode",
    },
  },
  {
    id: "minimal-white",
    name: "Minimal White",
    config: {
      layout: "horizontal",
      showLabel: true,
      largeNumber: false,
      background: "solid",
      bgColor: "#FFFFFF",
      textColor: "#18181B",
      accentColor: "#FF0000",
      usePreset: "minimal-white",
    },
  },
  {
    id: "glass",
    name: "Glass",
    config: {
      layout: "vertical",
      showLabel: true,
      largeNumber: true,
      background: "glass",
      bgColor: "#FFFFFF",
      textColor: "#FFFFFF",
      accentColor: "#FF0000",
      usePreset: "glass",
    },
  },
];

export function WidgetCustomizer({ config, onChange, className }: WidgetCustomizerProps) {
  const { tr } = useLanguage();

  function update<K extends keyof WidgetConfig>(key: K, value: WidgetConfig[K]) {
    onChange({ ...config, [key]: value });
  }

  function applyPreset(presetId: string) {
    const preset = PRESETS.find((p) => p.id === presetId);
    if (!preset) return;
    onChange({ ...config, ...preset.config, usePreset: presetId });
  }

  return (
    <div className={cn("space-y-6", className)}>
      <Tabs defaultValue="presets" className="w-full">
        <TabsList className="grid w-full grid-cols-2">
          <TabsTrigger value="presets">{tr("presets")}</TabsTrigger>
          <TabsTrigger value="custom">{tr("custom")}</TabsTrigger>
        </TabsList>

        <TabsContent value="presets" className="space-y-4 pt-2">
          <div className="grid grid-cols-2 gap-3">
            {PRESETS.map((preset) => (
              <button
                key={preset.id}
                onClick={() => applyPreset(preset.id)}
                className={cn(
                  "flex flex-col items-start gap-2 rounded-xl border p-3 text-left transition-all",
                  config.usePreset === preset.id
                    ? "border-primary bg-primary/5 ring-1 ring-primary"
                    : "border-border bg-card hover:bg-accent",
                )}
              >
                <div
                  className="h-8 w-full rounded-lg shadow-sm"
                  style={{ backgroundColor: preset.config.bgColor }}
                />
                <span className="text-sm font-medium">{preset.name}</span>
              </button>
            ))}
          </div>
        </TabsContent>

        <TabsContent value="custom" className="space-y-5 pt-2">
          {/* Layout */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">{tr("layout")}</Label>
            <RadioGroup
              value={config.layout}
              onValueChange={(v) => update("layout", v as WidgetConfig["layout"])}
              className="grid grid-cols-3 gap-2"
            >
              {[
                { value: "horizontal", label: tr("layoutHorizontal") },
                { value: "vertical", label: tr("layoutVertical") },
                { value: "compact", label: tr("layoutCompact") },
              ].map((option) => (
                <div key={option.value}>
                  <RadioGroupItem
                    value={option.value}
                    id={`layout-${option.value}`}
                    className="peer sr-only"
                  />
                  <Label
                    htmlFor={`layout-${option.value}`}
                    className="flex cursor-pointer items-center justify-center rounded-lg border px-3 py-2 text-sm font-medium transition-all peer-data-[state=checked]:border-primary peer-data-[state=checked]:bg-primary/5"
                  >
                    {option.label}
                  </Label>
                </div>
              ))}
            </RadioGroup>
          </div>

          {/* Background type */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">{tr("background")}</Label>
            <RadioGroup
              value={config.background}
              onValueChange={(v) => update("background", v as WidgetConfig["background"])}
              className="grid grid-cols-3 gap-2"
            >
              {[
                { value: "solid", label: tr("backgroundSolid") },
                { value: "gradient", label: tr("backgroundGradient") },
                { value: "glass", label: tr("backgroundGlass") },
              ].map((option) => (
                <div key={option.value}>
                  <RadioGroupItem
                    value={option.value}
                    id={`bg-${option.value}`}
                    className="peer sr-only"
                  />
                  <Label
                    htmlFor={`bg-${option.value}`}
                    className="flex cursor-pointer items-center justify-center rounded-lg border px-3 py-2 text-sm font-medium transition-all peer-data-[state=checked]:border-primary peer-data-[state=checked]:bg-primary/5"
                  >
                    {option.label}
                  </Label>
                </div>
              ))}
            </RadioGroup>
          </div>

          {/* Colors */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">{tr("colors")}</Label>
            <div className="grid grid-cols-3 gap-3">
              <ColorInput
                label={tr("background")}
                value={config.bgColor}
                onChange={(v) => update("bgColor", v)}
              />
              <ColorInput
                label={tr("colorText")}
                value={config.textColor}
                onChange={(v) => update("textColor", v)}
              />
              <ColorInput
                label={tr("colorAccent")}
                value={config.accentColor}
                onChange={(v) => update("accentColor", v)}
              />
            </div>
          </div>

          {/* Toggles */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">{tr("options")}</Label>
            <div className="space-y-3 rounded-xl border p-4">
              <Toggle
                label={tr("showLabel")}
                checked={config.showLabel}
                onChange={(v) => update("showLabel", v)}
              />
              <Toggle
                label={tr("largeNumber")}
                checked={config.largeNumber}
                onChange={(v) => update("largeNumber", v)}
              />
            </div>
          </div>
        </TabsContent>
      </Tabs>
    </div>
  );
}

function ColorInput({
  label,
  value,
  onChange,
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
}) {
  return (
    <div className="flex flex-col gap-1.5">
      <Label className="text-xs text-muted-foreground">{label}</Label>
      <div className="flex items-center gap-2">
        <input
          type="color"
          aria-label={label}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="h-9 w-9 cursor-pointer rounded-lg border bg-transparent p-0.5"
        />
        <input
          type="text"
          aria-label={label}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="h-9 flex-1 rounded-md border bg-background px-2 text-xs font-mono"
        />
      </div>
    </div>
  );
}

function Toggle({
  label,
  checked,
  onChange,
}: {
  label: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
}) {
  return (
    <div className="flex items-center justify-between gap-3">
      <Label className="text-sm">{label}</Label>
      <Switch aria-label={label} checked={checked} onCheckedChange={onChange} />
    </div>
  );
}
