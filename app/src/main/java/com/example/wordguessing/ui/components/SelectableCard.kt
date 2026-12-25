package com.example.wordguessing.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.wordguessing.ui.theme.appColors

/** How far the badge sits from the card's top and right edges. */
private val BadgeInset = 8.dp

/**
 * A card you can tap and long-press. When it's [selected], a small check badge appears over its
 * top right corner. The card's content never moves, selected or not.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()

    Box(modifier = modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLongClick),
            colors = if (selected) {
                CardDefaults.cardColors(
                    containerColor = colors.selectedCard,
                    contentColor = colors.onSelectedCard
                )
            } else {
                CardDefaults.cardColors()
            },
            content = content
        )
        AnimatedVisibility(
            visible = selected,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(BadgeInset),
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            SelectionBadge()
        }
    }
}

/** The round check badge. Also usable on its own, for example on the topic cards of a game. */
@Composable
fun SelectionBadge(modifier: Modifier = Modifier) {
    val colors = appColors()
    Box(
        modifier = modifier
            .size(24.dp)
            .background(colors.selectionBadge, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = colors.onSelectionBadge,
            modifier = Modifier.size(16.dp)
        )
    }
}