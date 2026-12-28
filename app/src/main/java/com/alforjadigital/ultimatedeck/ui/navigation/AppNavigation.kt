// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.only
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.data.local.entity.AccountEntity
import com.alforjadigital.ultimatedeck.notify.CardLink
import com.alforjadigital.ultimatedeck.ui.board.BoardActions
import com.alforjadigital.ultimatedeck.ui.board.BoardScreen
import com.alforjadigital.ultimatedeck.ui.board.BoardViewModel
import com.alforjadigital.ultimatedeck.ui.board.NameDialog
import com.alforjadigital.ultimatedeck.ui.board.placeOf
import com.alforjadigital.ultimatedeck.ui.boards.BoardListScreen
import com.alforjadigital.ultimatedeck.ui.boards.BoardListViewModel
import com.alforjadigital.ultimatedeck.ui.boards.BoardSummary
import com.alforjadigital.ultimatedeck.ui.card.ArchivedCardsScreen
import com.alforjadigital.ultimatedeck.ui.card.CardColumn
import com.alforjadigital.ultimatedeck.ui.card.CardDetailScreen
import com.alforjadigital.ultimatedeck.ui.localnet.LocalNetwork
import com.alforjadigital.ultimatedeck.ui.localnet.LocalNetworkAccess
import com.alforjadigital.ultimatedeck.ui.login.LoginScreen
import com.alforjadigital.ultimatedeck.ui.login.LoginViewModel
import com.alforjadigital.ultimatedeck.ui.navigation.AppDrawer
import com.alforjadigital.ultimatedeck.ui.navigation.DrawerCallbacks
import com.alforjadigital.ultimatedeck.ui.navigation.startBoard
import com.alforjadigital.ultimatedeck.ui.session.SessionViewModel
import com.alforjadigital.ultimatedeck.ui.settings.SettingsScreen
import com.alforjadigital.ultimatedeck.ui.settings.SettingsViewModel
import com.alforjadigital.ultimatedeck.ui.theme.BoardTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Minimal navigation until real navigation arrives with T11: login when nobody is signed in,
 * otherwise the account's boards, a board and a card description.
 */
@Composable
fun AppNavigation(
    link: CardLink? = null,
    onLinkOpened: () -> Unit = {},
    sessionViewModel: SessionViewModel = viewModel()
) {
    val session by sessionViewModel.state.collectAsStateWithLifecycle()
    val account = session.account
    val loginViewModel: LoginViewModel = viewModel()
    val login by loginViewModel.state.collectAsStateWithLifecycle()
    when {
        !session.ready -> Unit
        account == null -> LoginScreen(viewModel = loginViewModel)
        else -> SignedIn(account, link, onLinkOpened, onLogOut = sessionViewModel::logOut)
    }
    // The server the app talks to: the account's, or, while signing in, the one being polled.
    val host = when {
        !session.ready -> null
        account != null -> LocalNetwork.hostOf(account.serverUrl)
        login.step != null -> LocalNetwork.hostOf(login.server)
        else -> null
    }
    LocalNetworkAccess(viewModel(), host)
}

/** Where the signed-in user is: a board, its archived cards, a card, or the settings. */
private class Place {
    var boardId by mutableStateOf<Long?>(null)
    var boardTitle by mutableStateOf("")
    var cardId by mutableStateOf<Long?>(null)
    var archived by mutableStateOf(false)
    var settings by mutableStateOf(false)

    /** On a board or the list of them, with nothing on top. */
    val showsBoards get() = cardId == null && !archived && !settings

    fun open(board: BoardSummary) {
        boardId = board.id
        boardTitle = board.title
        cardId = null
        archived = false
        settings = false
    }

    companion object {
        /** Keeps the place across rotation and process death, like the rest of the UI state. */
        val Saver = listSaver<Place, Any?>(
            save = { listOf(it.boardId, it.boardTitle, it.cardId, it.archived, it.settings) },
            restore = { saved ->
                Place().apply {
                    boardId = saved[0] as Long?
                    boardTitle = saved[1] as String
                    cardId = saved[2] as Long?
                    archived = saved[3] as Boolean
                    settings = saved[4] as Boolean
                }
            }
        )
    }
}

