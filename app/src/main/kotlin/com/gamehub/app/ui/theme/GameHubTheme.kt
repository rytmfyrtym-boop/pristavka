package com.gamehub.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0D0F1A)
val CardDark = Color(0xFF171B2E)
val CardElevated = Color(0xFF1F2540)
val TextPrimary = Color(0xFFF4F6FF)
val TextSecondary = Color(0xFF9BA3C2)

val Gold = Color(0xFFFFC107)
val Cyan = Color(0xFF00E5FF)
val Purple = Color(0xFF9C27B0)
val Green = Color(0xFF00E676)
val Red = Color(0xFFFF5252)

private val HubDarkColorScheme = darkColorScheme(
    primary = Cyan,
    onPrimary = BgDark,
    secondary = Gold,
    onSecondary = BgDark,
    tertiary = Purple,
    background = BgDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextSecondary,
    error = Red,
)

@Composable
fun GameHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HubDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
