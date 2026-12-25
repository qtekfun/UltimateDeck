// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.qtekfun.ultimatedeck.ui.card

import com.qtekfun.ultimatedeck.ui.board.ColumnPlace

/** The column of a card, and moving it to another one. */
data class CardColumn(val place: ColumnPlace, val onMove: (column: Int) -> Unit)
