package com.khanzada.doneset

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import com.khanzada.doneset.ui.screens.AppScreen
import com.khanzada.doneset.ui.theme.DoneSetTheme

/**
 * Single activity.
 *
 * Reads the theme preference from SharedPreferences so the chosen
 * theme (System / Light / Dark) persists across app restarts.
 * The preference is written back inside [SettingsScreen] via the
 * [onThemeChange] callback.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // installSplashScreen MUST be called before super.onCreate()
        // so the system knows to show the splash theme (Theme.DoneSet.Splash)
        // before Compose renders the first frame.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("doneset_prefs", Context.MODE_PRIVATE)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var themeMode by remember {
                mutableStateOf(prefs.getString("theme_mode", "system") ?: "system")
            }

            val isDark = when (themeMode) {
                "dark"  -> true
                "light" -> false
                else    -> systemDark
            }

            DoneSetTheme(darkTheme = isDark) {
                AppScreen(
                    themeMode     = themeMode,
                    onThemeChange = { newMode ->
                        themeMode = newMode
                        prefs.edit().putString("theme_mode", newMode).apply()
                    }
                )
            }
        }
    }
}
