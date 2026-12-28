// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.alforjadigital.ultimatedeck.data.settings.AppSettings
import com.alforjadigital.ultimatedeck.data.settings.SettingsRepository
import com.alforjadigital.ultimatedeck.notify.CardLink
import com.alforjadigital.ultimatedeck.ui.navigation.AppNavigation
import com.alforjadigital.ultimatedeck.ui.theme.UltimateDeckTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    /** A card to open, from a reminder notification (RF-10). */
    private var link by mutableStateOf<CardLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        link = CardLink.from(intent)
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(AppSettings())
            UltimateDeckTheme(settings) {
                AppNavigation(link = link, onLinkOpened = { link = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        link = CardLink.from(intent)
    }
}
