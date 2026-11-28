package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AuraColorScheme = darkColorScheme(
    primary = AuraPrimary,
    onPrimary = Color.White,
    primaryContainer = AuraCardSurface,
    onPrimaryContainer = Color.White,
    secondary = AuraSecondary,
    onSecondary = Color.Black,
    tertiary = AuraTertiary,
    onTertiary = Color.White,
    background = AuraDarkBackground,
    onBackground = AuraTextPrimary,
    surface = AuraCardBackground,
    onSurface = AuraTextPrimary,
    surfaceVariant = AuraCardSurface,
    onSurfaceVariant = AuraTextSecondary,
    outline = AuraCardBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent dark neon broadcast studio theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AuraColorScheme,
        typography = Typography,
        content = content
    )
}
