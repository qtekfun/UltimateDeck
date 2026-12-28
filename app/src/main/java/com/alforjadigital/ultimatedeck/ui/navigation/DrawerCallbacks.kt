// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.navigation

import com.alforjadigital.ultimatedeck.ui.boards.BoardSummary

/** What the side menu can do: open a board, mark the favorite, open the settings. */
data class DrawerCallbacks(
    val onOpenBoard: (BoardSummary) -> Unit,
    val onFavorite: (boardId: Long?) -> Unit,
    val onSettings: () -> Unit,
    val onNewBoard: () -> Unit
)
