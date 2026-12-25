// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatedeck.ui.board

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.qtekfun.ultimatedeck.R

private val CardGap = 3.dp

/** Keeps the last card clear of the floating button. */
private val AddButtonRoom = 104.dp

/** Which column this is, and the names of all of them. */
data class ColumnPlace(val index: Int, val titles: List<String>)

/**
 * One board column. It reports its own and its cards' bounds to [dragState] so the board can
 * resolve drop targets, and hides the dragged card behind a placeholder.
 */
@Composable
fun BoardColumn(
    column: ColumnUi,
    place: ColumnPlace,
    dragState: BoardDragState,
    callbacks: CardCallbacks,
    sideBySide: Boolean,
    modifier: Modifier = Modifier
) {
    val columnIndex = place.index
    val listState = rememberLazyListState()
    DisposableEffect(columnIndex, listState) {
        dragState.columnListStates[columnIndex] = listState
        onDispose {
            dragState.columnListStates.remove(columnIndex)
            dragState.columnBounds.remove(columnIndex)
        }
    }
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .onGloballyPositioned { dragState.columnBounds[columnIndex] = it.rootBounds() },
        shape = RoundedCornerShape(28.dp),
        // Alone on the screen, a column needs no box of its own.
        color = if (sideBySide) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent
    ) {
        Column {
            if (sideBySide || callbacks.onDeleteColumn != null) {
                ColumnTop(column, callbacks.onDeleteColumn)
            }
            LazyColumn(
                state = listState,
                userScrollEnabled = !dragState.isDragging,
                contentPadding = if (sideBySide) {
                    PaddingValues(start = 8.dp, end = 8.dp, bottom = 12.dp)
                } else {
                    PaddingValues(bottom = AddButtonRoom)
                },
                verticalArrangement = Arrangement.spacedBy(CardGap)
            ) {
                cards(column, place, dragState, callbacks, withNext = !sideBySide)
                if (sideBySide) {
                    item(key = "add") { AddCardRow { callbacks.onAddCard(column.id) } }
                } else if (column.cards.isEmpty()) {
                    item(key = "empty") { EmptyColumn() }
                }
            }
        }
    }
}

private fun LazyListScope.cards(
    column: ColumnUi,
    place: ColumnPlace,
    dragState: BoardDragState,
    callbacks: CardCallbacks,
    withNext: Boolean
) = itemsIndexed(column.cards, key = { _, card -> card.id }) { index, card ->
    val next = place.index + 1
    BoardCard(
        card = card,
        actions = moveActions(card.id, place, callbacks.onMoveToColumn),
        onOpen = { callbacks.onOpen(card.id) },
        dragState = dragState,
        shape = cardShape(index, column.cards.size),
        modifier = Modifier.animateItem(),
        next = place.titles.getOrNull(next)?.takeIf { withNext }?.let { title ->
            NextColumn(title) { callbacks.onMoveToColumn(card.id, next) }
        }
    )
}

@Composable
private fun AddCardRow(onClick: () -> Unit) = TextButton(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
) {
    Icon(Icons.Filled.Add, contentDescription = null)
    Text(stringResource(R.string.card_add))
}

@Composable
private fun EmptyColumn() = Text(
    stringResource(R.string.column_empty),
    textAlign = TextAlign.Center,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp)
)

/** The column header, with a menu to delete it when deleting is turned on in Settings. */
@Composable
private fun ColumnTop(column: ColumnUi, onDelete: ((columnId: Long) -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { ColumnHeader(column.title, column.cards.size) }
        onDelete?.let { delete -> ColumnMenu(column, delete) }
    }
}

@Composable
private fun ColumnMenu(column: ColumnUi, onDelete: (columnId: Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Filled.MoreVert, stringResource(R.string.column_more, column.title))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.column_delete, column.title)) },
                onClick = {
                    open = false
                    onDelete(column.id)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnHeader(title: String, count: Int) {
    val description =
        pluralStringResource(R.plurals.board_column_description, count, title, count)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .clearAndSetSemantics {
                heading()
                contentDescription = description
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 34.dp).padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun BoardCard(
    card: CardUi,
    actions: List<CustomAccessibilityAction>,
    onOpen: () -> Unit,
    dragState: BoardDragState,
    shape: Shape,
    modifier: Modifier = Modifier,
    next: NextColumn? = null
) {
    DisposableEffect(card.id) {
        onDispose { dragState.cardBounds.remove(card.id) }
    }
    val tracked = modifier.onGloballyPositioned { dragState.cardBounds[card.id] = it.rootBounds() }
    if (dragState.dragged?.card?.id == card.id) {
        val height = dragState.dragged?.size?.height ?: 0f
        val heightDp = with(LocalDensity.current) { height.toDp() }
        Box(
            modifier = tracked
                .fillMaxWidth()
                .height(heightDp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), shape)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), shape)
        )
    } else {
        BoardCardItem(
            card = card,
            actions = actions,
            shape = shape,
            next = next,
            onClick = onOpen,
            modifier = tracked
        )
    }
}

@Composable
private fun moveActions(
    cardId: Long,
    place: ColumnPlace,
    onMoveToColumn: (cardId: Long, column: Int) -> Unit
): List<CustomAccessibilityAction> = listOf(place.index - 1, place.index + 1)
    .filter { it in place.titles.indices }
    .map { target ->
        val label = stringResource(R.string.board_action_move_to, place.titles[target])
        CustomAccessibilityAction(label) {
            onMoveToColumn(cardId, target)
            true
        }
    }

private fun LayoutCoordinates.rootBounds(): Rect = Rect(positionInRoot(), size.toSize())
