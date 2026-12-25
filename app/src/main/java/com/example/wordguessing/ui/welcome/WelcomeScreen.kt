package com.example.wordguessing.ui.welcome

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import com.example.wordguessing.ui.components.AppDialog
import com.example.wordguessing.ui.components.ConfirmDialog
import com.example.wordguessing.ui.components.DangerButton
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.components.SquareButton
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.theme.appColors

@Composable
fun WelcomeScreen(
    onPlayClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHowTo by rememberSaveable { mutableStateOf(false) }
    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    // The phone's back button asks before closing the app, like the Exit button does.
    BackHandler { showExitDialog = true }

    val settingsButton: @Composable () -> Unit = {
        SquareButton(
            onClick = onSettingsClick,
            contentDescription = stringResource(R.string.welcome_settings)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null)
        }
    }
    val helpButton: @Composable () -> Unit = {
        SquareButton(
            onClick = { showHowTo = true },
            contentDescription = stringResource(R.string.welcome_how_to_play)
        ) {
            Text(
                text = "?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }

    val palette = appColors()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = palette.welcomeBackground,
        contentColor = palette.onWelcomeBackground
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // ---------- Center ----------
            // Drawn first, so the corner buttons below sit on top of it and receive their taps.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 32.dp, end = 32.dp, top = 80.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.welcome_title),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.onWelcomeBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.welcome_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onWelcomeBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(48.dp))
                PrimaryButton(
                    text = stringResource(R.string.welcome_play),
                    onClick = onPlayClick,
                    height = 64.dp,
                    textStyle = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                DangerButton(
                    text = stringResource(R.string.welcome_exit),
                    onClick = { showExitDialog = true },
                    height = 44.dp,
                    textStyle = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .widthIn(max = 200.dp)
                        .fillMaxWidth()
                )
            }

            // ---------- Top corners ----------
            // Drawn last, on top of everything else.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                settingsButton()
                helpButton()
            }
        }
    }

    if (showHowTo) {
        AppDialog(
            title = stringResource(R.string.howto_title),
            onDismiss = { showHowTo = false },
            content = {
                Text(
                    text = stringResource(R.string.howto_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        ) {
            PrimaryButton(
                text = stringResource(R.string.howto_close),
                onClick = { showHowTo = false },
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showExitDialog) {
        ConfirmDialog(
            title = stringResource(R.string.welcome_exit_confirm_title),
            message = stringResource(R.string.welcome_exit_confirm_message),
            confirmLabel = stringResource(R.string.welcome_exit),
            destructive = true,
            onConfirm = {
                showExitDialog = false
                onExitClick()
            },
            onDismiss = { showExitDialog = false }
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
private fun WelcomeScreenPreview() {
    WordGuessingTheme {
        WelcomeScreen(
            onPlayClick = {},
            onSettingsClick = {},
            onExitClick = {}
        )
    }
}