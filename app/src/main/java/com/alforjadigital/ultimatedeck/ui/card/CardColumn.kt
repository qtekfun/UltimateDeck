// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.card

import com.alforjadigital.ultimatedeck.ui.board.ColumnPlace

/** The column of a card, and moving it to another one. */
data class CardColumn(val place: ColumnPlace, val onMove: (column: Int) -> Unit)
