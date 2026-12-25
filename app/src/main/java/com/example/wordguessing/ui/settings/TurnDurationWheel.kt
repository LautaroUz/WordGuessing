package com.example.wordguessing.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs

/** 10 to 60 in steps of 5, then 70 to 150 in steps of 10. */
val TurnDurations: List<Int> = (10..60 step 5).toList() + (70..150 step 10).toList()

private val ItemHeight = 48.dp

/**
 * A vertical number wheel for the turn length. It doesn't loop: it stops at 10 and at 150.
 * The value in the middle (inside the highlighted band) is the selected one.
 */
@Composable
fun TurnDurationWheel(
    seconds: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val values = TurnDurations
    val startIndex = values.indexOf(seconds).takeIf { it >= 0 }
        ?: values.indices.minByOrNull { abs(values[it] - seconds) }
        ?: 0

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val scope = rememberCoroutineScope()
    val currentOnChange by rememberUpdatedState(onChange)
    val currentSeconds by rememberUpdatedState(seconds)

    // The index of the item closest to the middle of the wheel.
    fun centeredIndex(): Int {
        val info = listState.layoutInfo
        val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
        return info.visibleItemsInfo
            .minByOrNull { abs(it.offset + it.size / 2 - center) }
            ?.index ?: startIndex
    }
    val centered by remember { derivedStateOf { centeredIndex() } }

    // When the wheel stops moving, the item in the middle becomes the new value.
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .filter { !it }
            .collect {
                val value = values[centeredIndex()]
                if (value != currentSeconds) currentOnChange(value)
            }
    }

    Box(
        modifier = modifier
            .width(160.dp)
            .height(ItemHeight * 3),
        contentAlignment = Alignment.Center
    ) {
        // Highlight behind the selected value.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ItemHeight)
                .background(
                    MaterialTheme.colorScheme.primaryContainer,
                    RoundedCornerShape(12.dp)
                )
        )
        LazyColumn(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(
                lazyListState = listState,
                snapPosition = SnapPosition.Center
            ),
            // Lets the first and last values reach the middle.
            contentPadding = PaddingValues(vertical = ItemHeight)
        ) {
            itemsIndexed(values) { index, value ->
                val isCentered = index == centered
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ItemHeight)
                        .clickable { scope.launch { listState.animateScrollToItem(index) } },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.settings_seconds, value),
                        style = if (isCentered) MaterialTheme.typography.titleLarge
                        else MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCentered) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}