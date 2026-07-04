package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryForest,
    onPrimary = SurfaceWhite,
    secondary = AccentGold,
    onSecondary = TextCharcoal,
    background = CreamBg,
    onBackground = TextCharcoal,
    surface = SurfaceWhite,
    onSurface = TextCharcoal,
    surfaceVariant = SoftGoldBg,
    onSurfaceVariant = TextMuted,
    outline = AccentGold
)

// A sophisticated deep forest dark scheme as fallback/darkmode
private val DarkColorScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = PrimaryForest,
    secondary = PrimaryForest,
    onSecondary = CreamBg,
    background = Color(0xFF132219), // Extra deep forest night background
    onBackground = CreamBg,
    surface = Color(0xFF1E3326),
    onSurface = CreamBg,
    surfaceVariant = Color(0xFF253D2E),
    onSurfaceVariant = BorderLight,
    outline = AccentGold
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve strict brand colors rather than system colors
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
