// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BoardLayoutTest {
    @Test
    fun `a phone shows one column at full width`() {
        val layout = BoardLayout.of(width = 400.dp, height = 850.dp, columns = 4)

        assertFalse(layout.sideBySide)
        assertTrue(layout.tall)
        assertEquals(368.dp, layout.columnWidth)
    }

    @Test
    fun `a tablet shares its width between the columns`() {
        val layout = BoardLayout.of(width = 1280.dp, height = 800.dp, columns = 4)

        assertTrue(layout.sideBySide)
        assertEquals(303.dp, layout.columnWidth)
    }

    @Test
    fun `columns side by side are never too narrow nor too wide`() {
        assertEquals(260.dp, BoardLayout.of(1280.dp, 800.dp, columns = 9).columnWidth)
        assertEquals(340.dp, BoardLayout.of(1280.dp, 800.dp, columns = 1).columnWidth)
        assertEquals(340.dp, BoardLayout.of(1280.dp, 800.dp, columns = 0).columnWidth)
    }

    @Test
    fun `a phone on its side is not tall`() {
        assertFalse(BoardLayout.of(width = 850.dp, height = 400.dp, columns = 3).tall)
    }

    @Test
    fun `finds the column of a card among all of them`() {
        val columns = listOf(
            ColumnUi(1, "To do", emptyList()),
            ColumnUi(2, "Done", listOf(CardUi(id = 7, title = "Card")))
        )

        assertEquals(ColumnPlace(1, listOf("To do", "Done")), columns.placeOf(7))
        assertNull(columns.placeOf(8))
    }

    @Test
    fun `counts what is overdue and due today in every column`() {
        val today = LocalDate.parse("2026-10-09")
        fun card(id: Long, due: LocalDate?) = CardUi(id = id, title = "$id", dueDate = due)
        val columns = listOf(
            ColumnUi(1, "To do", listOf(card(1, today.minusDays(4)), card(2, null))),
            ColumnUi(2, "Doing", listOf(card(3, today), card(4, today), card(5, today.plusDays(1))))
        )

        assertEquals(DueCount(overdue = 1, today = 2), columns.dueCount(today))
    }
}
