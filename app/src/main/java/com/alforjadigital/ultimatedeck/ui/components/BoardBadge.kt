// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.alforjadigital.ultimatedeck.ui.theme.contentColorOn

/** The first letter of a board on its color. The name is next to it, so it is not read aloud. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BoardBadge(
    title: String,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium
) = Box(
    modifier
        .size(size)
        .background(color, MaterialShapes.Cookie9Sided.toShape())
        .clearAndSetSemantics { },
    contentAlignment = Alignment.Center
) {
    Text(boardInitial(title), color = contentColorOn(color), style = style)
}

/** Whole, also when it is an emoji. */
internal fun boardInitial(title: String): String = title.trim().let {
    if (it.isEmpty()) "" else it.substring(0, it.offsetByCodePoints(0, 1)).uppercase()
}
