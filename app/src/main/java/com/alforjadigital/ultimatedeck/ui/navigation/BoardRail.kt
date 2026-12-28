// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.ui.boards.BoardSummary
import com.alforjadigital.ultimatedeck.ui.components.BoardBadge

private val RailMinWidth = 840.dp
private val RailMinHeight = 480.dp

/** Whether there is room for the boards beside the content. */
internal fun fitsRail(width: Dp, height: Dp): Boolean =
    width >= RailMinWidth && height >= RailMinHeight

/** [content] with the [rail] beside it where it fits and is [allowed]; it is told whether it is. */
@Composable
internal fun WithRail(
    allowed: Boolean,
    rail: @Composable () -> Unit,
    content: @Composable (rail: Boolean) -> Unit
) = BoxWithConstraints {
    val shown = allowed && fitsRail(maxWidth, maxHeight)
    val taken = if (shown) {
        NavigationRailDefaults.windowInsets.only(WindowInsetsSides.Start)
    } else {
        WindowInsets()
    }
    Row {
        if (shown) rail()
        Box(Modifier.weight(1f).consumeWindowInsets(taken)) { content(shown) }
    }
}

/** The boards always at hand on a tablet; [onMenu] opens the full menu, with the favorites. */
@Composable
internal fun BoardRail(
    boards: List<BoardSummary>,
    currentBoardId: Long?,
    callbacks: DrawerCallbacks,
    onMenu: () -> Unit
) = NavigationRail(
    header = {
        IconButton(onClick = onMenu) {
            Icon(Icons.Filled.Menu, stringResource(R.string.drawer_menu))
        }
    }
) {
    Column(
        Modifier.weight(1f).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        boards.forEach { board ->
            NavigationRailItem(
                selected = board.id == currentBoardId,
                onClick = { callbacks.onOpenBoard(board) },
                icon = { BoardBadge(board.title, board.color, 28.dp) },
                label = { RailLabel(board.title) }
            )
        }
        RailAction(Icons.Filled.Add, R.string.board_new_title, callbacks.onNewBoard)
    }
    RailAction(Icons.Filled.Settings, R.string.settings_title, callbacks.onSettings)
}

@Composable
private fun RailAction(icon: ImageVector, label: Int, onClick: () -> Unit) = NavigationRailItem(
    selected = false,
    onClick = onClick,
    icon = { Icon(icon, contentDescription = null) },
    label = { RailLabel(stringResource(label)) }
)

@Composable
private fun RailLabel(text: String) =
    Text(text, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
