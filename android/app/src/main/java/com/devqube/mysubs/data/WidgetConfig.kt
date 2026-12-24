package com.devqube.mysubs.data

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class WidgetLayout { HORIZONTAL, VERTICAL, COMPACT }

enum class WidgetBackground { SOLID, GRADIENT, GLASS }

/**
 * Odpowiednik `WidgetConfig` z makiet TypeScript (src/components/youtube-widget/types.ts),
 * rozszerzony o pola potrzebne prawdziwej aplikacji: dane kanału i przełącznik powiadomień.
 */
@Serializable
data class WidgetConfig(
    val count: Long = 1_247_893,
    val layout: WidgetLayout = WidgetLayout.HORIZONTAL,
    val showLabel: Boolean = true,
    val largeNumber: Boolean = false,
    val background: WidgetBackground = WidgetBackground.SOLID,
    val bgColor: String = "#FF0000",
    val textColor: String = "#FFFFFF",
    val accentColor: String = "#FFFFFF",
    val usePreset: String = "youtube-red",
    // Ustawienia źródła danych (YouTube Data API v3)
    val channelId: String = "",
    val apiKey: String = "",
    val channelTitle: String = "",
    val notifyOnNewSub: Boolean = true,
) {
    val bgColorInt: Int get() = parseColor(bgColor, 0xFFFF0000.toInt())
    val textColorInt: Int get() = parseColor(textColor, 0xFFFFFFFF.toInt())
    val accentColorInt: Int get() = parseColor(accentColor, 0xFFFFFFFF.toInt())

    val bgComposeColor: Color get() = Color(bgColorInt)
    val textComposeColor: Color get() = Color(textColorInt)
    val accentComposeColor: Color get() = Color(accentColorInt)

    val hasChannel: Boolean get() = channelId.isNotBlank() && apiKey.isNotBlank()

    /** Ten sam kanał i licznik, wygląd wzięty z [other]. */
    fun withLookOf(other: WidgetConfig): WidgetConfig = copy(
        layout = other.layout,
        showLabel = other.showLabel,
        largeNumber = other.largeNumber,
        background = other.background,
        bgColor = other.bgColor,
        textColor = other.textColor,
        accentColor = other.accentColor,
        usePreset = other.usePreset,
    )
}

@Serializable
data class WidgetPreset(
    val id: String,
    val name: String,
    val config: WidgetConfig,
)

/** Odpowiednik listy PRESETS z WidgetCustomizer.tsx. */
val WIDGET_PRESETS: List<WidgetPreset> = listOf(
    WidgetPreset(
        id = "youtube-red",
        name = "YouTube Red",
        config = WidgetConfig(
            layout = WidgetLayout.HORIZONTAL,
            showLabel = true,
            largeNumber = false,
            background = WidgetBackground.SOLID,
            bgColor = "#FF0000",
            textColor = "#FFFFFF",
            accentColor = "#FFFFFF",
            usePreset = "youtube-red",
        ),
    ),
    WidgetPreset(
        id = "dark-mode",
        name = "Dark Mode",
        config = WidgetConfig(
            layout = WidgetLayout.HORIZONTAL,
            showLabel = true,
            largeNumber = false,
            background = WidgetBackground.SOLID,
            bgColor = "#18181B",
            textColor = "#FFFFFF",
            accentColor = "#FF0000",
            usePreset = "dark-mode",
        ),
    ),
    WidgetPreset(
        id = "minimal-white",
        name = "Minimal White",
        config = WidgetConfig(
            layout = WidgetLayout.HORIZONTAL,
            showLabel = true,
            largeNumber = false,
            background = WidgetBackground.SOLID,
            bgColor = "#FFFFFF",
            textColor = "#18181B",
            accentColor = "#FF0000",
            usePreset = "minimal-white",
        ),
    ),
    WidgetPreset(
        id = "glass",
        name = "Glass",
        config = WidgetConfig(
            layout = WidgetLayout.VERTICAL,
            showLabel = true,
            largeNumber = true,
            background = WidgetBackground.GLASS,
            bgColor = "#FFFFFF",
            textColor = "#FFFFFF",
            accentColor = "#FF0000",
            usePreset = "glass",
        ),
    ),
)

private fun parseColor(hex: String, fallback: Int): Int =
    runCatching { AndroidColor.parseColor(hex.trim()) }.getOrDefault(fallback)

/** Odpowiednik adjustColor() z YouTubeSubscriberWidget.tsx (rozjaśnia/przyciemnia). */
fun adjustColor(colorInt: Int, amount: Int): Int {
    val r = (AndroidColor.red(colorInt) + amount).coerceIn(0, 255)
    val g = (AndroidColor.green(colorInt) + amount).coerceIn(0, 255)
    val b = (AndroidColor.blue(colorInt) + amount).coerceIn(0, 255)
    return AndroidColor.argb(AndroidColor.alpha(colorInt), r, g, b)
}
