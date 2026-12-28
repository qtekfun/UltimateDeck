// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.components

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BoardInitialTest {
    @Test
    fun `is the first letter in upper case`() {
        assertEquals("T", boardInitial("team board"))
        assertEquals("Ñ", boardInitial("  ñandú"))
    }

    @Test
    fun `keeps an emoji whole and copes with a blank name`() {
        assertEquals("\uD83D\uDE80", boardInitial("\uD83D\uDE80 Launch"))
        assertEquals("", boardInitial("  "))
    }
}
