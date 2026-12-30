// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

/** Which column this is, and the names of all of them. */
data class ColumnPlace(val index: Int, val titles: List<String>)

/** The column a card is in, or null when it is not on the board. */
internal fun List<ColumnUi>.placeOf(cardId: Long): ColumnPlace? =
    indexOfFirst { column -> column.cards.any { it.id == cardId } }.takeIf { it >= 0 }
        ?.let { index -> ColumnPlace(index, map { it.title }) }
