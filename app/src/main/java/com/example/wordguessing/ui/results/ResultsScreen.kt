package com.example.wordguessing.ui.results

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.game.Team
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.components.SecondaryButton
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.theme.appColors

@Composable
fun ResultsScreen(
    teams: List<Team>,
    onRematchClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Back always goes to the main menu from here.
    BackHandler { onMainMenuClick() }

    val ranking = teams.sortedByDescending { it.score }
    val topScore = ranking.firstOrNull()?.score
    val winners = ranking.filter { it.score == topScore }

    // How many teams have been revealed so far. Reveal starts from last place.
    var revealed by rememberSaveable { mutableIntStateOf(0) }
    val allRevealed = revealed >= ranking.size

    val headline = when {
        !allRevealed -> stringResource(R.string.results_revealing_title)
        ranking.isEmpty() -> stringResource(R.string.results_game_over)
        winners.size == 1 -> stringResource(R.string.results_winner, winners.first().name)
        else -> stringResource(R.string.results_tie)
    }
    val subtitle = when {
        !allRevealed -> stringResource(R.string.results_revealing_sub)
        winners.size > 1 -> winners.joinToString(" & ") { it.name }
        else -> stringResource(R.string.results_final_scores)
    }
    // The last step reveals 1st and 2nd place together.
    val nextReveal = if (revealed + 1 >= ranking.size - 1) ranking.size else revealed + 1
    val mainButtonLabel = when {
        allRevealed -> stringResource(R.string.results_rematch)
        nextReveal == ranking.size -> stringResource(R.string.results_reveal_top_two)
        else -> stringResource(R.string.results_reveal_next)
    }

    val palette = appColors()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = palette.resultsBackground,
        contentColor = palette.onResultsBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // The ranking scrolls if it doesn't fit.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(32.dp))

                Column(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ranking.forEachIndexed { index, team ->
                        // The last `revealed` slots are visible.
                        val isRevealed = index >= ranking.size - revealed
                        // Teams with the same score share the same position.
                        val position = ranking.indexOfFirst { it.score == team.score } + 1
                        val isWinner = team.score == topScore

                        AnimatedContent(targetState = isRevealed, label = "reveal") { show ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        !show -> palette.rankingHidden
                                        isWinner -> palette.rankingWinner
                                        else -> palette.rankingOther
                                    },
                                    contentColor = when {
                                        !show -> palette.onRankingHidden
                                        isWinner -> palette.onRankingWinner
                                        else -> palette.onRankingOther
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (show) "#$position" else "#?",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.widthIn(min = 48.dp)
                                    )
                                    Text(
                                        text = if (show) team.name else "???",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (show) team.score.toString() else "?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pinned at the bottom: the reveal button stays in the same place for every tap.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryButton(
                    text = mainButtonLabel,
                    onClick = {
                        if (allRevealed) {
                            onRematchClick()
                        } else {
                            revealed = nextReveal
                        }
                    },
                    textStyle = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                )
                if (allRevealed) {
                    SecondaryButton(
                        text = stringResource(R.string.results_details),
                        onClick = onDetailsClick,
                        modifier = Modifier
                            .widthIn(max = 400.dp)
                            .fillMaxWidth()
                    )
                    SecondaryButton(
                        text = stringResource(R.string.common_main_menu),
                        onClick = onMainMenuClick,
                        modifier = Modifier
                            .widthIn(max = 400.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun ResultsScreenPreview() {
    WordGuessingTheme {
        ResultsScreen(
            teams = listOf(
                Team("Red Pandas", 7),
                Team("Flying Llamas", 12),
                Team("Cosmic Tacos", 7)
            ),
            onRematchClick = {},
            onDetailsClick = {},
            onMainMenuClick = {}
        )
    }
}