// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.navigation

import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BoardRailTest {
    @Test
    fun `the boards stay at hand on a tablet, not on a phone held either way`() {
        assertTrue(fitsRail(width = 1280.dp, height = 800.dp))
        assertFalse(fitsRail(width = 400.dp, height = 850.dp))
        assertFalse(fitsRail(width = 900.dp, height = 400.dp))
    }
}
