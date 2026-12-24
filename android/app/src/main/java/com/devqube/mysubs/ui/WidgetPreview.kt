package com.devqube.mysubs.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devqube.mysubs.R
import com.devqube.mysubs.data.WidgetBackground
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetLayout
import com.devqube.mysubs.data.adjustColor
import com.devqube.mysubs.data.subscribersWord
import com.devqube.mysubs.widget.formatCount

/** Podgląd widgetu 1:1 z makietą YouTubeSubscriberWidget.tsx (proporcje 2×1). */
@Composable
fun WidgetPreview(config: WidgetConfig, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    val textColor = config.textComposeColor
    val accent = config.accentComposeColor

    val bgModifier = when (config.background) {
        WidgetBackground.GRADIENT -> Modifier.background(
            Brush.linearGradient(
                colors = listOf(config.bgComposeColor, Color(adjustColor(config.bgColorInt, -20))),
            ),
            shape,
        )
        WidgetBackground.GLASS -> Modifier
            .background(config.bgComposeColor.copy(alpha = 0.5f), shape)
            .border(1.dp, textColor.copy(alpha = 0.15f), shape)
        WidgetBackground.SOLID -> Modifier.background(config.bgComposeColor, shape)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f)
            .clip(shape)
            .then(bgModifier),
        contentAlignment = Alignment.Center,
    ) {
        when (config.layout) {
            WidgetLayout.HORIZONTAL -> Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Logo(accent, if (config.largeNumber) 56.dp else 44.dp)
                Column {
                    CountText(config.count, textColor, if (config.largeNumber) 40.sp else 34.sp)
                    if (config.showLabel) LabelText(config.count, textColor, 14.sp)
                }
            }

            WidgetLayout.VERTICAL -> Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Logo(accent, if (config.largeNumber) 48.dp else 36.dp)
                CountText(config.count, textColor, if (config.largeNumber) 40.sp else 34.sp)
                if (config.showLabel) LabelText(config.count, textColor, 12.sp)
            }

            WidgetLayout.COMPACT -> Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            ) {
                Logo(accent, if (config.largeNumber) 36.dp else 28.dp)
                CountText(config.count, textColor, if (config.largeNumber) 34.sp else 28.sp)
            }
        }
    }
}

@Composable
private fun Logo(color: Color, dimension: androidx.compose.ui.unit.Dp) {
    Image(
        painter = painterResource(R.drawable.ic_youtube),
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = Modifier.size(dimension),
    )
}

@Composable
private fun CountText(count: Long, color: Color, size: androidx.compose.ui.unit.TextUnit) {
    Text(
        text = formatCount(count),
        color = color,
        fontSize = size,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
    )
}

@Composable
private fun LabelText(count: Long, color: Color, size: androidx.compose.ui.unit.TextUnit) {
    Text(
        text = subscribersWord(count),
        color = color.copy(alpha = 0.8f),
        fontSize = size,
        fontWeight = FontWeight.Medium,
    )
}
