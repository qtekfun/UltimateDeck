// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.ui.components.StatusBarIcons
import com.alforjadigital.ultimatedeck.ui.theme.contentColorOn

private val HeaderShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

/**
 * The name of the board on its color, and what is due. [compact] keeps it all on one line, for
 * low screens and for boards with the columns side by side.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BoardHeader(title: String, summary: String?, compact: Boolean, actions: BoardActions) {
    val colors = MaterialTheme.colorScheme
    val container = if (compact) colors.surface else colors.primaryContainer
    val content = if (compact) colors.onSurface else colors.onPrimaryContainer
    StatusBarIcons(dark = contentColorOn(container) == Color.Black)
    Surface(color = container, contentColor = content, shape = HeaderShape) {
        Column {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    navigationIconContentColor = content,
                    titleContentColor = content,
                    actionIconContentColor = content
                ),
                title = { if (compact) CompactTitle(title, summary) },
                navigationIcon = {
                    actions.onMenu?.let { onMenu ->
                        IconButton(onClick = onMenu) {
                            Icon(Icons.Filled.Menu, stringResource(R.string.drawer_menu))
                        }
                    }
                },
                actions = { BoardMenu(actions) }
            )
            if (!compact) LargeTitle(title, summary)
        }
    }
}

@Composable
private fun CompactTitle(title: String, summary: String?) {
    Column {
        // One line: with a large font a long title would otherwise wrap letter by letter.
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
        summary?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1) }
    }
}

@Composable
private fun LargeTitle(title: String, summary: String?) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 18.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
        summary?.let {
            Text(
                it,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun BoardMenu(actions: BoardActions) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(Icons.Filled.MoreVert, stringResource(R.string.board_more))
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        BoardMenuItem(R.string.archived_title) {
            open = false
            actions.onShowArchived()
        }
        BoardMenuItem(R.string.column_add) {
            open = false
            actions.onAddColumn()
        }
        actions.onDeleteBoard?.let { delete ->
            BoardMenuItem(R.string.board_delete) {
                open = false
                delete()
            }
        }
    }
}

@Composable
private fun BoardMenuItem(text: Int, onClick: () -> Unit) =
    DropdownMenuItem(text = { Text(stringResource(text)) }, onClick = onClick)
