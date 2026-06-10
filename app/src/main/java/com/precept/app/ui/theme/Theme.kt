package com.precept.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PreceptPrimary,
    onPrimary = PreceptOnPrimary,
    primaryContainer = PreceptPrimaryLight,
    background = PreceptBackground,
    surface = PreceptSurface,
    onBackground = PreceptOnBackground,
    onSurface = PreceptOnSurface,
    onSurfaceVariant = PreceptOnSurfaceVariant,
    surfaceVariant = PreceptSurfaceVariant,
    outline = PreceptOutline,
    error = PreceptError,
    onError = PreceptOnError
)

private val DarkColorScheme = darkColorScheme(
    primary = PreceptDarkPrimary,
    onPrimary = PreceptDarkOnPrimary,
    primaryContainer = PreceptDarkPrimary,
    background = PreceptDarkBackground,
    surface = PreceptDarkSurface,
    onBackground = PreceptDarkOnBackground,
    onSurface = PreceptDarkOnSurface,
    onSurfaceVariant = PreceptDarkOnSurfaceVariant,
    surfaceVariant = PreceptDarkSurfaceVariant,
    outline = PreceptDarkOutline,
    error = PreceptDarkError,
    onError = PreceptDarkOnError
)

@Composable
fun PreceptTheme(
    themeMode: String = "SYSTEM",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            window.navigationBarColor = Color.Transparent.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PreceptTypography,
        shapes = PreceptShapes,
        content = content
    )
}