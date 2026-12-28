// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp

/** From this width on, the columns stand side by side; below it, one fills the screen. */
private val SideBySideWidth = 600.dp

/** Under this height the header gives its room to the cards. */
private val TallHeight = 480.dp

private val ColumnMinWidth = 260.dp
private val ColumnMaxWidth = 340.dp

/** How a board of a given size shows its columns. */
internal data class BoardLayout(val sideBySide: Boolean, val columnWidth: Dp, val tall: Boolean) {
    companion object {
        val Margin = 16.dp
        val Gap = 12.dp

        /** Side by side, [columns] share the width while they stay comfortable to read. */
        fun of(width: Dp, height: Dp, columns: Int): BoardLayout {
            val room = width - Margin * 2
            val sideBySide = width >= SideBySideWidth
            val share = (room - Gap * (columns - 1).coerceAtLeast(0)) / columns.coerceAtLeast(1)
            return BoardLayout(
                sideBySide = sideBySide,
                columnWidth = if (sideBySide) {
                    share.coerceIn(ColumnMinWidth, ColumnMaxWidth)
                } else {
                    room
                },
                tall = height >= TallHeight
            )
        }
    }
}
