package com.devqube.mysubs.ui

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devqube.mysubs.data.WidgetConfig

/** Makieta telefonu z widgetem na ekranie głównym — odpowiednik PhoneMockup.tsx. */
@Composable
fun PhoneMockup(config: WidgetConfig, modifier: Modifier = Modifier) {
    val phoneShape = RoundedCornerShape(40.dp)
    val wallpaper = Brush.linearGradient(
        colors = listOf(Color(0xFFDBEAFE), Color(0xFFEDE9FE), Color(0xFFFCE7F3)),
    )
    val iconColors = listOf(
        0xFF3B82F6, 0xFF10B981, 0xFFF59E0B, 0xFF8B5CF6,
        0xFFEF4444, 0xFF06B6D4, 0xFFEC4899, 0xFF6366F1,
        0xFF14B8A6, 0xFFF97316, 0xFF84CC16, 0xFFD946EF,
    ).map { Color(it) }

    Box(
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .aspectRatio(9f / 18f)
            .clip(phoneShape)
            .border(8.dp, Color(0x1A000000), phoneShape)
            .background(wallpaper),
    ) {
        // Pasek stanu
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("12:34", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xCC000000))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Dot(); Dot()
                Box(
                    Modifier
                        .size(width = 22.dp, height = 12.dp)
                        .border(1.dp, Color(0x99000000), RoundedCornerShape(2.dp)),
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 56.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            AppGrid(iconColors.take(8))

            // Widget na siatce
            WidgetPreview(config)

            AppGrid(iconColors.takeLast(4))
        }
    }
}

@Composable
private fun AppGrid(colors: List<Color>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        colors.chunked(4).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                rowColors.forEach { c ->
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(c),
                    )
                }
            }
        }
    }
}

@Composable
private fun Dot() {
    Box(Modifier.size(9.dp).clip(RoundedCornerShape(50)).background(Color(0xCC000000)))
}
