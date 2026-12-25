package com.example.wordguessing.ui.settings

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.wordguessing.R
import com.example.wordguessing.data.ImportError
import com.example.wordguessing.data.MAX_TEAM_NAME_LENGTH
import com.example.wordguessing.data.MIN_TEAM_NAMES
import com.example.wordguessing.data.NamesImportResult
import com.example.wordguessing.data.NamesMergeResult
import com.example.wordguessing.data.TeamNamesRepository
import com.example.wordguessing.ui.components.ClearableTextField
import com.example.wordguessing.ui.components.ConfirmDialog
import com.example.wordguessing.ui.components.FormDialog
import com.example.wordguessing.ui.components.ImportIcon
import com.example.wordguessing.ui.components.RoundFab
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.components.SelectableCard
import com.example.wordguessing.ui.components.alphabeticalComparator
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalResources

@Composable
fun TeamNamesScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val repository = remember { TeamNamesRepository(context) }
    var names by remember { mutableStateOf(repository.loadNames()) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showImportMenu by remember { mutableStateOf(false) }
    // Names ticked in selection mode.
    var selected by remember { mutableStateOf(emptySet<String>()) }
    // Names waiting for the player to confirm their deletion.
    var pendingDelete by remember { mutableStateOf<List<String>?>(null) }
    // Names read from a chosen file, waiting for the player to confirm.
    var pendingReplace by remember { mutableStateOf<List<String>?>(null) }
    var pendingAppend by remember { mutableStateOf<NamesMergeResult?>(null) }
    val saveError = stringResource(R.string.edit_save_error)
    val errorInvalid = stringResource(R.string.teams_import_error_invalid)
    val errorFew = stringResource(R.string.teams_import_error_few)
    val errorBig = stringResource(R.string.edit_import_error_big)
    val errorUnreadable = stringResource(R.string.edit_import_error_unreadable)
    val importDone = stringResource(R.string.teams_import_done)
    val appendDone = stringResource(R.string.teams_append_done)
    val appendNothingNew = stringResource(R.string.teams_append_nothing_new)
    val shareChooserTitle = stringResource(R.string.teams_share_chooser)
    val shareError = stringResource(R.string.teams_share_error)
    val atMinimum = names.size <= MIN_TEAM_NAMES
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Only names that still exist count as selected.
    val chosen = selected.filter { it in names }.toSet()
    val selecting = chosen.isNotEmpty()
    val canDeleteChosen = names.size - chosen.size >= MIN_TEAM_NAMES

    // Both the system back button and the header's arrow leave selection mode first.
    BackHandler(enabled = selecting) { selected = emptySet() }
    val goBack: () -> Unit = {
        if (selecting) selected = emptySet() else onBackClick()
    }

    /** Saves [updated] and shows it. Returns true if it worked. */
    fun saveNames(updated: List<String>): Boolean {
        return if (repository.saveNames(updated)) {
            names = repository.loadNames()
            true
        } else {
            Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
            false
        }
    }

    /** Adds a new name and closes the pop-up if it worked. */
    fun addName(name: String) {
        if (names.any { it.equals(name, ignoreCase = true) }) return
        if (saveNames(names + name)) showAddDialog = false
    }

    /** Asks for confirmation before deleting. At least 4 names always stay. */
    fun requestDelete(removed: List<String>) {
        if (removed.isEmpty() || names.size - removed.size < MIN_TEAM_NAMES) return
        pendingDelete = removed
    }

    /** Deletes the names and offers to undo it for a while. */
    fun deleteNames(removed: List<String>) {
        if (names.size - removed.size < MIN_TEAM_NAMES) return
        if (!saveNames(names.filter { it !in removed })) return
        selected = emptySet()
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val message = if (removed.size == 1) {
                resources.getString(R.string.teams_name_deleted)
            } else {
                resources.getString(R.string.teams_names_deleted, removed.size)
            }
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = resources.getString(R.string.edit_undo),
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                // Puts the names back without touching anything changed in the meantime.
                val missing = removed.filter { r -> names.none { it.equals(r, ignoreCase = true) } }
                saveNames(names + missing)
            }
        }
    }

    fun showImportError(reason: ImportError) {
        val message = when (reason) {
            ImportError.INVALID -> errorInvalid
            ImportError.TOO_BIG -> errorBig
            ImportError.UNREADABLE -> errorUnreadable
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    // Picker for "replace all".
    val replacePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val result = repository.readNamesFromUri(uri)) {
                is NamesImportResult.Success -> {
                    if (result.names.size < MIN_TEAM_NAMES) {
                        Toast.makeText(context, errorFew, Toast.LENGTH_LONG).show()
                    } else {
                        pendingReplace = result.names
                    }
                }
                is NamesImportResult.Failure -> showImportError(result.reason)
            }
        }
    }

    // Picker for "add to current".
    val appendPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val result = repository.readNamesFromUri(uri)) {
                is NamesImportResult.Success -> {
                    val merge = repository.mergeWithCurrent(result.names)
                    if (merge.hasChanges) {
                        pendingAppend = merge
                    } else {
                        Toast.makeText(context, appendNothingNew, Toast.LENGTH_LONG).show()
                    }
                }
                is NamesImportResult.Failure -> showImportError(result.reason)
            }
        }
    }

    val shareNames: () -> Unit = {
        val file = repository.createShareFile()
        if (file == null) {
            Toast.makeText(context, shareError, Toast.LENGTH_LONG).show()
        } else {
            try {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri("", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(send, shareChooserTitle))
            } catch (e: IllegalArgumentException) {
                Toast.makeText(context, shareError, Toast.LENGTH_LONG).show()
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(context, shareError, Toast.LENGTH_LONG).show()
            }
        }
    }

    val sortedNames = names.sortedWith(alphabeticalComparator())

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // The header stays in place. Its arrow turns into an X while selecting.
            ScreenHeader(
                title = stringResource(R.string.settings_team_names),
                onBackClick = goBack,
                selecting = selecting
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 500.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ---------- Count and hint, or the selection bar ----------
                    if (selecting) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.edit_selected_count, chosen.size),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { selected = names.toSet() }) {
                                Text(stringResource(R.string.common_select_all))
                            }
                            IconButton(
                                onClick = { requestDelete(chosen.toList()) },
                                enabled = canDeleteChosen
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.teams_delete)
                                )
                            }
                        }
                        if (!canDeleteChosen) {
                            Text(
                                text = stringResource(R.string.teams_keep_min),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.teams_count, names.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.teams_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (atMinimum) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.teams_min_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    // ---------- Names ----------
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        // Room at the bottom so the last names aren't hidden by the floating buttons.
                        contentPadding = PaddingValues(bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(sortedNames, key = { it.lowercase() }) { name ->
                            val isSelected = name in chosen
                            SelectableCard(
                                selected = isSelected,
                                onClick = {
                                    if (selecting) {
                                        selected = if (isSelected) chosen - name else chosen + name
                                    } else {
                                        editing = name
                                    }
                                },
                                onLongClick = { selected = chosen + name }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(
                                            start = 16.dp,
                                            // Leaves room for the badge while selecting.
                                            end = if (selecting) 40.dp else 4.dp
                                        )
                                        .heightIn(min = 48.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!selecting) {
                                        IconButton(onClick = { editing = name }) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription =
                                                    stringResource(R.string.teams_edit_title)
                                            )
                                        }
                                        IconButton(
                                            onClick = { requestDelete(listOf(name)) },
                                            enabled = !atMinimum
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription =
                                                    stringResource(R.string.teams_delete)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // The undo bar, just above the floating buttons.
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 88.dp)
                )

                // ---------- Floating buttons: Import, Share, Add ----------
                if (!selecting) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // The menu opens from this button and offers both ways of importing.
                        Box {
                            RoundFab(
                                icon = ImportIcon,
                                contentDescription = stringResource(R.string.teams_import_button),
                                onClick = { showImportMenu = true }
                            )
                            DropdownMenu(
                                expanded = showImportMenu,
                                onDismissRequest = { showImportMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.teams_import)) },
                                    onClick = {
                                        showImportMenu = false
                                        replacePicker.launch(arrayOf("*/*"))
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.teams_append)) },
                                    onClick = {
                                        showImportMenu = false
                                        appendPicker.launch(arrayOf("*/*"))
                                    }
                                )
                            }
                        }
                        RoundFab(
                            icon = Icons.Default.Share,
                            contentDescription = stringResource(R.string.teams_share),
                            onClick = shareNames
                        )
                        RoundFab(
                            icon = Icons.Default.Add,
                            contentDescription = stringResource(R.string.teams_add),
                            onClick = { showAddDialog = true },
                            highlighted = true
                        )
                    }
                }
            }
        }
    }

    // ---------- Dialogs ----------

    if (showAddDialog) {
        AddNameDialog(
            existingNames = names,
            onAdd = { addName(it) },
            onDismiss = { showAddDialog = false }
        )
    }

    editing?.let { original ->
        EditNameDialog(
            original = original,
            otherNames = names.filter { it != original },
            onSave = { changed ->
                if (saveNames(names.map { if (it == original) changed else it })) editing = null
            },
            onDismiss = { editing = null }
        )
    }

    // Deleting always asks first, like with topics.
    pendingDelete?.let { removed ->
        ConfirmDialog(
            title = stringResource(
                if (removed.size == 1) R.string.teams_delete else R.string.teams_delete_many
            ),
            message = if (removed.size == 1) {
                stringResource(R.string.teams_delete_confirm_message, removed.first())
            } else {
                stringResource(R.string.teams_delete_many_confirm_message, removed.size)
            },
            confirmLabel = stringResource(R.string.edit_delete),
            destructive = true,
            onConfirm = {
                pendingDelete = null
                deleteNames(removed)
            },
            onDismiss = { pendingDelete = null }
        )
    }

    pendingReplace?.let { imported ->
        ConfirmDialog(
            title = stringResource(R.string.teams_import_confirm_title),
            message = stringResource(R.string.teams_import_confirm_message, imported.size),
            confirmLabel = stringResource(R.string.teams_import_confirm_button),
            destructive = true,
            onConfirm = {
                val saved = saveNames(imported)
                pendingReplace = null
                if (saved) {
                    selected = emptySet()
                    Toast.makeText(context, importDone, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { pendingReplace = null }
        )
    }

    pendingAppend?.let { merge ->
        ConfirmDialog(
            title = stringResource(R.string.teams_append_confirm_title),
            message = stringResource(R.string.teams_append_confirm_message, merge.added),
            confirmLabel = stringResource(R.string.teams_append_confirm_button),
            onConfirm = {
                val saved = saveNames(merge.names)
                pendingAppend = null
                if (saved) Toast.makeText(context, appendDone, Toast.LENGTH_SHORT).show()
            },
            onDismiss = { pendingAppend = null }
        )
    }
}

/** The pop-up to add a new name. Add stays disabled while the name is empty or already used. */
@Composable
private fun AddNameDialog(
    existingNames: List<String>,
    onAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }
    val trimmed = text.trim()
    val duplicate = trimmed.isNotEmpty() &&
            existingNames.any { it.equals(trimmed, ignoreCase = true) }
    val valid = trimmed.isNotEmpty() && !duplicate
    val focusRequester = remember { FocusRequester() }

    // Opens the keyboard right away.
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    FormDialog(
        title = stringResource(R.string.teams_new_name),
        confirmLabel = stringResource(R.string.teams_add),
        confirmEnabled = valid,
        onConfirm = { onAdd(trimmed) },
        onDismiss = onDismiss
    ) {
        ClearableTextField(
            value = text,
            onValueChange = { text = it.take(MAX_TEAM_NAME_LENGTH) },
            isError = duplicate,
            supportingText = if (duplicate) stringResource(R.string.teams_exists) else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (valid) onAdd(trimmed) }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
        )
    }
}

@Composable
private fun EditNameDialog(
    original: String,
    otherNames: List<String>,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf(original) }
    val trimmed = text.trim()
    // Only OTHER names count, so changing just the capitals of this one is allowed.
    val duplicate = otherNames.any { it.equals(trimmed, ignoreCase = true) }

    FormDialog(
        title = stringResource(R.string.teams_edit_title),
        confirmLabel = stringResource(R.string.common_save),
        confirmEnabled = trimmed.isNotEmpty() && !duplicate,
        onConfirm = { onSave(trimmed) },
        onDismiss = onDismiss
    ) {
        ClearableTextField(
            value = text,
            onValueChange = { text = it.take(MAX_TEAM_NAME_LENGTH) },
            isError = duplicate,
            supportingText = if (duplicate) stringResource(R.string.teams_exists) else null,
            modifier = Modifier.fillMaxWidth()
        )
    }
}