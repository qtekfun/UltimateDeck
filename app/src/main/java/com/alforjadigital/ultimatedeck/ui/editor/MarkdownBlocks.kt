// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatedeck.domain.editor.EditableSegment
import com.alforjadigital.ultimatedeck.domain.editor.EditableSource
import com.alforjadigital.ultimatedeck.domain.editor.MarkdownTable
import com.alforjadigital.ultimatedeck.domain.editor.SegmentKind

/**
 * A description split into segments, each shown with its own editor: rendered text, table
 * grid, code or verbatim. Only the segment being edited is rewritten in the source.
 */
@Composable
fun MarkdownBlocks(
    source: String,
    editable: Boolean,
    callbacks: MarkdownBlocksCallbacks,
    modifier: Modifier = Modifier
) {
    var edited by remember(editable) { mutableStateOf(EditableSource.of(source)) }
    // Split again only when the text comes from outside, such as a table just added.
    val current = edited.takeIf { it.source == source }
        ?: EditableSource.of(source).also { edited = it }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        current.segments.forEachIndexed { index, segment ->
            val last = editable && index == current.segments.lastIndex
            if (segment.source.isNotBlank() || last) {
                key(index, segment.kind) {
                    val edits = SegmentEdits(
                        replace = { text ->
                            edited = edited.withText(index, text)
                            callbacks.onSourceChange(edited.source)
                        },
                        remove = { callbacks.onSourceChange(edited.without(index)) }
                    )
                    Segment(segment, editable, callbacks, edits)
                }
            }
        }
    }
}

/** What a segment can do to the source: rewrite itself or disappear. */
private class SegmentEdits(val replace: (String) -> Unit, val remove: () -> Unit)

@Composable
private fun Segment(
    segment: EditableSegment,
    editable: Boolean,
    callbacks: MarkdownBlocksCallbacks,
    edits: SegmentEdits
) {
    val text = segment.text
    val replace = edits.replace
    when (segment.kind) {
        SegmentKind.TEXT -> if (editable) {
            TextSegmentEditor(text, replace, callbacks.onActiveText, Modifier.fillMaxWidth())
        } else {
            MarkdownText(text, Modifier.fillMaxWidth(), replace, callbacks.onTap)
        }

        SegmentKind.TABLE -> TableGrid(
            table = remember(text) { MarkdownTable.parse(text) },
            editable = editable,
            onChange = { replace(it.serialize()) },
            onActive = callbacks.onActiveText,
            onRemove = edits.remove
        )

        SegmentKind.CODE -> CodeSegment(text, editable, replace)

        SegmentKind.RAW -> RawSegment(text, editable, replace)
    }
}
