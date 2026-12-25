package com.example.wordguessing.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The pinned top bar of a screen: the back button on the left, the title centered and,
 * optionally, action icons on the right.
 * Put it outside the scrolling part of the screen so it's always visible.
 *
 * [selecting] true turns the back arrow into an X, for screens where the button only cancels
 * a selection instead of leaving the screen.
 *
 * [actionCount] is how many 48 dp icons [actions] can hold. It reserves the same room on both
 * sides, so the title stays centered even when the icons are hidden.
 */
@Composable
fun ScreenHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    actionCount: Int = 0,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val sideSpace = maxOf(AppButtons.SquareSize, 48.dp * actionCount) + 8.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sideSpace)
        )
        BackButton(onClick = onBackClick, asClose = selecting)
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}