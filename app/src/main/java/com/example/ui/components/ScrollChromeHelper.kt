package com.example.ui.components

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlinx.coroutines.flow.collectLatest

@Composable
fun rememberLazyListScrollChromeConnection(
    listState: LazyListState,
    onChromeVisibleChange: (Boolean) -> Unit,
): NestedScrollConnection {
    val callback by rememberUpdatedState(onChromeVisibleChange)
    var accumulatedDelta by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(
        listState.firstVisibleItemIndex,
        listState.firstVisibleItemScrollOffset,
        listState.isScrollInProgress,
    ) {
        if (!listState.isScrollInProgress &&
            listState.firstVisibleItemIndex == 0 &&
            listState.firstVisibleItemScrollOffset == 0
        ) {
            accumulatedDelta = 0f
            callback(true)
        }
    }

    return remember(listState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val dy = available.y
                if (dy == 0f) return Offset.Zero

                if ((dy < 0f && accumulatedDelta > 0f) || (dy > 0f && accumulatedDelta < 0f)) {
                    accumulatedDelta = 0f
                }
                accumulatedDelta += dy

                if (accumulatedDelta < -32f) {
                    if (listState.canScrollForward) {
                        callback(false)
                    }
                    accumulatedDelta = 0f
                } else if (accumulatedDelta > 28f) {
                    callback(true)
                    accumulatedDelta = 0f
                }
                return Offset.Zero
            }
        }
    }
}

@Composable
fun ObserveDragToHideChrome(
    interactionSource: InteractionSource,
    onDragStart: () -> Unit,
) {
    val callback by rememberUpdatedState(onDragStart)
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collectLatest { interaction ->
            if (interaction is DragInteraction.Start) {
                callback()
            }
        }
    }
}
