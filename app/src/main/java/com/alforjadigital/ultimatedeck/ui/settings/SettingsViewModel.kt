// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alforjadigital.ultimatedeck.data.settings.AppSettings
import com.alforjadigital.ultimatedeck.data.settings.ReminderLead
import com.alforjadigital.ultimatedeck.data.settings.ReminderScope
import com.alforjadigital.ultimatedeck.data.settings.SettingFlag
import com.alforjadigital.ultimatedeck.data.settings.SettingsRepository
import com.alforjadigital.ultimatedeck.data.settings.ThemeMode
import com.alforjadigital.ultimatedeck.notify.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MS = 5_000L

/** Appearance settings (T18); the language is kept by the system, see [AppLanguages]. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppSettings())

    fun setTheme(theme: ThemeMode) = repository.setTheme(theme)

    fun setFlag(flag: SettingFlag, value: Boolean) = repository.setFlag(flag, value)

    fun setFavoriteBoard(boardId: Long?) = repository.setFavoriteBoard(boardId)

    fun setReminderLead(lead: ReminderLead) = repository.setReminderLead(lead)

    fun setReminderScope(scope: ReminderScope) = repository.setReminderScope(scope)

    /** Whether reminders can ring at the exact time (Android 12+ asks the user). */
    fun canScheduleExact() = reminderScheduler.canScheduleExact()

    /** The favorite as stored, waiting for it to be read (the state starts with defaults). */
    suspend fun storedFavorite(): Long? = repository.settings.first().favoriteBoardId
}
