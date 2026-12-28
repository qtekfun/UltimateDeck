// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.theme

import androidx.compose.ui.graphics.Color

// Fallback palette for devices without dynamic color (Android 11 and below).
internal val Blue40 = Color(0xFF2F5DA8)
internal val Blue80 = Color(0xFFAEC6FF)
internal val Teal40 = Color(0xFF00696E)
internal val Teal80 = Color(0xFF80D4DA)
internal val Amber40 = Color(0xFF7A5900)
internal val Amber80 = Color(0xFFF7BD48)

// Label color for previews; real label colors come from the server.
val LabelBlue = Color(0xFF3E7BFA)

// AMOLED: near-black steps so cards and columns stay apart on a pure black screen.
val AmoledLow = Color(0xFF0A0A0A)
val AmoledContainer = Color(0xFF121212)
val AmoledHigh = Color(0xFF1A1A1A)
val AmoledHighest = Color(0xFF222222)
