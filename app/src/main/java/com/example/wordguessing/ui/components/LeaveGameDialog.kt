package com.example.wordguessing.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R

/**
 * The pop-up for leaving a game in progress, used by the Turn intro and the Pause screen.
 * Keep playing comes first and is the most visible, since a stray tap is the most likely
 * reason it shows. Main menu is last, in the danger color.
 * Tapping outside the pop-up, or the phone's back button, counts as keep playing.
 */
@Composable
fun LeaveGameDialog(
    onKeepPlaying: () -> Unit,
    onChangeTopicsClick: () -> Unit,
    onMainMenuClick: () -> Unit
) {
    AppDialog(
        title = stringResource(R.string.leave_title),
        onDismiss = onKeepPlaying,
        content = {
            Text(
                text = stringResource(R.string.leave_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    ) {
        Column {
            PrimaryButton(
                text = stringResource(R.string.leave_keep_playing),
                onClick = onKeepPlaying,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.leave_change_topics),
                onClick = onChangeTopicsClick,
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            DangerButton(
                text = stringResource(R.string.common_main_menu),
                onClick = onMainMenuClick,
                height = 48.dp,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}