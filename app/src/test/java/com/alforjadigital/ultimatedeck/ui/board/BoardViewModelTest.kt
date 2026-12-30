// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import com.alforjadigital.ultimatedeck.data.board.BoardContentRepository
import com.alforjadigital.ultimatedeck.domain.board.BoardColumn
import com.alforjadigital.ultimatedeck.domain.board.CardItem
import com.alforjadigital.ultimatedeck.domain.card.CardActions
import com.alforjadigital.ultimatedeck.sync.engine.SyncEngine
import com.alforjadigital.ultimatedeck.sync.engine.SyncScheduler
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BoardViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val syncing = MutableStateFlow(false)
    private val repository = mockk<BoardContentRepository> {
        every { observeBoard(1) } returns flowOf(emptyList())
    }
    private val engine = mockk<SyncEngine> {
        every { lastOutcome } returns MutableStateFlow(null)
    }
    private val scheduler = mockk<SyncScheduler>(relaxUnitFun = true)

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { scheduler.syncing() } returns syncing
    }

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    private fun card(id: Long) = CardItem(
        id = id,
        title = "Card $id",
        description = "",
        labels = emptyList(),
        assignees = emptyList(),
        dueDate = null,
        attachments = 0,
        checklistDone = 0,
        checklistTotal = 0,
        pendingSync = false
    )

    private val cardActions = mockk<CardActions>(relaxUnitFun = true)

    private fun TestScope.openBoard(): BoardViewModel {
        val viewModel = BoardViewModel(repository, cardActions, engine, scheduler)
        viewModel.open(1)
        runCurrent()
        return viewModel
    }

    @Test
    fun `an automatic sync does not show the indicator`() = runTest(dispatcher) {
        val viewModel = openBoard()

        syncing.value = true
        runCurrent()

        assertFalse(viewModel.state.value.refreshing)
    }

    @Test
    fun `pulling shows the indicator until the sync ends`() = runTest(dispatcher) {
        val viewModel = openBoard()

        viewModel.refresh()
        runCurrent()
        syncing.value = true
        advanceTimeBy(60_000)
        assertTrue(viewModel.state.value.refreshing)

        syncing.value = false
        runCurrent()

        assertFalse(viewModel.state.value.refreshing)
        verify(exactly = 1) { scheduler.requestSync() }
    }

    @Test
    fun `the indicator hides when the sync cannot start`() = runTest(dispatcher) {
        val viewModel = openBoard()

        viewModel.refresh()
        runCurrent()
        assertTrue(viewModel.state.value.refreshing)
        advanceTimeBy(5_001)

        assertFalse(viewModel.state.value.refreshing)
    }

    @Test
    fun `the button of a card moves it on and undo puts it back in its place`() =
        runTest(dispatcher) {
            every { repository.observeBoard(1) } returns flowOf(
                listOf(
                    BoardColumn(10, "To do", listOf(card(1), card(2), card(3))),
                    BoardColumn(20, "Done", listOf(card(4)))
                )
            )
            val viewModel = openBoard()
            val moved = async { viewModel.moved.first() }
            runCurrent()

            viewModel.moveCardToColumn(cardId = 2, column = 1)
            runCurrent()

            assertEquals("Done", moved.await().column)
            assertEquals(listOf(listOf(1L, 3L), listOf(4L, 2L)), viewModel.cardIds())
            coVerify { cardActions.move(2, 20, listOf(4, 2)) }

            viewModel.undoMove(moved.await())
            runCurrent()

            assertEquals(listOf(listOf(1L, 2L, 3L), listOf(4L)), viewModel.cardIds())
            coVerify { cardActions.move(2, 10, listOf(1, 2, 3)) }
        }

    @Test
    fun `a card in the last column has nowhere to go on to`() = runTest(dispatcher) {
        every { repository.observeBoard(1) } returns flowOf(
            listOf(BoardColumn(10, "Done", listOf(card(1))))
        )
        val viewModel = openBoard()

        viewModel.moveCardToColumn(cardId = 1, column = 1)
        runCurrent()

        assertEquals(listOf(listOf(1L)), viewModel.cardIds())
        coVerify(exactly = 0) { cardActions.move(any(), any(), any()) }
    }

    private fun BoardViewModel.cardIds() = state.value.columns.map { it.cards.map(CardUi::id) }
}
