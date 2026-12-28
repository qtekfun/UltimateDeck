// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import kotlin.math.hypot

/** Under this a color is a grey: tinting with its hue would invent one. */
private const val GREY_CHROMA = 0.03f

private const val DARK_LUMINANCE = 0.5f

/**
 * The hue of [seed] at the lightness and strength each role needs. Oklab keeps the lightness even
 * between hues, so text reads the same on a yellow board and on a blue one.
 */
private class Tones(seed: Color) {
    private val lab = seed.convert(ColorSpaces.Oklab)
    private val chroma = hypot(lab.green, lab.blue)
    private val a = if (chroma < GREY_CHROMA) 0f else lab.green / chroma
    private val b = if (chroma < GREY_CHROMA) 0f else lab.blue / chroma

    fun at(lightness: Float, strength: Float): Color =
        Color(lightness, a * strength, b * strength, 1f, ColorSpaces.Oklab)
            .convert(ColorSpaces.Srgb)
}

/** This scheme with the accents and surfaces of a board painted in [seed]. */
internal fun ColorScheme.withBoardColor(seed: Color, dark: Boolean): ColorScheme =
    Tones(seed).let { if (dark) darkBoard(it) else lightBoard(it) }

private fun ColorScheme.lightBoard(tones: Tones): ColorScheme {
    val text = tones.at(0.22f, 0.03f)
    val background = tones.at(0.965f, 0.015f)
    return copy(
        primary = tones.at(0.45f, 0.16f),
        onPrimary = Color.White,
        primaryContainer = tones.at(0.85f, 0.09f),
        onPrimaryContainer = tones.at(0.25f, 0.08f),
        secondaryContainer = tones.at(0.88f, 0.055f),
        onSecondaryContainer = text,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = tones.at(0.9f, 0.04f),
        onSurfaceVariant = tones.at(0.42f, 0.04f),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = tones.at(0.95f, 0.02f),
        surfaceContainer = tones.at(0.925f, 0.035f),
        surfaceContainerHigh = tones.at(0.9f, 0.045f),
        surfaceContainerHighest = tones.at(0.875f, 0.055f),
        outline = tones.at(0.56f, 0.05f),
        outlineVariant = tones.at(0.82f, 0.05f)
    )
}

private fun ColorScheme.darkBoard(tones: Tones): ColorScheme {
    val text = tones.at(0.95f, 0.01f)
    val background = tones.at(0.18f, 0.025f)
    return copy(
        primary = tones.at(0.83f, 0.09f),
        onPrimary = tones.at(0.25f, 0.08f),
        primaryContainer = tones.at(0.43f, 0.13f),
        onPrimaryContainer = tones.at(0.96f, 0.02f),
        secondaryContainer = tones.at(0.37f, 0.06f),
        onSecondaryContainer = text,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = tones.at(0.34f, 0.05f),
        onSurfaceVariant = tones.at(0.81f, 0.03f),
        surfaceContainerLowest = tones.at(0.15f, 0.02f),
        surfaceContainerLow = tones.at(0.21f, 0.03f),
        surfaceContainer = tones.at(0.235f, 0.035f),
        surfaceContainerHigh = tones.at(0.3f, 0.045f),
        surfaceContainerHighest = tones.at(0.36f, 0.055f),
        outline = tones.at(0.63f, 0.05f),
        outlineVariant = tones.at(0.42f, 0.05f)
    )
}

/** Paints [content] in the [color] of its board; without one, everything stays as it was. */
@Composable
fun BoardTheme(color: Color, content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val scheme = remember(base, color) {
        if (color == Color.Unspecified) {
            base
        } else {
            val tinted = base.withBoardColor(color, base.surface.luminance() < DARK_LUMINANCE)
            if (base.background == Color.Black) tinted.toAmoled() else tinted
        }
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
