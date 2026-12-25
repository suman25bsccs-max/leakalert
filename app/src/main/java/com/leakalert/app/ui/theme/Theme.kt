package com.leakalert.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LeakAlertLightColors = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = PrimaryBlueLight,
    onPrimaryContainer = PrimaryBlueDark,
    secondary = AccentCyan,
    onSecondary = SurfaceWhite,
    background = BackgroundIce,
    onBackground = DeepNavy,
    surface = SurfaceWhite,
    onSurface = DeepNavy,
    surfaceVariant = PrimaryBlueLight,
    onSurfaceVariant = SlateText,
    outline = CardBorder,
    error = StatusRed,
    onError = SurfaceWhite
)

private val LeakAlertDarkColors = darkColorScheme(
    primary = DarkPrimaryBlue,
    onPrimary = DeepNavy,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = AccentCyan,
    onSecondary = DeepNavy,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardBorder,
    error = StatusRed,
    onError = SurfaceWhite
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun LeakAlertTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LeakAlertDarkColors else LeakAlertLightColors
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LeakAlertTypography,
            content = content
        )
    }
}
