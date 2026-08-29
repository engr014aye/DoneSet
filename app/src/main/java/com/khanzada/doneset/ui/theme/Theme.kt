package com.khanzada.doneset.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Dark Color Scheme (OLED pure black) ───────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary              = ElectricIndigo,
    onPrimary            = Color.White,
    primaryContainer     = ElectricIndigoDim,
    onPrimaryContainer   = ElectricIndigoLight,

    secondary            = DarkSubtext,
    onSecondary          = Color.White,

    background           = DarkBackground,
    onBackground         = DarkOnBackground,

    surface              = DarkSurface,
    onSurface            = DarkOnSurface,
    surfaceVariant       = DarkSurfaceVariant,
    onSurfaceVariant     = DarkSubtext,

    outline              = DarkDivider,
    error                = DangerRed,
    onError              = Color.White,
)

// ── Light Color Scheme (pure white) ───────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary              = ElectricIndigo,
    onPrimary            = Color.White,
    primaryContainer     = Color(0xFFE0E7FF),
    onPrimaryContainer   = ElectricIndigoDim,

    secondary            = LightSubtext,
    onSecondary          = Color.White,

    background           = LightBackground,
    onBackground         = LightOnBackground,

    surface              = LightSurface,
    onSurface            = LightOnSurface,
    surfaceVariant       = LightSurfaceVariant,
    onSurfaceVariant     = LightSubtext,

    outline              = LightDivider,
    error                = DangerRed,
    onError              = Color.White,
)

/**
 * Root theme for DoneSet.
 *
 * Always applies the monochrome dark/light scheme rather than dynamic color,
 * so the OLED-black and Electric-Indigo brand are preserved on all devices.
 */
@Composable
fun DoneSetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Push status bar and navigation bar colors to match the OLED background
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = DoneSetTypography,
        content     = content
    )
}
