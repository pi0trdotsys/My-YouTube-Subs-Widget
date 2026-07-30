package com.devqube.mysubs.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import com.devqube.mysubs.data.WidgetBackground
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.adjustColor
import java.text.NumberFormat
import java.util.Locale

private val plFormatter: NumberFormat = NumberFormat.getInstance(Locale.forLanguageTag("pl-PL"))

/** Odpowiednik formatCount() z makiet — grupowanie tysięcy wg pl-PL. */
fun formatCount(count: Long): String = plFormatter.format(count)

/**
 * Rysuje tło widgetu (zaokrąglony prostokąt) jako bitmapę o dokładnym rozmiarze piksela,
 * dzięki czemu zaokrąglone rogi są ostre na każdej wersji Androida.
 * Obsługuje solid / gradient / glass tak jak makieta w YouTubeSubscriberWidget.tsx.
 */
fun buildBackgroundBitmap(widthPx: Int, heightPx: Int, cornerPx: Float, config: WidgetConfig): Bitmap {
    val w = widthPx.coerceAtLeast(1)
    val h = heightPx.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    when (config.background) {
        WidgetBackground.GRADIENT -> {
            val start = config.bgColorInt
            val end = adjustColor(start, -20)
            paint.shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                start, end, Shader.TileMode.CLAMP,
            )
        }
        WidgetBackground.GLASS -> {
            // Widget nie może rozmyć tapety, więc szkło = półprzezroczysty kolor (jak `${bgColor}80`).
            paint.color = (config.bgColorInt and 0x00FFFFFF) or 0x80000000.toInt()
        }
        WidgetBackground.SOLID -> {
            paint.color = config.bgColorInt
        }
    }

    canvas.drawRoundRect(rect, cornerPx, cornerPx, paint)
    return bitmap
}
