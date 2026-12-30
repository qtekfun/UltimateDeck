// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.domain.card.DueState
import com.alforjadigital.ultimatedeck.domain.card.dueState
import java.time.LocalDate

/** How many cards are overdue and due today. */
internal data class DueCount(val overdue: Int, val today: Int)

internal fun List<ColumnUi>.dueCount(today: LocalDate): DueCount {
    val states = flatMap { it.cards }.mapNotNull { it.dueDate }.map { dueState(it, today) }
    return DueCount(states.count { it == DueState.OVERDUE }, states.count { it == DueState.TODAY })
}

/** What needs attention on the board, or null when nothing does. */
@Composable
internal fun summaryLine(count: DueCount): String? = buildList {
    if (count.overdue > 0) {
        add(pluralStringResource(R.plurals.board_overdue, count.overdue, count.overdue))
    }
    if (count.today > 0) add(pluralStringResource(R.plurals.board_today, count.today, count.today))
}.takeIf { it.isNotEmpty() }?.joinToString()
