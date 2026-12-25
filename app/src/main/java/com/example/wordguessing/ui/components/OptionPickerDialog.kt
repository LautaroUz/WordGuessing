package com.example.wordguessing.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R

/** One choice in an [OptionPickerDialog]: the value it stands for and the text shown. */
data class PickerOption<T>(val value: T, val label: String)

/**
 * A pop-up with a list of choices (radio buttons).
 * By default, Save applies the highlighted choice and Cancel discards it.
 * With [applyOnSelect] true, tapping a choice applies it and closes the pop-up (no Save).
 * Used for the theme and the language, and ready for any other list of choices.
 */
@Composable
fun <T> OptionPickerDialog(
    title: String,
    options: List<PickerOption<T>>,
    selected: T,
    onSave: (T) -> Unit,
    onDismiss: () -> Unit,
    applyOnSelect: Boolean = false
) {
    var current by remember { mutableStateOf(selected) }

    val rows: @Composable ColumnScope.() -> Unit = {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = option.value == current,
                        onClick = {
                            if (applyOnSelect) onSave(option.value) else current = option.value
                        },
                        role = Role.RadioButton
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option.value == current, onClick = null)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }

    if (applyOnSelect) {
        AppDialog(title = title, onDismiss = onDismiss, content = rows) {
            SecondaryButton(
                text = stringResource(R.string.common_close),
                onClick = onDismiss,
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        FormDialog(
            title = title,
            confirmLabel = stringResource(R.string.common_save),
            onConfirm = { onSave(current) },
            onDismiss = onDismiss,
            content = rows
        )
    }
}