@Composable
private fun SignedIn(
    account: AccountEntity,
    link: CardLink?,
    onLinkOpened: () -> Unit,
    onLogOut: () -> Unit
) {
    val place = rememberSaveable(saver = Place.Saver) { Place() }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val boardsViewModel: BoardListViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val boards by boardsViewModel.state.collectAsStateWithLifecycle()
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    var creating by rememberSaveable { mutableStateOf<Creating?>(null) }
    val creation: CreationViewModel = viewModel()
    CreationDialogs(creating, place, creation) { creating = null }
    var deleting by remember { mutableStateOf<DeleteTarget?>(null) }
    DeleteDialogs(deleting, place, creation) { deleting = null }
    val management = boardManagement(settings.allowDeleting, { creating = Creating.COLUMN }) {
        deleting = it
    }
    StartPlace(place, link, onLinkOpened)
    val closeThen: (() -> Unit) -> Unit = { action ->
        action()
        scope.launch { drawer.close() }
    }
    val callbacks = DrawerCallbacks(
        onOpenBoard = { board -> closeThen { place.open(board) } },
        onFavorite = settingsViewModel::setFavoriteBoard,
        onSettings = { closeThen { place.settings = true } },
        onNewBoard = { closeThen { creating = Creating.BOARD } }
    )
    val openMenu: () -> Unit = { scope.launch { drawer.open() } }
    ModalNavigationDrawer(
        drawerState = drawer,
        // Opened from the menu button only: a swipe would fight the board's columns.
        gesturesEnabled = drawer.isOpen,
        drawerContent = {
            AppDrawer(
                accountName = account.displayName,
                boards = boards.boards,
                currentBoardId = place.boardId,
                favoriteBoardId = settings.favoriteBoardId,
                callbacks = callbacks
            )
        }
    ) {
        WithRail(
            // Not beside a card: leaving it from here would skip saving what was just typed.
            allowed = place.showsBoards,
            rail = { BoardRail(boards.boards, place.boardId, callbacks, openMenu) }
        ) { rail ->
            SignedInContent(account, place, onLogOut, management, openMenu.takeIf { !rail })
        }
    }
}

/** Opens what the app starts with: the favorite board, or the card of a notification. */
@Composable
private fun StartPlace(place: Place, link: CardLink?, onLinkOpened: () -> Unit) {
    val boardsViewModel: BoardListViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    var started by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (started) return@LaunchedEffect
        val favorite = settingsViewModel.storedFavorite()
        val active = boardsViewModel.state.first { !it.loading }.boards
        // A card opened from a notification wins over the favorite board.
        if (place.boardId == null) startBoard(favorite, active)?.let(place::open)
        started = true
    }
    LaunchedEffect(link) {
        link?.let {
            place.open(BoardSummary(it.boardId, it.boardTitle, Color.Unspecified))
            place.cardId = it.cardId
            onLinkOpened()
        }
    }
}

@Composable
private fun SignedInContent(
    account: AccountEntity,
    place: Place,
    onLogOut: () -> Unit,
    management: BoardManagement,
    onMenu: (() -> Unit)?
) {
    val boardViewModel: BoardViewModel = viewModel()
    val boardsViewModel: BoardListViewModel = viewModel()
    val boards by boardsViewModel.state.collectAsStateWithLifecycle()
    val color = boards.boards.firstOrNull { it.id == place.boardId }?.color ?: Color.Unspecified
    val board = place.boardId
    val card = place.cardId
    // Keeps the column and scroll position of a board while one of its cards is open.
    val boardPositions = rememberSaveableStateHolder()
    // Also under a card, which needs the columns it can move to.
    LaunchedEffect(board) { board?.let(boardViewModel::open) }
    when {
        place.settings -> {
            BackHandler { place.settings = false }
            SettingsScreen(
                accountName = account.displayName,
                server = account.serverUrl,
                onLogOut = onLogOut,
                onBack = { place.settings = false }
            )
        }

        board == null -> BoardListScreen(onOpenBoard = place::open, onMenu = onMenu)

        place.archived -> {
            BackHandler { place.archived = false }
            BoardTheme(color) {
                ArchivedCardsScreen(boardId = board, onBack = { place.archived = false })
            }
        }

        card == null -> {
            BackHandler { place.boardId = null }
            boardPositions.SaveableStateProvider(board) {
                BoardScreen(
                    title = place.boardTitle,
                    viewModel = boardViewModel,
                    color = color,
                    actions = BoardActions(
                        onMenu = onMenu,
                        onOpenCard = { place.cardId = it },
                        onShowArchived = { place.archived = true },
                        onAddColumn = management.onAddColumn,
                        onDeleteBoard = management.onDeleteBoard,
                        onDeleteColumn = management.onDeleteColumn
                    )
                )
            }
        }

        else -> OpenCard(card, place, color, boardViewModel)
    }
}

