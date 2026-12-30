// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.boards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.sync.engine.SyncProblem
import com.alforjadigital.ultimatedeck.ui.components.BoardBadge
import com.alforjadigital.ultimatedeck.ui.components.SegmentGap
import com.alforjadigital.ultimatedeck.ui.components.panelColor
import com.alforjadigital.ultimatedeck.ui.components.segmentShape

/** Wider rows leave the name too far from the edge of a tablet to read as a list. */
private val ListMaxWidth = 720.dp

/** "Your boards": the account's boards from Room, so they also show offline (T11). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardListScreen(
    onOpenBoard: (BoardSummary) -> Unit,
    modifier: Modifier = Modifier,
    onMenu: (() -> Unit)? = null,
    viewModel: BoardListViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(stringResource(R.string.boards_title), fontWeight = FontWeight.ExtraBold)
                },
                scrollBehavior = scroll,
                navigationIcon = {
                    onMenu?.let {
                        IconButton(onClick = it) {
                            Icon(Icons.Filled.Menu, stringResource(R.string.drawer_menu))
                        }
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Filled.Refresh, stringResource(R.string.boards_refresh))
                    }
                }
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.syncing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            when {
                state.loading -> Unit
                state.boards.isEmpty() -> EmptyBoards(state)
                else -> Boards(state, onOpenBoard)
            }
        }
    }
}

@Composable
private fun Boards(state: BoardListState, onOpenBoard: (BoardSummary) -> Unit) = LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(SegmentGap),
    horizontalAlignment = Alignment.CenterHorizontally
) {
    state.problem?.let { problem -> item { SyncProblemBanner(problem) } }
    itemsIndexed(state.boards, key = { _, board -> board.id }) { index, board ->
        BoardRow(
            board = board,
            shape = segmentShape(index, state.boards.size),
            onClick = { onOpenBoard(board) },
            modifier = Modifier.widthIn(max = ListMaxWidth).padding(horizontal = 16.dp)
        )
    }
}

/** Scrollable so that the pull gesture also works without boards. */
@Composable
private fun EmptyBoards(state: BoardListState) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.problem?.let { SyncProblemBanner(it) }
        val message = if (state.syncing) R.string.boards_syncing else R.string.boards_empty
        Text(stringResource(message), textAlign = TextAlign.Center)
    }
}

/** Why the last sync failed, above the content. */
@Composable
fun SyncProblemBanner(problem: SyncProblem) {
    val message = when (problem) {
        SyncProblem.OFFLINE -> R.string.sync_problem_offline
        SyncProblem.UNAUTHORIZED -> R.string.remote_error_unauthorized
        SyncProblem.SERVER -> R.string.sync_problem_server
    }
    Text(
        text = stringResource(message),
        color = MaterialTheme.colorScheme.onErrorContainer,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun BoardRow(
    board: BoardSummary,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) = Surface(
    onClick = onClick,
    shape = shape,
    color = panelColor(),
    modifier = modifier.fillMaxWidth()
) {
    Row(
        modifier = Modifier.heightIn(min = 80.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoardBadge(board.title, board.color, 52.dp, style = MaterialTheme.typography.titleLarge)
        Text(board.title, style = MaterialTheme.typography.titleLarge)
    }
}
