package com.devqube.mysubs.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Red = Color(0xFFFF0000)

private val LightColors = lightColorScheme(
    primary = Red,
    onPrimary = Color.White,
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFF7F7F8),
)

private val DarkColors = darkColorScheme(
    primary = Red,
    onPrimary = Color.White,
    surface = Color(0xFF1C1C1F),
    background = Color(0xFF121214),
)

@Composable
fun MyYouTubeSubsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
