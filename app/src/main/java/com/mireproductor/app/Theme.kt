package com.mireproductor.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDarkTop = Color(0xFF14112E)
val BgDarkBottom = Color(0xFF090716)
val AccentPurple = Color(0xFF7B3FE4)
val AccentPink = Color(0xFFE040FB)
val CardSurface = Color(0xFF1E193D)
val TextPrimary = Color.White
val TextSecondary = Color(0xFFB3ACC9)
val DarkBg = Color(0xFF0F0F13)

private val MusicProColors = darkColorScheme(
    primary = AccentPurple,
    secondary = AccentPink,
    background = BgDarkBottom,
    surface = CardSurface,
    onPrimary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun MusicProTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = MusicProColors, content = content)
}
