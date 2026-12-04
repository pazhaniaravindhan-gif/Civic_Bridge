package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = Color.White,
    primaryContainer = SecondaryContainer,
    onPrimaryContainer = PrimaryTealDark,
    secondary = SecondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2F1F0),
    onSecondaryContainer = Color(0xFF003830),
    tertiary = AccentSaffron,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEBD6),
    onTertiaryContainer = Color(0xFF5D1D00),
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceLight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondary,
    outline = DividerColor,
    error = PriorityCriticalRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryTealDarkTheme,
    onPrimary = PrimaryTealDark,
    primaryContainer = PrimaryTeal,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF00332C),
    tertiary = AccentSaffronDarkTheme,
    onTertiary = Color(0xFF4E1600),
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0xFF334155),
    error = Color(0xFFEF5350),
    onError = Color.Black
)

@Composable
fun JharkhandInnovatesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
