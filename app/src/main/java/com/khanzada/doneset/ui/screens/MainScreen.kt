package com.khanzada.doneset.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khanzada.doneset.data.db.TaskEntity
import com.khanzada.doneset.ui.components.AddTaskSheet
import com.khanzada.doneset.ui.components.DoneSetNavigationBar
import com.khanzada.doneset.ui.components.TaskItem
import com.khanzada.doneset.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

/**
 * Main task list screen.
 *
 * The title "DoneSet" is placed directly inside the scrollable content
 * (not in a LargeTopAppBar) so it sits immediately below the status bar
 * with no extra floating bar gap — exactly like iOS large-title navigation.
 *
 * Scaffold provides only the FAB, SnackbarHost, and BottomBar.
 * The innerPadding from Scaffold correctly carries the status-bar inset
 * so content never draws behind the clock/icons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: TaskViewModel,
    onNavigateToSettings: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { showAddSheet = true },
                shape          = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor   = Color.White,
                elevation      = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 6.dp
                ),
                modifier = Modifier.semantics {
                    contentDescription = "Add a new task"
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData   = data,
                    shape          = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor   = MaterialTheme.colorScheme.onSurface,
                    actionColor    = MaterialTheme.colorScheme.primary
                )
            }
        },
        bottomBar = {
            DoneSetNavigationBar(
                currentTab      = 0,
                onTasksClick    = { /* already here */ },
                onSettingsClick = onNavigateToSettings
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        val pendingTasks   = tasks.filter { !it.isCompleted }
        val completedTasks = tasks.filter { it.isCompleted }

        if (tasks.isEmpty()) {
            // ── Empty state: title at top, illustration centered ──────────────
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                ScreenTitle(text = "DoneSet")
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateContent()
                }
            }
        } else {
            // ── Task list: title is first list item, scrolls naturally ────────
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding      = PaddingValues(
                    start  = 16.dp,
                    end    = 16.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { ScreenTitle(text = "DoneSet") }

                // Pending tasks
                if (pendingTasks.isNotEmpty()) {
                    item {
                        SectionLabel(
                            text     = "${pendingTasks.size} remaining",
                            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                        )
                    }
                    items(items = pendingTasks, key = { it.id }) { task ->
                        AnimatedTaskItem(
                            task     = task,
                            onDelete = {
                                viewModel.deleteTask(task)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message     = "Task deleted",
                                        actionLabel = "Undo",
                                        duration    = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undoDelete()
                                    }
                                }
                            },
                            onToggle = { viewModel.toggleTask(task) }
                        )
                    }
                }

                // Completed tasks
                if (completedTasks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionLabel(
                            text     = "Completed",
                            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                        )
                    }
                    items(items = completedTasks, key = { it.id }) { task ->
                        AnimatedTaskItem(
                            task     = task,
                            onDelete = {
                                viewModel.deleteTask(task)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message     = "Task deleted",
                                        actionLabel = "Undo",
                                        duration    = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undoDelete()
                                    }
                                }
                            },
                            onToggle = { viewModel.toggleTask(task) }
                        )
                    }
                }
            }
        }
    }

    // ── Add Task Bottom Sheet ─────────────────────────────────────────────────
    if (showAddSheet) {
        AddTaskSheet(
            onDismiss = { showAddSheet = false },
            onSave    = { title ->
                viewModel.addTask(title)
                showAddSheet = false
            }
        )
    }
}

// ── Large screen title — sits directly below status bar, scrolls with content ─
@Composable
private fun ScreenTitle(text: String) {
    Text(
        text       = text,
        style      = MaterialTheme.typography.displaySmall,   // 36sp
        fontWeight = FontWeight.ExtraBold,
        color      = MaterialTheme.colorScheme.onBackground,
        modifier   = Modifier.padding(top = 4.dp, bottom = 16.dp)
    )
}

// ── Animated wrapper for task rows ────────────────────────────────────────────
@Composable
private fun AnimatedTaskItem(
    task: TaskEntity,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        enter   = slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness    = Spring.StiffnessMediumLow
            )
        ) + fadeIn(),
        exit    = slideOutHorizontally(
            targetOffsetX = { -it },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness    = Spring.StiffnessLow
            )
        ) + fadeOut()
    ) {
        TaskItem(task = task, onDelete = onDelete, onToggle = onToggle)
    }
}

// ── Section header label ──────────────────────────────────────────────────────
@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text     = text.uppercase(),
        style    = MaterialTheme.typography.titleMedium,
        color    = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
        modifier = modifier
    )
}

// ── Empty state centre content ────────────────────────────────────────────────
@Composable
private fun EmptyStateContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text       = "✓",
            fontSize   = 72.sp,
            color      = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text       = "All clear!",
            style      = MaterialTheme.typography.titleLarge,
            color      = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text      = "Tap + to add your first task",
            style     = MaterialTheme.typography.bodyLarge,
            color     = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f),
            textAlign = TextAlign.Center
        )
    }
}
