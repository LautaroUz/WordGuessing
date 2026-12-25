package com.example.wordguessing.ui.edit

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.data.Topic
import com.example.wordguessing.data.WordRepository
import com.example.wordguessing.ui.components.ClearableTextField
import com.example.wordguessing.ui.components.ConfirmDialog
import com.example.wordguessing.ui.components.ExpandableSearch
import com.example.wordguessing.ui.components.FormDialog
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.components.SelectableCard
import com.example.wordguessing.ui.components.alphabeticalComparator
import com.example.wordguessing.ui.theme.appColors
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalResources
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WordListScreen(
    topicIndex: Int,
    onBackClick: () -> Unit,
    onTopicDeleted: (index: Int, topic: Topic) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val repository = remember { WordRepository(context) }
    var topics by remember { mutableStateOf(repository.loadAllTopics()) }
    var query by rememberSaveable { mutableStateOf("") }
    var newWord by rememberSaveable { mutableStateOf("") }
    var duplicate by remember { mutableStateOf(false) }
    var editingWord by rememberSaveable { mutableStateOf<String?>(null) }
    var showDetails by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var showDescription by rememberSaveable { mutableStateOf(true) }
    // Words ticked in selection mode.
    var selected by remember { mutableStateOf(emptySet<String>()) }
    // Words waiting for the player to confirm their deletion (only when deleting several).
    var pendingDeleteWords by remember { mutableStateOf<List<String>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveError = stringResource(R.string.edit_save_error)

    // Back leaves selection mode before leaving the screen.
    BackHandler(enabled = selected.isNotEmpty()) { selected = emptySet() }

    val topic = topics.getOrNull(topicIndex)
    if (topic == null) {
        // The topic doesn't exist (anymore): go back.
        LaunchedEffect(Unit) { onBackClick() }
        return
    }

    // Only words that still exist count as selected.
    val chosen = selected.filter { it in topic.words }.toSet()
    val selecting = chosen.isNotEmpty()
    val goBack: () -> Unit = {
        if (selecting) selected = emptySet() else onBackClick()
    }

    /** Saves [newTopic] in place of the current one. Returns true if it worked. */
    fun saveTopic(newTopic: Topic): Boolean {
        val updated = topics.toMutableList().also { it[topicIndex] = newTopic }
        return if (repository.saveTopics(updated)) {
            topics = updated
            true
        } else {
            Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
            false
        }
    }

    fun addWord() {
        val word = newWord.trim().uppercase()
        if (word.isEmpty()) return
        if (topic.words.any { it == word }) {
            duplicate = true
            return
        }
        if (saveTopic(topic.copy(words = topic.words + word))) {
            newWord = ""
            duplicate = false
        }
    }

    /** Deletes the words right away and offers to undo it for a while. */
    fun deleteWords(removed: List<String>) {
        if (removed.isEmpty()) return
        val keep = topic.words.filter { it !in removed }
        if (!saveTopic(topic.copy(words = keep))) return
        selected = emptySet()
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val message = if (removed.size == 1) {
                resources.getString(R.string.edit_word_deleted)
            } else {
                resources.getString(R.string.edit_words_deleted, removed.size)
            }
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = resources.getString(R.string.edit_undo),
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                // Puts the words back without touching anything changed in the meantime.
                val current = topics.getOrNull(topicIndex) ?: return@launch
                saveTopic(current.copy(words = (current.words + removed).distinct()))
            }
        }
    }

    val shownWords = topic.words
        .filter { query.isBlank() || it.contains(query.trim(), ignoreCase = true) }
        .sortedWith(alphabeticalComparator())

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
            // The edit and delete icons hide while selecting, so a stray tap can't hit them.
            ScreenHeader(
                title = topic.name,
                onBackClick = goBack,
                selecting = selecting,
                actionCount = 2,
                actions = {
                    if (!selecting) {
                        IconButton(onClick = { showDetails = true }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = stringResource(R.string.edit_topic_details)
                            )
                        }
                        IconButton(onClick = { showDelete = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.edit_delete_topic)
                            )
                        }
                    }
                }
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
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ---------- Description and count, or the selection bar ----------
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
                            TextButton(onClick = { selected = chosen + shownWords }) {
                                Text(stringResource(R.string.common_select_all))
                            }
                            IconButton(onClick = { pendingDeleteWords = chosen.toList() }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.edit_delete_word)
                                )
                            }
                        }
                    } else {
                        if (topic.description.isNotBlank()) {
                            val toggleColor = appColors().descriptionToggle
                            Row(
                                modifier = Modifier
                                    .clickable { showDescription = !showDescription }
                                    .heightIn(min = 40.dp)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.edit_description_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = toggleColor
                                )
                                Icon(
                                    imageVector = if (showDescription) Icons.Default.KeyboardArrowUp
                                    else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = toggleColor
                                )
                            }
                            AnimatedVisibility(visible = showDescription) {
                                Text(
                                    text = topic.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.topic_word_count, topic.words.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (topic.words.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.edit_select_hint_words),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    ExpandableSearch(
                        query = query,
                        onQueryChange = { query = it },
                        label = stringResource(R.string.edit_search_words)
                    )
                    Spacer(Modifier.height(8.dp))

                    // ---------- Words ----------
                    if (shownWords.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(
                                    if (topic.words.isEmpty()) R.string.edit_no_words
                                    else R.string.edit_no_results
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(shownWords, key = { it }) { word ->
                                val isSelected = word in chosen
                                SelectableCard(
                                    selected = isSelected,
                                    onClick = {
                                        if (selecting) {
                                            selected = if (isSelected) chosen - word else chosen + word
                                        } else {
                                            editingWord = word
                                        }
                                    },
                                    onLongClick = { selected = chosen + word }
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
                                            text = word,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (!selecting) {
                                            IconButton(onClick = { deleteWords(listOf(word)) }) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.edit_delete_word)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // The undo bar. It takes no space while there's nothing to show.
                    SnackbarHost(hostState = snackbarHostState)

                    // ---------- Add a word ----------
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        ClearableTextField(
                            value = newWord,
                            onValueChange = {
                                newWord = it
                                duplicate = false
                            },
                            label = stringResource(R.string.edit_new_word),
                            isError = duplicate,
                            supportingText = if (duplicate) stringResource(R.string.edit_word_exists) else null,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { addWord() }),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        PrimaryButton(
                            text = stringResource(R.string.edit_add_word),
                            onClick = { addWord() },
                            enabled = newWord.isNotBlank(),
                            height = 48.dp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }

    // ---------- Dialogs ----------

    editingWord?.let { original ->
        EditWordDialog(
            original = original,
            otherWords = topic.words.filter { it != original },
            onSave = { changed ->
                val replaced = topic.words.map { if (it == original) changed else it }
                if (saveTopic(topic.copy(words = replaced))) editingWord = null
            },
            onDismiss = { editingWord = null }
        )
    }

    if (showDetails) {
        TopicDetailsDialog(
            title = stringResource(R.string.edit_topic_details),
            initialName = topic.name,
            initialDescription = topic.description,
            takenNames = topics
                .filterIndexed { i, _ -> i != topicIndex }
                .map { it.name.lowercase() }
                .toSet(),
            onSave = { name, description ->
                if (saveTopic(topic.copy(name = name, description = description))) {
                    showDetails = false
                }
            },
            onDismiss = { showDetails = false }
        )
    }

    if (showDelete) {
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
                val updated = topics.filterIndexed { i, _ -> i != topicIndex }
                showDelete = false
                if (repository.saveTopics(updated)) {
                    // The topic list shows the Undo bar.
                    onTopicDeleted(topicIndex, topic)
                } else {
                    Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
                }
            },
            onDismiss = { showDelete = false }
        )
    }

    pendingDeleteWords?.let { removed ->
        ConfirmDialog(
            title = stringResource(R.string.edit_delete_words),
            message = stringResource(R.string.edit_delete_words_message, removed.size),
            confirmLabel = stringResource(R.string.edit_delete),
            destructive = true,
            onConfirm = {
                pendingDeleteWords = null
                deleteWords(removed)
            },
            onDismiss = { pendingDeleteWords = null }
        )
    }
}

@Composable
private fun EditWordDialog(
    original: String,
    otherWords: List<String>,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf(original) }
    val result = text.trim().uppercase()
    val duplicate = otherWords.any { it == result }

    FormDialog(
        title = stringResource(R.string.edit_edit_word),
        confirmLabel = stringResource(R.string.common_save),
        confirmEnabled = result.isNotEmpty() && !duplicate,
        onConfirm = { onSave(result) },
        onDismiss = onDismiss
    ) {
        ClearableTextField(
            value = text,
            onValueChange = { text = it },
            isError = duplicate,
            supportingText = if (duplicate) stringResource(R.string.edit_word_exists) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.fillMaxWidth()
        )
    }
}