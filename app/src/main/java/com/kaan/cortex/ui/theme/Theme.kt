package com.kaan.cortex.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CortexColorScheme = darkColorScheme(
    primary = AccentSolid,
    onPrimary = Color_White,
    secondary = AccentEnd,
    background = CortexBackground,
    onBackground = TextPrimary,
    surface = CortexSurface,
    onSurface = TextPrimary,
    surfaceVariant = CortexSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = StatusError,
)

private val Color_White = androidx.compose.ui.graphics.Color(0xFFFFFFFF)

@Composable
fun CortexTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = CortexColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = CortexBackground.toArgb()
            window.navigationBarColor = CortexBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CortexTypography,
        content = content
    )
}
