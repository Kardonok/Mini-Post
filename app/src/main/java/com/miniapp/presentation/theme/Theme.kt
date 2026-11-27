package com.miniapp.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PeachForeground,
    onPrimary = PeachBackground,

    secondary = PeachForeground,
    onSecondary = PeachBackground,

    tertiary = PeachForeground,
    onTertiary = PeachBackground,

    background = PeachBackground,
    onBackground = PeachForeground,

    surface = PeachSurface,
    onSurface = PeachForeground,

    surfaceVariant = PeachSurface,
    onSurfaceVariant = PeachForeground,

    outline = PeachForeground
)

private val DarkColorScheme = darkColorScheme(
    primary = GraphiteForeground,
    onPrimary = GraphiteBackground,

    secondary = GraphiteForeground,
    onSecondary = GraphiteBackground,

    tertiary = GraphiteForeground,
    onTertiary = GraphiteBackground,

    background = GraphiteBackground,
    onBackground = GraphiteForeground,

    surface = GraphiteSurface,
    onSurface = GraphiteForeground,

    surfaceVariant = GraphiteSurface,
    onSurfaceVariant = GraphiteForeground,

    outline = GraphiteForeground
)

@Composable
fun MiniAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            DarkColorScheme
        } else {
            LightColorScheme
        },
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
