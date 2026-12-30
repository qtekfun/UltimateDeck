// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.ui.components.ConnectedButtons
import com.alforjadigital.ultimatedeck.ui.components.ConnectedOption

/** The columns by name, to jump to any of them with one tap. */
@Composable
internal fun ColumnTabs(
    columns: List<ColumnUi>,
    current: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier
) = ConnectedButtons(
    options = columns.map {
        val count = it.cards.size
        ConnectedOption(
            label = "${it.title}  $count",
            description =
                pluralStringResource(R.plurals.board_column_description, count, it.title, count)
        )
    },
    current = current,
    role = Role.Tab,
    onSelect = onSelect,
    modifier = modifier,
    margin = BoardLayout.Margin
)
