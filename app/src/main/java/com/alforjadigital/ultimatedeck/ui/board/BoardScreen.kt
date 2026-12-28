// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.domain.board.CardPosition
import com.alforjadigital.ultimatedeck.ui.boards.SyncProblemBanner
import com.alforjadigital.ultimatedeck.ui.theme.BoardTheme
import java.time.LocalDate
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Board view (T02) showing a real board loaded online (T06 preview): moves only change the copy
 * in memory until sync arrives (T09, T13).
 */
@Composable
fun BoardScreen(
    title: String,
    viewModel: BoardViewModel,
    actions: BoardActions,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) = BoardTheme(color) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val rowState = rememberLazyListState()
    var addingTo by rememberSaveable { mutableStateOf<Long?>(null) }
    val snackbar = remember { SnackbarHostState() }
    ArchivedSnackbar(viewModel, snackbar)
    MovedSnackbar(viewModel, snackbar)
    addingTo?.let { columnId ->
        AddCardDialog(
            onCreate = {
                viewModel.createCard(columnId, it)
                addingTo = null
            },
            onDismiss = { addingTo = null }
        )
    }
    BoxWithConstraints(modifier) {
        val layout = BoardLayout.of(maxWidth, maxHeight, state.columns.size)
        val pane = BoardPane(layout, rowState)
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                BoardHeader(
                    title = title,
                    summary = summaryLine(state.columns.dueCount(LocalDate.now())),
                    compact = layout.sideBySide || !layout.tall,
                    actions = actions
                )
            },
            floatingActionButton = {
                if (!layout.sideBySide && state.columns.isNotEmpty()) {
                    AddCardButton { addingTo = state.columns[pane.current(state.columns)].id }
                }
            }
        ) { padding ->
            BoardContent(
                state = state,
                pane = pane,
                viewModel = viewModel,
                actions = actions,
                onAddCard = { addingTo = it },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

/** How the board is laid out and how far its row of columns is scrolled. */
private data class BoardPane(val layout: BoardLayout, val row: LazyListState) {
    /** The column that fills most of the screen when only one fits. */
    fun current(columns: List<ColumnUi>): Int {
        val width = row.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0
        val next = if (row.firstVisibleItemScrollOffset > width / 2) 1 else 0
        return (row.firstVisibleItemIndex + next).coerceIn(0, columns.lastIndex)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BoardContent(
    state: BoardState,
    pane: BoardPane,
    viewModel: BoardViewModel,
    actions: BoardActions,
    onAddCard: (columnId: Long) -> Unit,
    modifier: Modifier = Modifier
) = PullToRefreshBox(
    isRefreshing = state.refreshing,
    onRefresh = viewModel::refresh,
    modifier = modifier.fillMaxSize()
) {
    Column(Modifier.fillMaxSize()) {
        state.problem?.let { SyncProblemBanner(it) }
        when {
            state.loading -> Unit

            state.columns.isEmpty() -> EmptyBoard(actions.onAddColumn)

            else -> Board(
                columns = state.columns,
                pane = pane,
                onAddColumn = actions.onAddColumn,
                onMove = viewModel::moveCard,
                callbacks = CardCallbacks(
                    onMoveToColumn = viewModel::moveCardToColumn,
                    onOpen = actions.onOpenCard,
                    onAddCard = onAddCard,
                    onDeleteColumn = actions.onDeleteColumn
                )
            )
        }
    }
}

@Composable
private fun EmptyBoard(onAddColumn: () -> Unit) = Box(
    // Scrollable so that the pull gesture also works on an empty board.
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    contentAlignment = Alignment.Center
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.board_empty), textAlign = TextAlign.Center)
        AddColumnButton(onAddColumn)
    }
}

@Composable
private fun AddCardButton(onClick: () -> Unit) = ExtendedFloatingActionButton(
    onClick = onClick,
    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
    text = { Text(stringResource(R.string.card_add)) },
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary
)

/** "Moved to Done · Undo" after moving a card without dragging it. */
@Composable
private fun MovedSnackbar(viewModel: BoardViewModel, snackbar: SnackbarHostState) {
    val resources = LocalResources.current
    val undo = stringResource(R.string.card_undo)
    LaunchedEffect(viewModel) {
        viewModel.moved.collectLatest { moved ->
            val message = resources.getString(R.string.card_moved, moved.column)
            val result = snackbar.showSnackbar(message, undo, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.undoMove(moved)
        }
    }
}

/** "Card archived · Undo" after each archive. */
@Composable
private fun ArchivedSnackbar(viewModel: BoardViewModel, snackbar: SnackbarHostState) {
    val message = stringResource(R.string.card_archived)
    val undo = stringResource(R.string.card_undo)
    LaunchedEffect(viewModel) {
        viewModel.archived.collect { cardId ->
            val result = snackbar.showSnackbar(message, undo, duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) viewModel.undoArchive(cardId)
        }
    }
}

@Composable
private fun Board(
    columns: List<ColumnUi>,
    pane: BoardPane,
    onAddColumn: () -> Unit,
    onMove: (from: CardPosition, to: CardPosition) -> Unit,
    callbacks: CardCallbacks,
    modifier: Modifier = Modifier
) {
    val (layout, rowState) = pane
    val dragState = remember { BoardDragState() }
    val currentColumns = rememberUpdatedState(columns)
    val scope = rememberCoroutineScope()

    val currentColumn by remember(pane, columns.size) {
        derivedStateOf { pane.current(columns) }
    }
    if (!layout.sideBySide) {
        ColumnTabs(
            columns = columns,
            current = currentColumn,
            onSelect = { scope.launch { rowState.animateScrollToItem(it) } },
            modifier = Modifier.padding(top = 12.dp)
        )
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .cardDrag(dragState, currentColumns) { from, to ->
                onMove(from, to)
                scope.launch { rowState.animateScrollToItem(to.column) }
            }
    ) {
        AutoScroll(dragState, rowState, currentColumns, maxWidth)
        LazyRow(
            state = rowState,
            flingBehavior = rememberSnapFlingBehavior(rowState, SnapPosition.Start),
            userScrollEnabled = !dragState.isDragging,
            contentPadding = PaddingValues(BoardLayout.Margin, 12.dp, BoardLayout.Margin, 8.dp),
            horizontalArrangement = Arrangement.spacedBy(BoardLayout.Gap)
        ) {
            itemsIndexed(dragState.preview(columns), key = { _, column ->
                column.id
            }) { index, column ->
                BoardColumn(
                    column = column,
                    place = ColumnPlace(index, columns.map { it.title }),
                    dragState = dragState,
                    callbacks = callbacks,
                    sideBySide = layout.sideBySide,
                    modifier = Modifier.width(layout.columnWidth)
                )
            }
            if (layout.sideBySide) {
                item(key = "add-column") { AddColumnButton(onAddColumn) }
            }
        }
        FloatingCard(dragState)
    }
}

@Composable
private fun AddColumnButton(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.padding(top = 8.dp)) {
        Icon(Icons.Filled.Add, contentDescription = null)
        Text(stringResource(R.string.column_add), Modifier.padding(start = 8.dp))
    }
}
