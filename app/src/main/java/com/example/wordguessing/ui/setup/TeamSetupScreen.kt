package com.example.wordguessing.ui.setup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.wordguessing.R
import com.example.wordguessing.data.MAX_TEAM_NAME_LENGTH
import com.example.wordguessing.data.TeamNamesRepository
import com.example.wordguessing.ui.components.AppDialog
import com.example.wordguessing.ui.components.AppDialogs
import com.example.wordguessing.ui.components.ClearableTextField
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.components.SecondaryButton
import com.example.wordguessing.ui.components.alphabeticalComparator
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.theme.appColors

private const val MIN_TEAMS = 2
private const val MAX_TEAMS = 4

private fun randomTeamNames(pool: List<String>): ArrayList<String> =
    ArrayList(pool.shuffled().take(MAX_TEAMS))

@Composable
fun TeamSetupScreen(
    onContinueClick: (teamNames: List<String>) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val teamNamesRepository = remember { TeamNamesRepository(context) }
    // The names to choose from: the player's list (or the premade one). Always 4 or more.
    var namePool by remember { mutableStateOf(teamNamesRepository.loadNames()) }
    val saveError = stringResource(R.string.edit_save_error)

    var teamCount by rememberSaveable { mutableIntStateOf(MIN_TEAMS) }
    // Always holds 4 distinct names (ignoring case); we only show the first `teamCount`.
    var names by rememberSaveable { mutableStateOf<List<String>>(randomTeamNames(namePool)) }
    // The team whose card was tapped (list of names), or -1 when that pop-up is closed.
    var pickingIndex by rememberSaveable { mutableIntStateOf(-1) }
    // The team whose pencil was tapped (name editor), or -1 when that pop-up is closed.
    var typingIndex by rememberSaveable { mutableIntStateOf(-1) }
    val visibleNames = names.take(teamCount)

    /** Gives team [index] the name [picked], exactly as written. */
    fun applyName(index: Int, picked: String) {
        val otherIndex = names.indexOfFirst { it.equals(picked, ignoreCase = true) }
        val updated = names.toMutableList()
        if (otherIndex != -1 && otherIndex != index) {
            // Another team had that name: they swap, so the list always keeps 4 distinct names.
            updated[otherIndex] = updated[index]
        }
        updated[index] = picked
        names = ArrayList(updated)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // The header stays in place; only the content below it scrolls.
            ScreenHeader(
                title = stringResource(R.string.setup_title),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.setup_how_many),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (count in MIN_TEAMS..MAX_TEAMS) {
                        FilterChip(
                            selected = teamCount == count,
                            onClick = { teamCount = count },
                            label = {
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.setup_tap_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    visibleNames.forEachIndexed { index, name ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pickingIndex = index }
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 16.dp,
                                    top = 4.dp,
                                    bottom = 4.dp,
                                    end = 4.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.setup_team_label, index + 1),
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.widthIn(min = 72.dp)
                                )
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { typingIndex = index }) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = stringResource(R.string.teams_edit_title)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                SecondaryButton(
                    text = stringResource(R.string.setup_shuffle),
                    onClick = { names = randomTeamNames(namePool) },
                    icon = Icons.Default.Refresh,
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))
            }

            // Pinned at the bottom, so it's always in reach.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PrimaryButton(
                    text = stringResource(R.string.common_continue),
                    onClick = { onContinueClick(visibleNames) },
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                )
            }
        }
    }

    // ---------- Pop-up 1: the list of names ----------
    if (pickingIndex in 0 until teamCount) {
        val index = pickingIndex
        // Names used by the OTHER visible teams, with the number of the team that has them.
        val usedByOthers = visibleNames.withIndex()
            .filter { it.index != index }
            .associate { it.value.lowercase() to it.index + 1 }
        // A one-time custom name in use isn't in the list, so it's added at the top.
        val extras = visibleNames.filter { v -> namePool.none { it.equals(v, ignoreCase = true) } }
        val listedNames = extras + namePool.sortedWith(alphabeticalComparator())

        NamePickerDialog(
            teamNumber = index + 1,
            listedNames = listedNames,
            currentName = names[index],
            usedByOthers = usedByOthers,
            onPick = {
                applyName(index, it)
                pickingIndex = -1
            },
            onDismiss = { pickingIndex = -1 }
        )
    }

    // ---------- Pop-up 2: the name editor ----------
    if (typingIndex in 0 until teamCount) {
        val index = typingIndex
        EditTeamNameDialog(
            currentName = names[index],
            namePool = namePool,
            // Names used by the OTHER visible teams can't be typed.
            takenNames = visibleNames
                .filterIndexed { i, _ -> i != index }
                .map { it.lowercase() }
                .toSet(),
            onChangeOnce = {
                applyName(index, it)
                typingIndex = -1
            },
            onSaveName = { picked ->
                // Adds the name to the player's list, then uses it.
                if (teamNamesRepository.saveNames(namePool + picked)) {
                    namePool = teamNamesRepository.loadNames()
                } else {
                    Toast.makeText(context, saveError, Toast.LENGTH_LONG).show()
                }
                applyName(index, picked)
                typingIndex = -1
            },
            onDismiss = { typingIndex = -1 }
        )
    }
}

