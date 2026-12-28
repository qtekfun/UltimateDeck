// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatedeck.domain.board.CardPosition
import kotlinx.coroutines.isActive

/** Edge band, as a share of the board width, that triggers horizontal auto-scroll. */
private const val AUTO_SCROLL_EDGE_FRACTION = 0.15f
private val AutoScrollMaxSpeed = 14.dp
private val AutoScrollMinEdge = 48.dp

/** Long press on a card picks it up; [onDrop] gets where it was and where it landed. */
@Composable
internal fun Modifier.cardDrag(
    dragState: BoardDragState,
    columns: State<List<ColumnUi>>,
    onDrop: (from: CardPosition, to: CardPosition) -> Unit
): Modifier {
    val haptics = LocalHapticFeedback.current
    val currentOnDrop by rememberUpdatedState(onDrop)
    return onGloballyPositioned { dragState.boardOrigin = it.positionInRoot() }
        .pointerInput(dragState) {
            detectCardDrag(
                onStart = { position ->
                    dragState.start(position, columns.value).also { started ->
                        if (started) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                },
                onMove = { dragState.moveTo(it, columns.value) },
                onDrop = { dragState.drop()?.let { (from, to) -> currentOnDrop(from, to) } },
                onCancel = dragState::cancel
            )
        }
}

@Composable
internal fun FloatingCard(dragState: BoardDragState) {
    val dpPx = with(LocalDensity.current) { 1.dp.toPx() }
    val dragged = dragState.dragged ?: return
    val width = with(LocalDensity.current) { dragged.size.width.toDp() }
    BoardCardItem(
        card = dragged.card,
        modifier = Modifier
            .width(width)
            .graphicsLayer {
                translationX = dragState.pointer.x - dragged.grabOffset.x
                translationY = dragState.pointer.y - dragged.grabOffset.y
                rotationZ = FLOATING_CARD_TILT
                scaleX = FLOATING_CARD_SCALE
                scaleY = FLOATING_CARD_SCALE
                shadowElevation = FLOATING_CARD_ELEVATION_DP * dpPx
            }
    )
}

private const val FLOATING_CARD_TILT = 2f
private const val FLOATING_CARD_SCALE = 1.04f
private const val FLOATING_CARD_ELEVATION_DP = 12f

/** Scrolls the board and the target column while the dragged card is near an edge. */
@Composable
internal fun AutoScroll(
    dragState: BoardDragState,
    rowState: LazyListState,
    columns: State<List<ColumnUi>>,
    boardWidth: Dp
) {
    val density = LocalDensity.current
    LaunchedEffect(dragState.isDragging) {
        val widthPx = with(density) { boardWidth.toPx() }
        val edge =
            maxOf(widthPx * AUTO_SCROLL_EDGE_FRACTION, with(density) { AutoScrollMinEdge.toPx() })
        val maxSpeed = with(density) { AutoScrollMaxSpeed.toPx() }
        while (isActive && dragState.isDragging) {
            withFrameNanos { }
            val pointer = dragState.pointer
            val horizontal = autoScrollVelocity(pointer.x, 0f, widthPx, edge, maxSpeed)
            if (horizontal != 0f) rowState.scrollBy(horizontal)
            val vertical = dragState.target?.column?.let { column ->
                val bounds = dragState.columnBounds[column] ?: return@let 0f
                val top = bounds.top - dragState.boardOrigin.y
                val bottom = bounds.bottom - dragState.boardOrigin.y
                autoScrollVelocity(pointer.y, top, bottom, edge, maxSpeed).also { speed ->
                    if (speed != 0f) dragState.columnListStates[column]?.scrollBy(speed)
                }
            } ?: 0f
            if (horizontal != 0f || vertical != 0f) dragState.updateTarget(columns.value)
        }
    }
}

/**
 * Long-press-then-drag detector on the whole board. Once the long press fires, events are taken
 * in the Initial pass and consumed so the column lists underneath do not scroll.
 */
private suspend fun PointerInputScope.detectCardDrag(
    onStart: (Offset) -> Boolean,
    onMove: (Offset) -> Unit,
    onDrop: () -> Unit,
    onCancel: () -> Unit
) = awaitEachGesture {
    val down = awaitFirstDown(requireUnconsumed = false)
    val longPress = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
    if (!onStart(longPress.position)) return@awaitEachGesture
    var finished = false
    try {
        while (!finished) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes
                .firstOrNull { it.id == longPress.id }
            when {
                change == null -> onCancel()

                !change.pressed -> {
                    change.consume()
                    onDrop()
                }

                else -> {
                    onMove(change.position)
                    change.consume()
                }
            }
            finished = change == null || !change.pressed
        }
    } finally {
        if (!finished) onCancel()
    }
}
