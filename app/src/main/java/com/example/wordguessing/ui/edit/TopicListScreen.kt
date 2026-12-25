package com.example.wordguessing.ui.edit

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.wordguessing.R
import com.example.wordguessing.data.ImportError
import com.example.wordguessing.data.ImportResult
import com.example.wordguessing.data.MergeResult
import com.example.wordguessing.data.Topic
import com.example.wordguessing.data.WordRepository
import com.example.wordguessing.ui.components.ClearableTextField
import com.example.wordguessing.ui.components.ConfirmDialog
import com.example.wordguessing.ui.components.ExpandableSearch
import com.example.wordguessing.ui.components.FormDialog
import com.example.wordguessing.ui.components.ImportIcon
import com.example.wordguessing.ui.components.RoundFab
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.components.SelectableCard
import com.example.wordguessing.ui.components.alphabeticalComparator
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalResources

/** A topic just deleted from its word list, so this screen can offer to undo it. */
data class DeletedTopic(val index: Int, val topic: Topic)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TopicListScreen(
    onTopicClick: (index: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    pendingUndo: DeletedTopic? = null,
    onUndoShown: () -> Unit = {}
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val repository = remember { WordRepository(context) }
    var topics by remember { mutableStateOf(repository.loadAllTopics()) }
    var query by rememberSaveable { mutableStateOf("") }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showImportMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    // The topic whose details are being edited, or being deleted, from its card's icons.
    var editingTopicIndex by remember { mutableStateOf<Int?>(null) }
    var deletingTopicIndex by remember { mutableStateOf<Int?>(null) }
    // Positions (in the saved list) of the topics ticked in selection mode.
    var selected by remember { mutableStateOf(emptySet<Int>()) }
    // Topics read from a chosen file, waiting for the player to confirm.
    var pendingReplace by remember { mutableStateOf<List<Topic>?>(null) }
    var pendingAppend by remember { mutableStateOf<MergeResult?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val saveError = stringResource(R.string.edit_save_error)
    val errorInvalid = stringResource(R.string.edit_import_error_invalid)
    val errorBig = stringResource(R.string.edit_import_error_big)
    val errorUnreadable = stringResource(R.string.edit_import_error_unreadable)
    val importDone = stringResource(R.string.edit_import_done)
    val appendDone = stringResource(R.string.edit_append_done)
    val appendNothingNew = stringResource(R.string.edit_append_nothing_new)
    val shareChooserTitle = stringResource(R.string.edit_share_chooser)
    val shareError = stringResource(R.string.edit_share_error)

    // Only positions that still exist count as selected.
    val chosen = selected.filter { it in topics.indices }.toSet()
    val selecting = chosen.isNotEmpty()

    // Both the system back button and the header's arrow leave selection mode first.
    BackHandler(enabled = selecting) { selected = emptySet() }
    val goBack: () -> Unit = {
        if (selecting) selected = emptySet() else onBackClick()
    }

    /** Shows a message with an Undo button for a while. [onUndo] runs if it's pressed. */
    fun offerUndo(message: String, onUndo: () -> Unit) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = resources.getString(R.string.edit_undo),
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) onUndo()
        }
    }

    /** Puts topics back in their old positions, skipping any whose name was taken in the meantime. */
    fun restoreTopics(removed: List<IndexedValue<Topic>>) {
        val restored = topics.toMutableList()
        removed.sortedBy { it.index }.forEach { (index, topic) ->
            if (restored.none { it.name.equals(topic.name, ignoreCase = true) }) {
                restored.add(index.coerceAtMost(restored.size), topic)
            }
        }
        if (repository.saveTopics(restored)) {
            topics = restored
        } else {
            Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
        }
    }

    /** Deletes the topics at [indices] and offers to undo it for a while. */
    fun deleteTopics(indices: Set<Int>) {
        val removed = topics.withIndex().filter { it.index in indices }
        if (removed.isEmpty()) return
        val updated = topics.filterIndexed { i, _ -> i !in indices }
        if (!repository.saveTopics(updated)) {
            Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
            return
        }
        topics = updated
        selected = emptySet()
        offerUndo(
            message = if (removed.size == 1) {
                resources.getString(R.string.edit_topic_deleted)
            } else {
                resources.getString(R.string.edit_topics_deleted, removed.size)
            }
        ) { restoreTopics(removed) }
    }

    // A topic deleted from its word list: offer to undo it here, where the player lands.
    LaunchedEffect(pendingUndo) {
        val deleted = pendingUndo ?: return@LaunchedEffect
        onUndoShown()
        offerUndo(resources.getString(R.string.edit_topic_deleted)) {
            restoreTopics(listOf(IndexedValue(deleted.index, deleted.topic)))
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

    // Picker for "replace topics".
    val replacePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val result = repository.readTopicsFromUri(uri)) {
                is ImportResult.Success -> pendingReplace = result.topics
                is ImportResult.Failure -> showImportError(result.reason)
            }
        }
    }

    // Picker for "add topics".
    val appendPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val result = repository.readTopicsFromUri(uri)) {
                is ImportResult.Success -> {
                    val merge = repository.mergeWithCurrent(result.topics)
                    if (merge.hasChanges) {
                        pendingAppend = merge
                    } else {
                        Toast.makeText(context, appendNothingNew, Toast.LENGTH_LONG).show()
                    }
                }
                is ImportResult.Failure -> showImportError(result.reason)
            }
        }
    }

    val shareTopics: () -> Unit = {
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

    // Keeps each topic's position in the saved list, so the next screen knows which one it is.
    val visible = topics.withIndex()
        .filter { query.isBlank() || it.value.name.contains(query.trim(), ignoreCase = true) }
        .sortedWith(compareBy(alphabeticalComparator()) { it.value.name })

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // The header stays in place. Its arrow cancels the selection first, if there is one.
            ScreenHeader(
                title = stringResource(R.string.settings_section_topics),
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
                    // ---------- Hint, or the selection bar ----------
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
                            TextButton(
                                onClick = { selected = chosen + visible.map { it.index } }
                            ) {
                                Text(stringResource(R.string.common_select_all))
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.edit_delete_topic)
                                )
                            }
                        }
                    } else if (topics.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.edit_select_hint_topics),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    ExpandableSearch(
                        query = query,
                        onQueryChange = { query = it },
                        label = stringResource(R.string.edit_search_topics)
                    )
                    Spacer(Modifier.height(8.dp))

                    // ---------- Topics ----------
                    if (visible.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(
                                    if (topics.isEmpty()) R.string.edit_no_topics
                                    else R.string.edit_no_results
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            // Room at the bottom so the last topics aren't hidden by the buttons.
                            contentPadding = PaddingValues(bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visible, key = { it.index }) { (index, topic) ->
                                val isSelected = index in chosen
                                SelectableCard(
                                    selected = isSelected,
                                    onClick = {
                                        if (selecting) {
                                            selected = if (isSelected) chosen - index else chosen + index
                                        } else {
                                            onTopicClick(index)
                                        }
                                    },
                                    onLongClick = { selected = chosen + index }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = 16.dp,
                                            top = 8.dp,
                                            bottom = 8.dp,
                                            // Leaves room for the badge while selecting.
                                            end = if (selecting) 40.dp else 4.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = topic.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (topic.description.isNotBlank()) {
                                                Text(
                                                    text = topic.description,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            Text(
                                                text = if (topic.words.isEmpty()) {
                                                    stringResource(R.string.edit_topic_empty)
                                                } else {
                                                    stringResource(R.string.topic_word_count, topic.words.size)
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!selecting) {
                                            IconButton(onClick = { editingTopicIndex = index }) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = stringResource(R.string.edit_topic_details)
                                                )
                                            }
                                            IconButton(onClick = { deletingTopicIndex = index }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.edit_delete_topic)
                                                )
                                            }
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
                                contentDescription = stringResource(R.string.topics_import_button),
                                onClick = { showImportMenu = true }
                            )
                            DropdownMenu(
                                expanded = showImportMenu,
                                onDismissRequest = { showImportMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.edit_import)) },
                                    onClick = {
                                        showImportMenu = false
                                        replacePicker.launch(arrayOf("*/*"))
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.edit_append)) },
                                    onClick = {
                                        showImportMenu = false
                                        appendPicker.launch(arrayOf("*/*"))
                                    }
                                )
                            }
                        }
                        RoundFab(
                            icon = Icons.Default.Share,
                            contentDescription = stringResource(R.string.edit_share),
                            onClick = shareTopics
                        )
                        RoundFab(
                            icon = Icons.Default.Add,
                            contentDescription = stringResource(R.string.edit_add_topic),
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
        TopicDetailsDialog(
            title = stringResource(R.string.edit_new_topic_title),
            initialName = "",
            initialDescription = "",
            takenNames = topics.map { it.name.lowercase() }.toSet(),
            onSave = { name, description ->
                val updated = topics + Topic(name = name, words = emptyList(), description = description)
                if (repository.saveTopics(updated)) {
                    topics = updated
                    showAddDialog = false
                    // Straight to the new topic, so words can be added right away.
                    onTopicClick(updated.lastIndex)
                } else {
                    Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
                }
            },
            onDismiss = { showAddDialog = false }
        )
    }

    // Edit icon on a card: the name and description of that topic.
    editingTopicIndex?.let { index ->
        val topic = topics.getOrNull(index)
        if (topic != null) {
            TopicDetailsDialog(
                title = stringResource(R.string.edit_topic_details),
                initialName = topic.name,
                initialDescription = topic.description,
                takenNames = topics
                    .filterIndexed { i, _ -> i != index }
                    .map { it.name.lowercase() }
                    .toSet(),
                onSave = { name, description ->
                    val updated = topics.toMutableList().also {
                        it[index] = topic.copy(name = name, description = description)
                    }
                    if (repository.saveTopics(updated)) {
                        topics = updated
                        editingTopicIndex = null
                    } else {
                        Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
                    }
                },
                onDismiss = { editingTopicIndex = null }
            )
        }
    }

    // Delete icon on a card: always asks first, since the topic's words go with it.
    deletingTopicIndex?.let { index ->
        val topic = topics.getOrNull(index)
        if (topic != null) {
            ConfirmDialog(
                title = stringResource(R.string.edit_delete_topic),
                message = stringResource(
                    R.string.edit_delete_topic_message,
                    topic.name,
                    topic.words.size
                ),
                confirmLabel = stringResource(R.string.edit_delete),
                destructive = true,
                onConfirm = {
                    deletingTopicIndex = null
                    deleteTopics(setOf(index))
                },
                onDismiss = { deletingTopicIndex = null }
            )
        }
    }

    // Trash icon in the selection bar: several topics at once. It lists their names.
    if (showDeleteDialog) {
        val doomed = topics.filterIndexed { i, _ -> i in chosen }
        ConfirmDialog(
            title = stringResource(R.string.edit_delete_topic),
            message = stringResource(
                R.string.edit_delete_topics_message,
                doomed.size,
                doomed.sumOf { it.words.size }
            ),
            items = doomed.map { it.name }.sortedWith(alphabeticalComparator()),
            confirmLabel = stringResource(R.string.edit_delete),
            destructive = true,
            onConfirm = {
                showDeleteDialog = false
                deleteTopics(chosen)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    pendingReplace?.let { imported ->
        ConfirmDialog(
            title = stringResource(R.string.edit_import_confirm_title),
            message = stringResource(
                R.string.edit_import_confirm_message,
                imported.size,
                imported.sumOf { it.words.size }
            ),
            confirmLabel = stringResource(R.string.edit_import_confirm_button),
            destructive = true,
            onConfirm = {
                val saved = repository.saveTopics(imported)
                pendingReplace = null
                if (saved) {
                    topics = repository.loadAllTopics()
                    selected = emptySet()
                    query = ""
                }
                Toast.makeText(
                    context,
                    if (saved) importDone else saveError,
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { pendingReplace = null }
        )
    }

    pendingAppend?.let { merge ->
        ConfirmDialog(
            title = stringResource(R.string.edit_append_confirm_title),
            message = stringResource(
                R.string.edit_append_confirm_message,
                merge.newTopics,
                merge.newWords,
                merge.updatedTopics
            ),
            confirmLabel = stringResource(R.string.edit_append_confirm_button),
            onConfirm = {
                val saved = repository.saveTopics(merge.topics)
                pendingAppend = null
                if (saved) {
                    topics = repository.loadAllTopics()
                    selected = emptySet()
                }
                Toast.makeText(
                    context,
                    if (saved) appendDone else saveError,
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { pendingAppend = null }
        )
    }
}

/**
 * Dialog to create a topic or change its name and description.
 * [takenNames] holds the other topics' names in lower case, to block duplicates.
 */
@Composable
/**
 * Dialog to create a topic or change its name and description.
 * [takenNames] holds the other topics' names in lower case, to block duplicates.
 */
internal fun TopicDetailsDialog(
    title: String,
    initialName: String,
    initialDescription: String,
    takenNames: Set<String>,
    onSave: (name: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var description by rememberSaveable { mutableStateOf(initialDescription) }
    val trimmed = name.trim()
    val taken = trimmed.lowercase() in takenNames

    FormDialog(
        title = title,
        confirmLabel = stringResource(R.string.common_save),
        confirmEnabled = trimmed.isNotEmpty() && !taken,
        onConfirm = { onSave(trimmed.uppercase(), description.trim()) },
        onDismiss = onDismiss
    ) {
        ClearableTextField(
            value = name,
            onValueChange = { name = it },
            label = stringResource(R.string.edit_topic_name),
            isError = taken,
            supportingText = if (taken) stringResource(R.string.edit_topic_exists) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        ClearableTextField(
            value = description,
            onValueChange = { description = it },
            label = stringResource(R.string.edit_topic_description),
            singleLine = false,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}