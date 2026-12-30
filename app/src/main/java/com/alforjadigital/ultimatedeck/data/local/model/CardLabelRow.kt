// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.data.local.model

/** A label of a card, as shown on the board. */
data class CardLabelRow(val cardId: Long, val labelId: Long, val title: String, val color: String)
