// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatedeck.data.auth.AccountSession
import com.alforjadigital.ultimatedeck.data.local.entity.AccountEntity
import com.alforjadigital.ultimatedeck.data.settings.SettingsRepository
import com.alforjadigital.ultimatedeck.domain.auth.Logout
import com.alforjadigital.ultimatedeck.sync.engine.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Who is signed in. [ready] stays false until stored credentials are loaded, to avoid flashing the login. */
data class SessionState(val ready: Boolean = false, val account: AccountEntity? = null)

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val session: AccountSession,
    private val logout: Logout,
    private val scheduler: SyncScheduler,
    private val settings: SettingsRepository
) : ViewModel() {
    private val mutableState = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            session.restore()
            session.activeAccount.collect { account ->
                val signedIn = account != null
                val previous = mutableState.value
                // Sync when the app opens or right after login; stop at logout.
                if (!previous.ready || signedIn != (previous.account != null)) {
                    if (signedIn) {
                        scheduler.start()
                    } else {
                        scheduler.stop()
                        settings.setFavoriteBoard(null)
                    }
                }
                mutableState.update { SessionState(ready = true, account = account) }
            }
        }
    }

    fun logOut() {
        viewModelScope.launch { logout() }
    }
}
