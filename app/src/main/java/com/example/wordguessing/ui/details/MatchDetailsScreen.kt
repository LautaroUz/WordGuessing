package com.example.wordguessing.ui.details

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.game.Team
import com.example.wordguessing.game.TurnRecord
import com.example.wordguessing.game.WordEntry
import com.example.wordguessing.game.WordOutcome
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.theme.appColors

@Composable
fun MatchDetailsScreen(
    teams: List<Team>,
    history: List<TurnRecord>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Topics in the order they first appear in the game.
    val topicNames = history.map { it.topicName }.distinct()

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
                title = stringResource(R.string.results_details),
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
                Column(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (history.isEmpty()) {
                        Text(
                            text = stringResource(R.string.details_none),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    // ---------- By team ----------
                    if (history.isNotEmpty()) SectionTitle(stringResource(R.string.details_by_team))
                    teams.forEach { team ->
                        val turns = history.filter { it.teamName == team.name }
                        if (turns.isEmpty()) return@forEach
                        val correct = turns.sumOf { it.correctWords.size }
                        val skipped = turns.sumOf { it.skippedWords.size }
                        val best = turns.maxByOrNull { it.correctWords.size }

                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    text = team.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(R.string.details_team_totals, correct, skipped),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (best != null && best.correctWords.isNotEmpty()) {
                                    Text(
                                        text = stringResource(
                                            R.string.details_best_topic,
                                            best.topicName,
                                            best.correctWords.size
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // ---------- Comparison between teams ----------
                    if (topicNames.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        SectionTitle(stringResource(R.string.details_comparison))
                        Text(
                            text = stringResource(R.string.details_legend),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    buildComparisonRows(teams, history).forEach { turns ->
                        ComparisonRow(turns = turns)
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Groups the turns into comparison rows.
 * - A topic played by 2+ teams becomes one row (those teams side by side).
 * - Topics played by only one team are paired up by play order, one per team, until none are left.
 */
private fun buildComparisonRows(
    teams: List<Team>,
    history: List<TurnRecord>
): List<List<TurnRecord>> {
    fun teamIndex(turn: TurnRecord) = teams.indexOfFirst { it.name == turn.teamName }

    val rows = mutableListOf<List<TurnRecord>>()
    val leftovers = teams.associate { it.name to ArrayDeque<TurnRecord>() }

    history.groupBy { it.topicName }.forEach { (_, turns) ->
        if (turns.map { it.teamName }.distinct().size >= 2) {
            rows.add(turns.sortedBy(::teamIndex))
        } else {
            turns.forEach { leftovers[it.teamName]?.addLast(it) }
        }
    }

    while (leftovers.values.any { it.isNotEmpty() }) {
        val row = leftovers.values.mapNotNull { it.removeFirstOrNull() }
        rows.add(row.sortedBy(::teamIndex))
    }
    return rows
}

/** One card per comparison row, with a column for each team in it. */
@Composable
private fun ComparisonRow(turns: List<TurnRecord>) {
    val topics = turns.map { it.topicName }.distinct()
    val sameTopic = topics.size == 1
    val top = turns.maxOfOrNull { it.correctWords.size } ?: 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = topics.joinToString(" / "),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                turns.forEach { turn ->
                    val isBest = top > 0 && turn.correctWords.size == top
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = (if (isBest) "★ " else "") + turn.teamName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (!sameTopic) {
                            Text(
                                text = turn.topicName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${turn.correctWords.size} ✓",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isBest) FontWeight.Bold else FontWeight.Normal
                        )
                        Spacer(Modifier.height(6.dp))
                        if (turn.entries.isEmpty()) {
                            Text("—", style = MaterialTheme.typography.bodySmall)
                        }
                        turn.entries.forEach { entry -> WordLine(entry) }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordLine(entry: WordEntry) {
    val palette = appColors()
    val correctColor = palette.correctWord
    val skippedColor = palette.skippedWord
    val symbol = when (entry.outcome) {
        WordOutcome.CORRECT -> "✓"
        WordOutcome.SKIPPED -> "✗"
        WordOutcome.UNANSWERED -> "…"
    }
    val color = when (entry.outcome) {
        WordOutcome.CORRECT -> correctColor
        WordOutcome.SKIPPED -> skippedColor
        WordOutcome.UNANSWERED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = entry.word,
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Preview(showBackground = true, widthDp = 400, heightDp = 1000)
@Composable
private fun MatchDetailsScreenPreview() {
    WordGuessingTheme {
        MatchDetailsScreen(
            teams = listOf(Team("Red Pandas", 3), Team("Flying Llamas", 2)),
            history = listOf(
                TurnRecord(
                    1, "Red Pandas", "ANIMALS",
                    listOf("ELEPHANT", "PENGUIN", "GIRAFFE"), listOf("OCTOPUS"),
                    listOf(
                        WordEntry("ELEPHANT", WordOutcome.CORRECT),
                        WordEntry("OCTOPUS", WordOutcome.SKIPPED),
                        WordEntry("PENGUIN", WordOutcome.CORRECT),
                        WordEntry("GIRAFFE", WordOutcome.CORRECT),
                        WordEntry("DOLPHIN", WordOutcome.UNANSWERED)
                    )
                ),
                TurnRecord(
                    1, "Flying Llamas", "ANIMALS",
                    listOf("KANGAROO", "SHARK"), listOf("ZEBRA"),
                    listOf(
                        WordEntry("KANGAROO", WordOutcome.CORRECT),
                        WordEntry("ZEBRA", WordOutcome.SKIPPED),
                        WordEntry("SHARK", WordOutcome.CORRECT)
                    )
                )
            ),
            onBackClick = {}
        )
    }
}