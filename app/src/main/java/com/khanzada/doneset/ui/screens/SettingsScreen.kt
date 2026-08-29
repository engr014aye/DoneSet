package com.khanzada.doneset.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khanzada.doneset.BuildConfig
import com.khanzada.doneset.ui.components.DoneSetNavigationBar
import com.khanzada.doneset.ui.theme.ElectricIndigo
import com.khanzada.doneset.viewmodel.SortOrder
import com.khanzada.doneset.viewmodel.TaskViewModel

private const val PRIVACY_POLICY_URL = "https://doc-hosting.flycricket.io/doneset-privacy-policy/663cd360-7d5c-46e9-92a8-6fa486cc096b/privacy"

/**
 * Settings screen — iOS-style grouped sections.
 *
 * Like MainScreen, the "Settings" title lives directly in the scrollable
 * Column (not in a LargeTopAppBar) so it appears immediately below the
 * status bar with no floating-bar gap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeChange: (String) -> Unit,
    viewModel: TaskViewModel,
    onNavigateToTasks: () -> Unit
) {
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    Scaffold(
        bottomBar = {
            DoneSetNavigationBar(
                currentTab      = 1,
                onTasksClick    = onNavigateToTasks,
                onSettingsClick = { /* already here */ }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ── Title — right below status bar, no floating-bar gap ───────────
            Text(
                text       = "Settings",
                style      = MaterialTheme.typography.displaySmall,   // 36sp
                fontWeight = FontWeight.ExtraBold,
                color      = MaterialTheme.colorScheme.onBackground,
                modifier   = Modifier.padding(top = 4.dp, bottom = 0.dp)
            )

            // ── APPEARANCE ────────────────────────────────────────────────────
            SettingsSection(label = "Appearance") {
                SettingsOptionRow(
                    title   = "System",
                    selected = themeMode == "system",
                    isFirst  = true,
                    isLast   = false,
                    onClick  = { onThemeChange("system") }
                )
                HorizontalDivider(
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    modifier = Modifier.padding(start = 16.dp)
                )
                SettingsOptionRow(
                    title   = "Light",
                    selected = themeMode == "light",
                    isFirst  = false,
                    isLast   = false,
                    onClick  = { onThemeChange("light") }
                )
                HorizontalDivider(
                    color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                    modifier = Modifier.padding(start = 16.dp)
                )
                SettingsOptionRow(
                    title   = "Dark",
                    selected = themeMode == "dark",
                    isFirst  = false,
                    isLast   = true,
                    onClick  = { onThemeChange("dark") }
                )
            }

            // ── TASK ORDER ────────────────────────────────────────────────────
            SettingsSection(label = "Task Order") {
                SortOrder.entries.forEachIndexed { index, order ->
                    if (index > 0) {
                        HorizontalDivider(
                            color    = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                    SettingsOptionRow(
                        title    = order.displayName,
                        selected = sortOrder == order,
                        isFirst  = index == 0,
                        isLast   = index == SortOrder.entries.lastIndex,
                        onClick  = { viewModel.setSortOrder(order) }
                    )
                }
            }

            // ── ABOUT ─────────────────────────────────────────────────────────
            SettingsSection(label = "About") {
                SettingsInfoRow(
                    title    = "DoneSet",
                    trailing = BuildConfig.VERSION_NAME,
                    isFirst  = true,
                    isLast   = true
                )
            }

            // ── PRIVACY ───────────────────────────────────────────────────────
            SettingsSection(label = "Privacy") {
                SettingsLinkRow(
                    title   = "Privacy Policy",
                    isFirst = true,
                    isLast  = true,
                    onClick = { runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) } }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ── Section wrapper with label ────────────────────────────────────────────────
@Composable
private fun SettingsSection(
    label: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text     = label.uppercase(),
            style    = MaterialTheme.typography.titleMedium,
            color    = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
        )
        Surface(
            modifier       = Modifier.fillMaxWidth(),
            shape          = RoundedCornerShape(16.dp),
            color          = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 0.dp
        ) {
            Column { content() }
        }
    }
}

// ── Selectable option row (checkmark when active) ─────────────────────────────
@Composable
private fun SettingsOptionRow(
    title: String,
    selected: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val shape = when {
        isFirst && isLast -> RoundedCornerShape(16.dp)
        isFirst           -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        isLast            -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
        else              -> RoundedCornerShape(0.dp)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics {
                contentDescription = if (selected) "$title, selected" else "$title, not selected"
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(
            text  = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (selected) {
            Icon(
                imageVector        = Icons.Rounded.Check,
                contentDescription = null,
                tint               = ElectricIndigo,
                modifier           = Modifier.size(20.dp)
            )
        }
    }
}

// ── Info row (non-clickable, trailing text on right) ──────────────────────────
@Composable
private fun SettingsInfoRow(
    title: String,
    trailing: String,
    isFirst: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(text = trailing, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f))
    }
}

// ── Link row (chevron, opens URL) ─────────────────────────────────────────────
@Composable
private fun SettingsLinkRow(
    title: String,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val shape = when {
        isFirst && isLast -> RoundedCornerShape(16.dp)
        isFirst           -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        isLast            -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
        else              -> RoundedCornerShape(0.dp)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics { contentDescription = "Open $title" },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Icon(
            imageVector        = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint               = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
            modifier           = Modifier.size(20.dp)
        )
    }
}
