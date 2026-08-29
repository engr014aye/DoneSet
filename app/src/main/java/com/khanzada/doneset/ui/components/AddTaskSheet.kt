package com.khanzada.doneset.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * ModalBottomSheet for quickly adding a new task.
 *
 * Design choices:
 *  - [BasicTextField] with no decoration (transparent background, no underline)
 *    to achieve the clean iOS-style input aesthetic.
 *  - [FocusRequester] + small delay to auto-focus the field and pop the keyboard
 *    on sheet open — eliminates the extra tap.
 *  - IME Action "Done" triggers save so the user never has to reach for the button.
 *  - Sheet drag handle is visible; background matches the theme surface.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheet(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    fun submit() {
        if (text.isNotBlank()) {
            onSave(text.trim())
            text = ""
            keyboardController?.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest     = onDismiss,
        shape                = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor       = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text  = "New Task",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // ── Transparent / no-underline text input ──────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Placeholder text
                if (text.isEmpty()) {
                    Text(
                        text  = "What do you need to do?",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                    )
                }

                BasicTextField(
                    value           = text,
                    onValueChange   = { text = it },
                    modifier        = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    textStyle       = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush     = SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine      = false,
                    maxLines        = 4,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction      = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submit() }
                    )
                )
            }

            // ── Divider separating input from button ───────────────────────────
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // ── Save button ────────────────────────────────────────────────────
            Button(
                onClick          = { submit() },
                enabled          = text.isNotBlank(),
                modifier         = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape            = RoundedCornerShape(16.dp),
                colors           = ButtonDefaults.buttonColors(
                    containerColor         = MaterialTheme.colorScheme.primary,
                    contentColor           = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    disabledContentColor   = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text  = "Save Task",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    // Auto-focus the text field shortly after the sheet animates in
    LaunchedEffect(Unit) {
        delay(150L)
        focusRequester.requestFocus()
    }
}
