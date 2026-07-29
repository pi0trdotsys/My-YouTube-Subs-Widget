export type WidgetLayout = "horizontal" | "vertical" | "compact";
export type WidgetBackground = "solid" | "gradient" | "glass";

export interface WidgetConfig {
  count: number;
  layout: WidgetLayout;
  showLabel: boolean;
  largeNumber: boolean;
  background: WidgetBackground;
  bgColor: string;
  textColor: string;
  accentColor: string;
  usePreset: string;
}

export interface WidgetPreset {
  id: string;
  name: string;
  config: Omit<WidgetConfig, "count">;
}
