package com.example.wordguessing.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.wordguessing.R

/** The look of every dialog in the app. Change the values here to restyle all of them. */
object AppDialogs {
    val Shape = RoundedCornerShape(28.dp)
    val Elevation = 6.dp
    val Padding = 24.dp
}

/**
 * The base of every dialog: a rounded surface with a title, a scrollable content area (optional)
 * and the [actions] at the bottom. Tapping outside, or the phone's back button, calls [onDismiss].
 */
@Composable
fun AppDialog(
    title: String,
    onDismiss: () -> Unit,
    content: (@Composable ColumnScope.() -> Unit)? = null,
    actions: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppDialogs.Shape,
            tonalElevation = AppDialogs.Elevation
        ) {
            Column(modifier = Modifier.padding(AppDialogs.Padding)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall
                )
                if (content != null) {
                    Spacer(Modifier.height(12.dp))
                    // It scrolls, so the dialog still fits on a short screen.
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        content = content
                    )
                }
                Spacer(Modifier.height(20.dp))
                actions()
            }
        }
    }
}

/**
 * A question with two answers: Cancel on the left and the action on the right.
 * [destructive] true paints the action in the danger color, for things that throw data away.
 * [items] is an optional list shown below the message (for example the names being deleted).
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    items: List<String> = emptyList()
) {
    AppDialog(
        title = title,
        onDismiss = onDismiss,
        content = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (items.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                items.forEach { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.common_cancel),
                onClick = onDismiss,
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            if (destructive) {
                DangerButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    height = 48.dp,
                    textStyle = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
            } else {
                PrimaryButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    height = 48.dp,
                    textStyle = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * A dialog with input fields: Cancel on the left and the action on the right, side by side.
 * The action stays disabled while [confirmEnabled] is false.
 */
@Composable
fun FormDialog(
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    AppDialog(
        title = title,
        onDismiss = onDismiss,
        content = content
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.common_cancel),
                onClick = onDismiss,
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                enabled = confirmEnabled,
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
        }
    }
}