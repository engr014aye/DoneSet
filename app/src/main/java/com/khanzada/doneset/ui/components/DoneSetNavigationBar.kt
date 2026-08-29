package com.khanzada.doneset.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Shared bottom navigation bar used by both [MainScreen] and [SettingsScreen].
 *
 * @param currentTab 0 = Tasks, 1 = Settings
 */
@Composable
fun DoneSetNavigationBar(
    currentTab: Int,
    onTasksClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected    = currentTab == 0,
            onClick     = onTasksClick,
            icon        = {
                Icon(
                    imageVector        = Icons.Rounded.CheckCircleOutline,
                    contentDescription = "Tasks tab"
                )
            },
            label       = { Text("Tasks") },
            colors      = NavigationBarItemDefaults.colors(
                selectedIconColor   = MaterialTheme.colorScheme.primary,
                selectedTextColor   = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                indicatorColor      = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            )
        )
        NavigationBarItem(
            selected    = currentTab == 1,
            onClick     = onSettingsClick,
            icon        = {
                Icon(
                    imageVector        = Icons.Rounded.Settings,
                    contentDescription = "Settings tab"
                )
            },
            label       = { Text("Settings") },
            colors      = NavigationBarItemDefaults.colors(
                selectedIconColor   = MaterialTheme.colorScheme.primary,
                selectedTextColor   = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                indicatorColor      = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            )
        )
    }
}
