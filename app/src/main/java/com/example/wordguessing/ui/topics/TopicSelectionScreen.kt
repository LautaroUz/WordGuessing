package com.example.wordguessing.ui.topics

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.data.Topic
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.components.RoundButton
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.components.SelectionBadge
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.theme.appColors
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.sp
import com.example.wordguessing.ui.components.AppDialog
import com.example.wordguessing.ui.components.splitsAWord

@Composable
fun TopicSelectionScreen(
    topics: List<Topic>,
    onContinueClick: (selectedTopics: List<Topic>, rounds: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Names of the selected topics. An ArrayList so rememberSaveable can store it.
    var selectedNames by rememberSaveable { mutableStateOf<List<String>>(ArrayList()) }
    // Name of the topic whose details pop-up is open, or null when it's closed.
    var detailsTopicName by rememberSaveable { mutableStateOf<String?>(null) }
    // 0 means "all selected topics". Anything else is the number of rounds chosen by the player.
    var customRounds by rememberSaveable { mutableIntStateOf(0) }
    val selectedCount = selectedNames.size
    val rounds = if (customRounds == 0) selectedCount else minOf(customRounds, selectedCount)
    val selecting = selectedCount > 0

    // With topics selected, back (the header's X or the system button) clears the selection.
    // Without any, it leaves the screen.
    val clearSelection: () -> Unit = {
        selectedNames = ArrayList()
        customRounds = 0
    }
    BackHandler(enabled = selecting) { clearSelection() }
    val goBack: () -> Unit = {
        if (selecting) clearSelection() else onBackClick()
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
            // The header stays in place. Its arrow turns into an X while topics are selected.
            ScreenHeader(
                title = stringResource(R.string.topics_title),
                onBackClick = goBack,
                selecting = selecting
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (topics.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.topics_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { selectedNames = ArrayList(topics.map { it.name }) },
                            enabled = selectedCount < topics.size
                        ) {
                            Text(stringResource(R.string.common_select_all))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (topics.isEmpty()) {
                    Text(
                        text = stringResource(R.string.topics_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(topics, key = { it.name }) { topic ->
                            val selected = topic.name in selectedNames
                            TopicCard(
                                topic = topic,
                                selected = selected,
                                onClick = {
                                    selectedNames = ArrayList(
                                        if (selected) selectedNames - topic.name
                                        else selectedNames + topic.name
                                    )
                                },
                                onLongClick = { detailsTopicName = topic.name }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (selectedCount >= 2) {
                    RoundsStepper(
                        rounds = rounds,
                        max = selectedCount,
                        onChange = { new ->
                            customRounds = if (new >= selectedCount) 0 else new.coerceAtLeast(1)
                        }
                    )
                    Spacer(Modifier.height(16.dp))
                }

                PrimaryButton(
                    text = if (selectedNames.isEmpty()) stringResource(R.string.topics_pick_one)
                    else stringResource(R.string.topics_continue_count, selectedNames.size),
                    onClick = {
                        // Keep the same order as in the JSON file.
                        onContinueClick(topics.filter { it.name in selectedNames }, rounds)
                    },
                    enabled = selectedNames.isNotEmpty(),
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
    // Pop-up with the full name and description of the topic that was held.
    val detailsTopic = topics.firstOrNull { it.name == detailsTopicName }
    if (detailsTopic != null) {
        AppDialog(
            title = detailsTopic.name,
            onDismiss = { detailsTopicName = null },
            content = {
                if (detailsTopic.description.isNotBlank()) {
                    Text(
                        text = detailsTopic.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
        ) {
            PrimaryButton(
                text = stringResource(R.string.common_close),
                onClick = { detailsTopicName = null },
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopicCard(
    topic: Topic,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val hasDescription = topic.description.isNotBlank()
    // The name starts at 20sp and shrinks until it fits in 2 lines without splitting a word.
    var nameSize by remember(topic.name) { mutableStateOf(20.sp) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (selected) colors.selectedCard else colors.topicCard,
                contentColor = if (selected) colors.onSelectedCard else colors.onTopicCard
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    // The top padding keeps the text clear of the check badge.
                    .padding(start = 12.dp, end = 12.dp, top = 28.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = topic.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = nameSize,
                    lineHeight = nameSize * 1.15f,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result ->
                        val tooBig = result.didOverflowHeight ||
                                result.didOverflowWidth ||
                                result.splitsAWord(topic.name)
                        if (tooBig && nameSize > 12.sp) {
                            val smaller = nameSize * 0.9f
                            nameSize = if (smaller < 12.sp) 12.sp else smaller
                        }
                    }
                )
                if (hasDescription) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = topic.description,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.topic_word_count, topic.words.size),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        AnimatedVisibility(
            visible = selected,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            SelectionBadge()
        }
    }
}

@Composable
private fun RoundsStepper(
    rounds: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.rounds_title),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RoundButton(
                text = "−",
                onClick = { onChange(rounds - 1) },
                contentDescription = stringResource(R.string.rounds_fewer),
                enabled = rounds > 1
            )
            Text(
                text = rounds.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            RoundButton(
                text = "+",
                onClick = { onChange(rounds + 1) },
                contentDescription = stringResource(R.string.rounds_more),
                enabled = rounds < max
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (rounds == max) stringResource(R.string.rounds_all)
            else stringResource(R.string.rounds_some, rounds, max),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun TopicSelectionScreenPreview() {
    WordGuessingTheme {
        TopicSelectionScreen(
            topics = listOf(
                Topic("ANIMALS", listOf("ELEPHANT", "PENGUIN"), "Creatures from the wild"),
                Topic("FOOD", listOf("PIZZA", "SUSHI"), "Dishes and snacks"),
                Topic("MOVIES", listOf("TITANIC", "SHREK")),
                Topic("SPORTS", listOf("FOOTBALL", "TENNIS"))
            ),
            onContinueClick = { _, _ -> },
            onBackClick = {}
        )
    }
}