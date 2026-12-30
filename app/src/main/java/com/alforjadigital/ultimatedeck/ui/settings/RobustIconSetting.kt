// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.notify.KeepAliveIcon
import com.alforjadigital.ultimatedeck.notify.KeepAliveIcon.State

/**
 * The icon of the fixed notification: how to hide it, or that it is hidden. Never gone while the
 * mode is on.
 */
@Composable
internal fun RobustIconSetting(on: Boolean) {
    val context = LocalContext.current
    // It changes in the system settings: read it again when coming back.
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val state = remember(on, refresh) { KeepAliveIcon.row(context, on) } ?: return
    val (title, hint) = when (state) {
        State.SHOWN -> R.string.robust_icon to R.string.robust_icon_hint
        State.MINIMIZED -> R.string.robust_icon_minimized to R.string.robust_icon_minimized_hint
        State.CHANNEL_OFF -> R.string.robust_icon_off to R.string.robust_icon_off_hint
        State.APP_OFF -> R.string.robust_icon_app_off to R.string.robust_icon_app_off_hint
    }
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        // While the icon shows the button says what it does; after, a title says the state.
        if (state != State.SHOWN) Text(stringResource(title))
        Text(
            stringResource(hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = { KeepAliveIcon.openSettings(context) }) {
            val label = if (state == State.SHOWN) title else R.string.robust_icon_settings
            Text(stringResource(label))
        }
    }
}
