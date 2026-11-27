package com.gamehub.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Apple / iOS System Palette
val BgDark = Color(0xFFF2F2F7)          // iOS System Grouped Background
val CardDark = Color(0xFFFFFFFF)        // Pure White iOS Card
val CardElevated = Color(0xFFE5E5EA)    // iOS System Gray 5 / Pill Surface
val TextPrimary = Color(0xFF000000)     // Apple Label
val TextSecondary = Color(0xFF6E6E73)   // Apple Secondary Label
val HairlineBorder = Color(0xFFD1D1D6)  // iOS Separator

val Gold = Color(0xFFFF9500)            // Apple System Orange / Gold
val Cyan = Color(0xFF007AFF)            // Apple System Blue
val Purple = Color(0xFFAF52DE)          // Apple System Purple
val Green = Color(0xFF34C759)           // Apple System Green
val Red = Color(0xFFFF3B30)             // Apple System Red

private val HubAppleLightColorScheme = lightColorScheme(
    primary = Cyan,
    onPrimary = Color.White,
    secondary = Gold,
    onSecondary = Color.White,
    tertiary = Purple,
    onTertiary = Color.White,
    background = BgDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextSecondary,
    error = Red,
    onError = Color.White,
)

@Composable
fun GameHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HubAppleLightColorScheme,
        typography = Typography,
        content = content,
    )
}
