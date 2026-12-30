// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

/** Where the board screen can take the user: the menu, a card, archived cards, a new column. */
data class BoardActions(
    /** Null where the boards are always at hand, in the rail of a tablet. */
    val onMenu: (() -> Unit)?,
    val onOpenCard: (cardId: Long) -> Unit,
    val onShowArchived: () -> Unit,
    val onAddColumn: () -> Unit,
    /** Null unless deleting is turned on in Settings (T15d). */
    val onDeleteBoard: (() -> Unit)? = null,
    val onDeleteColumn: ((columnId: Long) -> Unit)? = null
)
