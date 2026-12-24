package com.vijayai.studio.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF08080A)
val SurfaceDark = Color(0xFF151518)
val SurfaceRaised = Color(0xFF1E1E23)
val Gold = Color(0xFFE6BD4A)
val TextPrimary = Color(0xFFEEEEEE)
val TextMuted = Color(0xFF8F8B80)
val ErrorRed = Color(0xFFFF6B6B)
val SuccessGreen = Color(0xFF5BD68A)
val OutlineDark = Color(0xFF2C2C33)
val GoldContainer = Color(0xFF2A2410)

private val VijayColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF1A1400),
    primaryContainer = Color(0xFF3A2F0E),
    onPrimaryContainer = Gold,
    secondary = Gold,
    onSecondary = Color(0xFF1A1400),
    background = Bg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextMuted,
    error = ErrorRed,
    onError = Color(0xFF2A0000),
    outline = OutlineDark
)

@Composable
fun VijayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VijayColors, content = content)
}
