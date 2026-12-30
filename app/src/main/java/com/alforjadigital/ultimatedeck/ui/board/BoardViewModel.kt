// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatedeck.data.board.BoardContentRepository
import com.alforjadigital.ultimatedeck.domain.board.BoardColumn
import com.alforjadigital.ultimatedeck.domain.board.CardItem
import com.alforjadigital.ultimatedeck.domain.board.CardPosition
import com.alforjadigital.ultimatedeck.domain.card.CardActions
import com.alforjadigital.ultimatedeck.sync.engine.SyncEngine
import com.alforjadigital.ultimatedeck.sync.engine.SyncProblem
import com.alforjadigital.ultimatedeck.sync.engine.SyncScheduler
import com.alforjadigital.ultimatedeck.sync.engine.toProblem
import com.alforjadigital.ultimatedeck.ui.boards.deckColor
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** What the board shows. [loading] is true until Room first answers. */
data class BoardState(
    val loading: Boolean = true,
    val columns: List<ColumnUi> = emptyList(),
    /** A sync asked for by pulling is on its way; automatic syncs are not shown. */
    val refreshing: Boolean = false,
    val problem: SyncProblem? = null
)

/** A card moved without dragging: where it was and the name of the column it went to. */
data class MovedCard(val cardId: Long, val from: CardPosition, val column: String)

/**
 * A board read from Room (T12): it shows offline and updates after each sync. Moving cards only
 * changes the copy on screen until T13 saves the moves; the next update from Room resets them.
 */
private const val START_TIMEOUT_MS = 5_000L

@HiltViewModel
class BoardViewModel @Inject constructor(
    private val repository: BoardContentRepository,
    private val cardActions: CardActions,
    private val engine: SyncEngine,
    private val scheduler: SyncScheduler
) : ViewModel() {
    private val mutableState = MutableStateFlow(BoardState())
    val state: StateFlow<BoardState> = mutableState.asStateFlow()
    private var boardId: Long? = null
    private var observing: Job? = null
    private val refreshing = MutableStateFlow(false)
    private var awaiting: Job? = null

    /** Shows [id]; opening the same board again (e.g. after rotation) keeps the state. */
    fun open(id: Long) {
        if (boardId == id) return
        boardId = id
        observing?.cancel()
        observing = viewModelScope.launch {
            combine(
                repository.observeBoard(id),
                refreshing,
                engine.lastOutcome
            ) { columns, refreshing, outcome ->
                BoardState(false, columns.map { it.toUi() }, refreshing, outcome.toProblem())
            }.collect { mutableState.value = it }
        }
    }

    private val mutableArchived = MutableSharedFlow<Long>(extraBufferCapacity = 1)

    /** Cards just archived, each shown once in the "Undo" snackbar. */
    val archived: SharedFlow<Long> = mutableArchived.asSharedFlow()

    private val mutableMoved = MutableSharedFlow<MovedCard>(extraBufferCapacity = 1)

    /** Cards just moved without dragging, each shown once in the "Undo" snackbar. */
    val moved: SharedFlow<MovedCard> = mutableMoved.asSharedFlow()

    fun createCard(columnId: Long, title: String) {
        val board = boardId ?: return
        viewModelScope.launch { cardActions.create(board, columnId, title) }
    }

    fun archive(cardId: Long) {
        mutableArchived.tryEmit(cardId)
        viewModelScope.launch { cardActions.setArchived(cardId, true) }
    }

    /** Restores the card archived last, from the snackbar. */
    fun undoArchive(cardId: Long) {
        viewModelScope.launch { cardActions.setArchived(cardId, false) }
    }

    fun delete(cardId: Long) {
        viewModelScope.launch { cardActions.delete(cardId) }
    }

    /** Pull-to-refresh: syncs with the server; the board updates when Room changes. */
    fun refresh() {
        awaiting?.cancel()
        awaiting = viewModelScope.launch {
            refreshing.value = true
            scheduler.requestSync()
            val syncing = scheduler.syncing()
            // Without network the sync does not start: the indicator must not stay forever.
            withTimeoutOrNull(START_TIMEOUT_MS) { syncing.first { it } }
                ?.let { syncing.first { running -> !running } }
            refreshing.value = false
        }
    }

    fun card(cardId: Long): CardUi? =
        state.value.columns.flatMap { it.cards }.firstOrNull { it.id == cardId }

    /** A drop on the board: shown at once, then saved and queued for the server. */
    fun moveCard(from: CardPosition, to: CardPosition) {
        val cardId = state.value.columns.getOrNull(from.column)?.cards?.getOrNull(from.index)?.id
        if (from == to || cardId == null) return
        mutableState.update { it.copy(columns = it.columns.withCardMoved(from, to)) }
        state.value.columns.getOrNull(to.column)?.let { column ->
            viewModelScope.launch {
                cardActions.move(cardId, column.id, column.cards.map { it.id })
            }
        }
    }

    /** Puts a card back where it was before moveCardToColumn. */
    fun undoMove(moved: MovedCard) {
        val now = state.value.columns.positionOf(moved.cardId) ?: return
        moveCard(now, moved.from)
    }

    /**
     * Moves a card to the end of another column, from its button or an accessibility action. One
     * press is easy to give by mistake, so it can be undone.
     */
    fun moveCardToColumn(cardId: Long, column: Int) {
        val from = state.value.columns.positionOf(cardId) ?: return
        val title = state.value.columns.getOrNull(column)?.title ?: return
        moveCard(from, CardPosition(column, Int.MAX_VALUE))
        mutableMoved.tryEmit(MovedCard(cardId, from, title))
    }
}

private fun BoardColumn.toUi() = ColumnUi(id, title, cards.map { it.toUi() })

private fun CardItem.toUi(zone: ZoneId = ZoneId.systemDefault()) = CardUi(
    id = id,
    title = title,
    description = description,
    labels = labels.map { LabelUi(it.title, deckColor(it.color)) },
    assignees = assignees,
    dueDate = dueDate?.atZone(zone)?.toLocalDate(),
    attachments = attachments,
    checklistDone = checklistDone,
    checklistTotal = checklistTotal,
    pendingSync = pendingSync
)
