package com.devqube.mysubs.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.devqube.mysubs.MainActivity
import com.devqube.mysubs.R
import com.devqube.mysubs.data.AppLanguage
import com.devqube.mysubs.data.ConfigRepository
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetLayout
import com.devqube.mysubs.data.subscribersWord

/**
 * Widget ekranu głównego oparty na Glance. Skaluje się swobodnie; przy najmniejszym
 * rozmiarze (2×1) automatycznie przełącza się na tryb kompaktowy, zachowując
 * najważniejszą informację — logo YouTube i liczbę subskrybentów.
 */
class SubsWidget : GlanceAppWidget() {

    // Exact = pełna adaptacja do bieżącego rozmiaru (dowolne przeskalowanie użytkownika).
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repo = ConfigRepository(context)
        val saved = repo.get()
        provideContent {
            // Zbierane tutaj: dopóki widget działa (blisko minutę), update() nie uruchamia provideGlance od nowa.
            val config by repo.configFlow.collectAsState(initial = saved)
            val polish by AppLanguage.polish.collectAsState()
            // key: zmiana języka przerysowuje całą treść, bo napisy i zapis liczb nie są parametrami.
            key(polish) { WidgetBody(config) }
        }
    }
}

@Composable
private fun WidgetBody(config: WidgetConfig) {
    val size = LocalSize.current
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density

    val widthPx = (size.width.value * density).toInt()
    val heightPx = (size.height.value * density).toInt()
    val cornerPx = 24f * density
    val bgBitmap = buildBackgroundBitmap(widthPx, heightPx, cornerPx, config)

    // Poniżej tego progu (rozmiar ~2×1) wymuszamy tryb kompaktowy.
    val forceCompact = size.width < 170.dp || size.height < 56.dp
    val layout = if (forceCompact) WidgetLayout.COMPACT else config.layout

    val textColor = ColorProvider(config.textComposeColor)
    val accentFilter = ColorFilter.tint(ColorProvider(config.accentComposeColor))

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(bgBitmap),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = GlanceModifier.fillMaxSize(),
        )

        when (layout) {
            WidgetLayout.HORIZONTAL -> Row(
                modifier = GlanceModifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Logo(accentFilter, if (config.largeNumber) 44.dp else 36.dp)
                Spacer(GlanceModifier.width(12.dp))
                Column(verticalAlignment = Alignment.CenterVertically) {
                    Count(config.count, textColor, if (config.largeNumber) 34.sp else 28.sp)
                    if (config.showLabel) {
                        Spacer(GlanceModifier.height(2.dp))
                        Label(config.count, textColor)
                    }
                }
            }

            WidgetLayout.VERTICAL -> Column(
                modifier = GlanceModifier.fillMaxSize().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Logo(accentFilter, if (config.largeNumber) 40.dp else 32.dp)
                Spacer(GlanceModifier.height(6.dp))
                Count(config.count, textColor, if (config.largeNumber) 34.sp else 28.sp, TextAlign.Center)
                if (config.showLabel) {
                    Spacer(GlanceModifier.height(2.dp))
                    Label(config.count, textColor)
                }
            }

            WidgetLayout.COMPACT -> Row(
                modifier = GlanceModifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Logo(accentFilter, if (config.largeNumber) 30.dp else 26.dp)
                Spacer(GlanceModifier.width(10.dp))
                Count(config.count, textColor, if (config.largeNumber) 26.sp else 22.sp)
            }
        }
    }
}

@Composable
private fun Logo(filter: ColorFilter, dimension: androidx.compose.ui.unit.Dp) {
    Image(
        provider = ImageProvider(R.drawable.ic_youtube),
        contentDescription = null,
        colorFilter = filter,
        modifier = GlanceModifier.size(dimension),
    )
}

@Composable
private fun Count(
    count: Long,
    color: ColorProvider,
    fontSize: androidx.compose.ui.unit.TextUnit,
    align: TextAlign = TextAlign.Start,
) {
    Text(
        text = formatCount(count),
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            textAlign = align,
        ),
        maxLines = 1,
    )
}

@Composable
private fun Label(count: Long, color: ColorProvider) {
    Text(
        text = subscribersWord(count),
        style = TextStyle(color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium),
        maxLines = 1,
    )
}
