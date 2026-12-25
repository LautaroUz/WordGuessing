package com.example.wordguessing.ui.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.wordguessing.ui.theme.appColors

/**
 * A round floating button with an icon.
 * [highlighted] true: the main action (Add). false: a secondary action (Import, Share).
 * Both take their colors from the theme.
 */
@Composable
fun RoundFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val palette = appColors()
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = if (highlighted) palette.fabMain else palette.fabSecondary,
        contentColor = if (highlighted) palette.onFabMain else palette.onFabSecondary,
        modifier = modifier
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}