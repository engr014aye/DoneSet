package com.khanzada.doneset.ui.screens

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.khanzada.doneset.viewmodel.TaskViewModel

/**
 * Root composable that owns:
 *  - The shared [TaskViewModel] (single instance across both tabs)
 *  - The current tab selection state
 *  - Theme mode + callback (passed down from [MainActivity])
 *
 * Switching tabs is instant — no back stack, no navigation library overhead.
 * The ViewModel survives tab switches because it is scoped to the Activity.
 */
@Composable
fun AppScreen(
    themeMode: String,
    onThemeChange: (String) -> Unit
) {
    val viewModel: TaskViewModel = viewModel()
    var currentTab by remember { mutableIntStateOf(0) }

    when (currentTab) {
        0 -> MainScreen(
            viewModel           = viewModel,
            onNavigateToSettings = { currentTab = 1 }
        )
        1 -> SettingsScreen(
            themeMode          = themeMode,
            onThemeChange      = onThemeChange,
            viewModel          = viewModel,
            onNavigateToTasks  = { currentTab = 0 }
        )
    }
}
