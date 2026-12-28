// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private const val READABLE = 4.5f

class BoardColorsTest {
    private val seeds = (0..255 step 51).flatMap { r ->
        (0..255 step 51).flatMap { g -> (0..255 step 51).map { b -> Color(r, g, b) } }
    }

    private fun ColorScheme.pairs() = mapOf(
        "primary" to (primary to onPrimary),
        "primaryContainer" to (primaryContainer to onPrimaryContainer),
        "secondaryContainer" to (secondaryContainer to onSecondaryContainer),
        "surface" to (surface to onSurface),
        "column" to (surfaceContainer to onSurface),
        "variant on column" to (surfaceContainer to onSurfaceVariant),
        "variant on highest" to (surfaceContainerHighest to onSurfaceVariant),
        "primary on surface" to (surface to primary)
    )

    @Test
    fun `everything reads on a board of any color`() {
        val unreadable = seeds.flatMap { seed ->
            listOf(
                "light" to lightColorScheme().withBoardColor(seed, dark = false),
                "dark" to darkColorScheme().withBoardColor(seed, dark = true)
            ).flatMap { (mode, scheme) ->
                scheme.pairs()
                    .filterValues { (back, front) -> contrastRatio(back, front) < READABLE }
                    .keys.map { "$mode $it on $seed" }
            }
        }

        assertTrue(unreadable.isEmpty()) { "Unreadable: $unreadable" }
    }

    @Test
    fun `boards of different colors look different`() {
        val blue = lightColorScheme().withBoardColor(Color(0xFF0082C9), dark = false)
        val orange = lightColorScheme().withBoardColor(Color(0xFFB45309), dark = false)

        assertNotEquals(blue.primaryContainer, orange.primaryContainer)
        assertTrue(blue.primaryContainer.blue > blue.primaryContainer.red)
        assertTrue(orange.primaryContainer.red > orange.primaryContainer.blue)
    }

    @Test
    fun `a grey board stays grey`() {
        val container = lightColorScheme().withBoardColor(Color.Gray, dark = false).primaryContainer

        assertEquals(container.red, container.blue, 0.01f)
        assertEquals(container.red, container.green, 0.01f)
    }
}