/**
 * The list of names. The current team's name is highlighted like a selected topic, and the names
 * other teams are using have their own color and the number of the team. Tapping one of those
 * swaps the two teams' names.
 */
@Composable
private fun NamePickerDialog(
    teamNumber: Int,
    listedNames: List<String>,
    currentName: String,
    usedByOthers: Map<String, Int>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = appColors()

    AppDialog(
        title = stringResource(R.string.setup_dialog_title, teamNumber),
        onDismiss = onDismiss,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listedNames.forEach { name ->
                    val isCurrent = name.equals(currentName, ignoreCase = true)
                    val otherTeam = usedByOthers[name.lowercase()]
                    val background = when {
                        isCurrent -> colors.selectedCard
                        otherTeam != null -> colors.usedByOtherTeam
                        else -> Color.Transparent
                    }
                    val textColor = when {
                        isCurrent -> colors.onSelectedCard
                        otherTeam != null -> colors.onUsedByOtherTeam
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(background)
                            .clickable { onPick(name) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                        if (otherTeam != null) {
                            Text(
                                text = stringResource(R.string.setup_team_label, otherTeam),
                                style = MaterialTheme.typography.labelMedium,
                                color = textColor.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    ) {
        SecondaryButton(
            text = stringResource(R.string.common_cancel),
            onClick = onDismiss,
            height = 48.dp,
            textStyle = MaterialTheme.typography.labelLarge,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * The name editor: an X to close, the label, the text box (with its own clear button) and the
 * two ways of using the name. "Save name" also adds it to the player's list.
 */
@Composable
private fun EditTeamNameDialog(
    currentName: String,
    namePool: List<String>,
    takenNames: Set<String>,
    onChangeOnce: (String) -> Unit,
    onSaveName: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf(currentName) }
    val trimmed = text.trim()
    val taken = trimmed.lowercase() in takenNames
    // A name that's already in the list doesn't need saving.
    val inList = namePool.any { it.equals(trimmed, ignoreCase = true) }
    val valid = trimmed.isNotEmpty() && !taken
    val focusRequester = remember { FocusRequester() }

    // Opens the keyboard right away.
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppDialogs.Shape,
            tonalElevation = AppDialogs.Elevation
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.common_close)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.setup_edit_label),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(8.dp))
                ClearableTextField(
                    value = text,
                    onValueChange = { text = it.take(MAX_TEAM_NAME_LENGTH) },
                    isError = taken,
                    supportingText = if (taken) stringResource(R.string.setup_custom_taken) else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (valid) onChangeOnce(trimmed) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.setup_save_name),
                        onClick = { onSaveName(trimmed) },
                        enabled = valid && !inList,
                        height = 48.dp,
                        textStyle = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryButton(
                        text = stringResource(R.string.setup_change_once),
                        onClick = { onChangeOnce(trimmed) },
                        enabled = valid,
                        height = 48.dp,
                        textStyle = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun TeamSetupScreenPreview() {
    WordGuessingTheme {
        TeamSetupScreen(onContinueClick = {}, onBackClick = {})
    }
}