@Composable
private fun OpenCard(card: Long, place: Place, color: Color, viewModel: BoardViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CardDetailScreen(
        cardId = card,
        boardColor = color,
        column = state.columns.placeOf(card)?.let { column ->
            CardColumn(column) { viewModel.moveCardToColumn(card, it) }
        },
        onBack = { place.cardId = null },
        onArchive = {
            viewModel.archive(card)
            place.cardId = null
        },
        onDelete = {
            viewModel.delete(card)
            place.cardId = null
        }
    )
}

/** What is being created from the menu or the board (T15c). */
private enum class Creating { BOARD, COLUMN }

/** The dialogs to create a board or a column, and what follows: open it, or say what failed. */
@Composable
private fun CreationDialogs(
    creating: Creating?,
    place: Place,
    creation: CreationViewModel,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(creation) {
        creation.events.collect { event ->
            when (event) {
                is CreationEvent.BoardCreated -> place.open(event.board)

                is CreationEvent.Failed -> Toast.makeText(
                    context,
                    event.message,
                    Toast.LENGTH_LONG
                ).show()

                CreationEvent.ColumnCreated -> Unit

                CreationEvent.BoardDeleted -> place.boardId = null
            }
        }
    }
    when (creating) {
        Creating.BOARD -> NewBoardDialog(
            onCreate = { title, color ->
                creation.createBoard(title, color)
                onDone()
            },
            onDismiss = onDone
        )

        Creating.COLUMN -> NameDialog(
            title = R.string.column_new_title,
            onCreate = { title ->
                place.boardId?.let { creation.createColumn(it, title) }
                onDone()
            },
            onDismiss = onDone
        )

        null -> Unit
    }
}

/** Adding and (when turned on in Settings) deleting columns and the board. */
private data class BoardManagement(
    val onAddColumn: () -> Unit,
    val onDeleteBoard: (() -> Unit)?,
    val onDeleteColumn: ((columnId: Long) -> Unit)?
)

private fun boardManagement(
    allowDeleting: Boolean,
    onAddColumn: () -> Unit,
    onDelete: (DeleteTarget) -> Unit
) = BoardManagement(
    onAddColumn = onAddColumn,
    onDeleteBoard = { onDelete(DeleteTarget.Board) }.takeIf { allowDeleting },
    onDeleteColumn = { id: Long -> onDelete(DeleteTarget.Column(id)) }.takeIf { allowDeleting }
)

/** What is about to be deleted (T15d). */
private sealed interface DeleteTarget {
    data object Board : DeleteTarget

    data class Column(val id: Long) : DeleteTarget
}

/** Deleting takes everything inside with it, so it is always confirmed. */
@Composable
private fun DeleteDialogs(
    target: DeleteTarget?,
    place: Place,
    creation: CreationViewModel,
    onDone: () -> Unit
) {
    val board = place.boardId ?: return
    val (title, text) = when (target) {
        DeleteTarget.Board -> R.string.board_delete_title to R.string.board_delete_text
        is DeleteTarget.Column -> R.string.column_delete_title to R.string.column_delete_text
        null -> return
    }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(text)) },
        confirmButton = {
            TextButton(onClick = {
                when (target) {
                    DeleteTarget.Board -> creation.deleteBoard(board)
                    is DeleteTarget.Column -> creation.deleteColumn(board, target.id)
                }
                onDone()
            }) { Text(stringResource(R.string.card_delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDone) { Text(stringResource(R.string.dialog_cancel)) }
        }
    )
}
