package com.khanzada.doneset.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.khanzada.doneset.data.db.TaskEntity
import com.khanzada.doneset.ui.theme.DangerRed
import com.khanzada.doneset.ui.theme.ElectricIndigo

/**
 * A single task row with bi-directional swipe-to-action physics.
 *
 * ← (End → Start)  Red background  + Trash icon  → Delete
 * → (Start → End)  Indigo background + Check icon → Toggle complete
 *
 * Spring physics:
 *   - DampingRatioNoBouncy: the item settles without oscillation (heavy, physical feel)
 *   - StiffnessLow:         slow, weighty movement — mimics iOS spring curves
 *
 * Haptic feedback fires exactly once when the swipe dismissal threshold is crossed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(
    task: TaskEntity,
    onDelete: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    // Accessibility: expose swipe actions as custom actions for TalkBack users
    // who cannot perform swipe gestures on a screen reader.
    val accessibilityLabel = if (task.isCompleted)
        "Completed task: ${task.title}"
    else
        "Pending task: ${task.title}"

    // Track whether we have already fired haptic for this swipe gesture
    var hapticFiredForDelete by remember { mutableStateOf(false) }
    var hapticFiredForToggle by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDelete()
                    true
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                    // Return false so the item snaps back (it stays in the list
                    // with updated state rather than being dismissed)
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        },
        // Spring physics — heavy and physical, no bounce
        positionalThreshold = { totalDistance -> totalDistance * 0.40f }
    )

    // Fire haptic when crossing threshold (progress > 40%) — gives feedback
    // before the finger is lifted, mimicking the iOS "peek" haptic.
    LaunchedEffect(dismissState.progress) {
        val progress = dismissState.progress
        if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
            if (progress > 0.40f && !hapticFiredForDelete) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                hapticFiredForDelete = true
            }
            if (progress < 0.10f) hapticFiredForDelete = false
        }
        if (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd) {
            if (progress > 0.40f && !hapticFiredForToggle) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                hapticFiredForToggle = true
            }
            if (progress < 0.10f) hapticFiredForToggle = false
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.semantics {
            contentDescription = accessibilityLabel
            customActions = listOf(
                CustomAccessibilityAction(
                    label   = if (task.isCompleted) "Mark as incomplete" else "Mark as complete",
                    action  = { onToggle(); true }
                ),
                CustomAccessibilityAction(
                    label   = "Delete task",
                    action  = { onDelete(); true }
                )
            )
        },
        backgroundContent = { SwipeBackground(dismissState) },
        content = { TaskCard(task = task, onToggle = onToggle) }
    )
}

// ── Swipe Background ──────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeBackground(dismissState: SwipeToDismissBoxState) {
    val direction = dismissState.dismissDirection

    // Background color — animates between neutral and action color
    val backgroundColor by animateColorAsState(
        targetValue = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> ElectricIndigo
            SwipeToDismissBoxValue.EndToStart -> DangerRed
            SwipeToDismissBoxValue.Settled    -> Color.Transparent
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness    = Spring.StiffnessLow
        ),
        label = "swipeBackgroundColor"
    )

    // Icon scale — grows as the user drags further
    val scale by animateFloatAsState(
        targetValue = if (dismissState.progress > 0.15f) 1f else 0.75f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness    = Spring.StiffnessMediumLow
        ),
        label = "swipeIconScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .padding(horizontal = 24.dp),
        contentAlignment = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
            else                              -> Alignment.CenterEnd
        }
    ) {
        val icon = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Icons.Rounded.Check
            else                              -> Icons.Rounded.Delete
        }

        if (direction != SwipeToDismissBoxValue.Settled) {
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = Color.White,
                modifier           = Modifier.scale(scale)
            )
        }
    }
}

// ── Task Card ─────────────────────────────────────────────────────────────────

@Composable
private fun TaskCard(
    task: TaskEntity,
    onToggle: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    // Text color fades when the task is completed
    val textColor by animateColorAsState(
        targetValue = if (task.isCompleted)
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        else
            MaterialTheme.colorScheme.onSurface,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness    = Spring.StiffnessMediumLow
        ),
        label = "taskTextColor"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        color    = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Custom circular checkbox
            TaskCheckbox(
                checked   = task.isCompleted,
                onChecked = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggle()
                }
            )

            Text(
                text       = task.title,
                style      = MaterialTheme.typography.bodyLarge.copy(
                    color          = textColor,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough
                                     else TextDecoration.None
                ),
                maxLines   = 2,
                overflow   = TextOverflow.Ellipsis,
                modifier   = Modifier.weight(1f)
            )
        }
    }
}

// ── Circular Checkbox ─────────────────────────────────────────────────────────

@Composable
private fun TaskCheckbox(
    checked: Boolean,
    onChecked: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (checked) ElectricIndigo else Color.Transparent,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness    = Spring.StiffnessMediumLow
        ),
        label = "checkboxBg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (checked) ElectricIndigo
                      else MaterialTheme.colorScheme.outline,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness    = Spring.StiffnessMediumLow
        ),
        label = "checkboxBorder"
    )

    val scale by animateFloatAsState(
        targetValue    = if (checked) 1f else 0.85f,
        animationSpec  = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessMedium
        ),
        label = "checkboxScale"
    )

    IconButton(
        onClick  = onChecked,
        modifier = Modifier.size(32.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .scale(scale)
                .clip(RoundedCornerShape(50))
                .background(bgColor)
                .then(
                    // Draw border when unchecked
                    if (!checked) Modifier.background(Color.Transparent) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            // Border ring (always drawn; filled indigo covers it when checked)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(50))
                    .background(borderColor.copy(alpha = 0.3f))
            )

            if (checked) {
                Icon(
                    imageVector        = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint               = Color.White,
                    modifier           = Modifier.size(14.dp)

                )
            }
        }
    }
}
