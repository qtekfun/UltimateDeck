// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.domain.editor

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class EditableSourceTest {

    /** Types [text] at the end of the segment [index], one key at a time. */
    private fun EditableSource.type(index: Int, text: String): EditableSource =
        text.fold(this) { edited, key ->
            edited.withText(index, edited.segments[index].text + key)
        }

    @ParameterizedTest
    @MethodSource("corpus")
    fun `an unedited source stays the same`(name: String) {
        val source = MarkdownCorpus.read(name)

        assertEquals(source, EditableSource.of(source).source)
    }

    @Test
    fun `typing in an empty description keeps every key`() {
        val edited = EditableSource.of("").type(0, "# Title\n\ntext\n")

        assertEquals("# Title\n\ntext\n", edited.source)
        assertEquals("# Title\n\ntext\n", edited.segments.single().text)
    }

    @Test
    fun `a line break typed at the end stays in the text`() {
        val edited = EditableSource.of("\none\n\n").type(0, "\n## Two")

        assertEquals("one\n## Two", edited.segments.single().text)
        assertEquals("\none\n## Two\n\n", edited.source)
    }

    @Test
    fun `typing a code fence does not change the field`() {
        val edited = EditableSource.of("one").type(0, "\n```\ncode")

        assertEquals(1, edited.segments.size)
        assertEquals("one\n```\ncode", edited.source)
    }

    @ParameterizedTest
    @MethodSource("endings")
    fun `text below a table is apart from it`(ending: String) {
        val table = "| a |\n|---|\n| 1 |"

        val edited = EditableSource.of(table + ending).type(1, "x")

        assertEquals("$table\n\nx", edited.source.trimEnd('\n'))
        assertEquals(SegmentKind.TABLE, EditableSource.of(edited.source).segments.first().kind)
    }

    @Test
    fun `removes a segment with its line break`() {
        val edited = EditableSource.of("one\n\n| a |\n|---|\n| 1 |\n\ntwo")

        assertEquals("one\n\n\ntwo", edited.without(1))
    }

    companion object {
        @JvmStatic
        fun corpus() = MarkdownCorpus.names

        @JvmStatic
        fun endings() = listOf("", "\n", "\n\n")
    }
}
