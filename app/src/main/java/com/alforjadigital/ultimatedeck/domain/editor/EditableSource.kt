// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.domain.editor

/** A segment being edited: its field shows [text]; [before] and [after] are kept but not shown. */
data class EditableSegment(
    val kind: SegmentKind,
    val before: String,
    val text: String,
    val after: String
) {
    val source: String get() = before + text + after
}

/**
 * A description while it is being edited. It is split once, and each edit only changes the text
 * of its segment: splitting again at every keystroke would hide the line break just typed, or
 * swap the field that has the keyboard for another one.
 */
class EditableSource private constructor(val segments: List<EditableSegment>) {
    val source: String = segments.joinToString("") { it.source }

    fun withText(index: Int, text: String): EditableSource {
        val old = segments[index]
        // Text right below a table or a code block would become part of it.
        val starts = index > 0 && old.kind == SegmentKind.TEXT && old.text.isEmpty()
        val before = if (starts && text.isNotEmpty()) blankLine(old.before) else old.before
        return EditableSource(
            segments.toMutableList().also { it[index] = old.copy(before = before, text = text) }
        )
    }

    /** The source without a segment, and without the line break that ended it. */
    fun without(index: Int): String {
        val start = segments.take(index).sumOf { it.source.length }
        val range = SourceRange(start, start + segments[index].source.length)
        return DocumentSegments.remove(source, DocumentSegment(segments[index].kind, range))
    }

    private fun blankLine(before: String): String =
        before + "\n".repeat((2 - before.count { it == '\n' }).coerceAtLeast(0))

    companion object {
        /** Splits [source], with a text segment at the end so there is always where to write. */
        fun of(source: String): EditableSource {
            val segments = DocumentSegments.split(MarkdownDocument.parse(source)).map {
                segment(it.kind, source.substring(it.range.start, it.range.end))
            }
            val end = EditableSegment(SegmentKind.TEXT, "", "", "")
            return EditableSource(
                if (segments.lastOrNull()?.kind == SegmentKind.TEXT) segments else segments + end
            )
        }

        private fun segment(kind: SegmentKind, text: String): EditableSegment {
            if (kind == SegmentKind.TABLE || kind == SegmentKind.CODE) {
                return EditableSegment(kind, "", text, "")
            }
            val content = text.trimStart('\n', '\r')
            val core = content.trimEnd('\n', '\r')
            return EditableSegment(
                kind = kind,
                before = text.removeSuffix(content),
                text = core,
                after = content.substring(core.length)
            )
        }
    }
}
