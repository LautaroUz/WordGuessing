package com.example.wordguessing.ui.turn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.wordguessing.data.Topic
import com.example.wordguessing.game.Team
import com.example.wordguessing.game.TurnInfo
import com.example.wordguessing.ui.components.ExitButton
import com.example.wordguessing.ui.components.LeaveGameDialog
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.theme.TopicColors
import com.example.wordguessing.ui.theme.WordGuessingTheme

@Composable
fun TurnIntroScreen(
    turn: TurnInfo,
    onStartClick: () -> Unit,
    onChangeTopicsClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }
    // The phone's back button and the exit button open the same pop-up.
    BackHandler { showLeaveDialog = true }

    // This screen has its own fixed palette: it doesn't follow the theme.
    val background = TopicColors.background(turn.topic.name)
    val accent = TopicColors.accent(turn.topic.name)

    val topicsLeftText = when (turn.topicsLeft) {
        0 -> stringResource(R.string.intro_last_topic)
        1 -> stringResource(R.string.intro_one_left)
        else -> stringResource(R.string.intro_many_left, turn.topicsLeft)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = background,
        contentColor = TopicColors.text
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    // The top padding leaves room for the exit button.
                    .padding(start = 24.dp, end = 24.dp, top = 72.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.intro_round, turn.round, turn.totalRounds),
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = turn.team.name,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.intro_is_up),
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(40.dp))

                // The topic and its description sit directly on the background, with no box.
                Column(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.intro_your_topic),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = turn.topic.name,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (turn.topic.description.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = turn.topic.description,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text(
                    text = topicsLeftText,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(Modifier.height(32.dp))

                PrimaryButton(
                    text = stringResource(R.string.intro_start),
                    onClick = onStartClick,
                    height = 64.dp,
                    textStyle = MaterialTheme.typography.headlineSmall,
                    containerColor = accent,
                    contentColor = TopicColors.onAccent,
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                )
            }

            // Drawn last, on top of the scrolling content, so it always receives its taps.
            ExitButton(
                onClick = { showLeaveDialog = true },
                contentColor = TopicColors.exitIcon,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            )
        }
    }

    if (showLeaveDialog) {
        LeaveGameDialog(
            onKeepPlaying = { showLeaveDialog = false },
            onChangeTopicsClick = onChangeTopicsClick,
            onMainMenuClick = onMainMenuClick
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun TurnIntroScreenPreview() {
    WordGuessingTheme {
        TurnIntroScreen(
            turn = TurnInfo(
                team = Team("Red Pandas"),
                topic = Topic("ANIMALS", listOf("ELEPHANT"), "Creatures from the wild, farm and sea"),
                topicsLeft = 2,
                round = 1,
                totalRounds = 3
            ),
            onStartClick = {},
            onChangeTopicsClick = {},
            onMainMenuClick = {}
        )
    }
}