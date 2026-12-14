package com.esoislamerpothe.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Brand palette (from the app icon): deep emerald, forest green, metallic gold, ivory, cream.
val DeepEmerald = Color(0xFF0B3D24)
val ForestGreen = Color(0xFF14663C)
val MetallicGold = Color(0xFFC9A227)
val SoftGold = Color(0xFFF2D675)
val WarmIvory = Color(0xFFFAF5E6)
val SoftCream = Color(0xFFF1EBD7)

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDEBD8),
    onPrimaryContainer = DeepEmerald,
    secondary = Color(0xFF8A6D0B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6E7B0),
    onSecondaryContainer = Color(0xFF3B2F00),
    background = WarmIvory,
    onBackground = Color(0xFF1B1B16),
    surface = WarmIvory,
    onSurface = Color(0xFF1B1B16),
    surfaceVariant = SoftCream,
    onSurfaceVariant = Color(0xFF444839)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE9C875),          // soft metallic gold
    onPrimary = Color(0xFF3B2F00),
    primaryContainer = Color(0xFF0E6B43),
    onPrimaryContainer = Color(0xFFF8F1DC),
    secondary = Color(0xFFF2D675),
    onSecondary = Color(0xFF3B2F00),
    secondaryContainer = Color(0xFF5A4700),
    onSecondaryContainer = Color(0xFFF6E7B0),
    background = Color(0xFF04170E),       // deep emerald
    onBackground = Color(0xFFF8F1DC),     // ivory
    surface = Color(0xFF0A2A1B),
    onSurface = Color(0xFFF8F1DC),
    surfaceVariant = Color(0xFF123D28),
    onSurfaceVariant = Color(0xFFD3DCC8)
)

@Composable
fun EsoIslamerPotheTheme(
    // The emerald-and-gold glass design is dark-only, whatever the phone's system setting is.
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
