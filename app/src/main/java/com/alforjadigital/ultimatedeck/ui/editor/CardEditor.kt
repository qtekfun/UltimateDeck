// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.domain.editor.MarkdownEdits
import com.alforjadigital.ultimatedeck.domain.editor.MarkdownListEdits
import com.alforjadigital.ultimatedeck.ui.components.Panel
import com.alforjadigital.ultimatedeck.ui.components.boardBarColors

/** From this width the editor shows its fields and the description in two panes. */
private val TwoPaneMinWidth = 600.dp

/**
 * Card description editor (T03, T14): the Markdown shown rendered, Jira style. Tapping it (or
 * the edit button) switches to the block editor.
 */
@Composable
fun CardEditor(
    original: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    barColor: Color = Color.Unspecified,
    cardActions: @Composable RowScope.() -> Unit = {},
    onSourceChange: (String) -> Unit = {},
    header: @Composable () -> Unit = {},
    footer: @Composable () -> Unit = {}
) {
    var source by rememberSaveable { mutableStateOf(original) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var activeText by remember { mutableStateOf<TextCommandTarget?>(null) }
    val tableTemplate = stringResource(R.string.editor_table_template)
    BackHandler { if (editing) editing = false else onBack() }
    LaunchedEffect(source) { onSourceChange(source) }

    val description: @Composable () -> Unit = {
        val callbacks = MarkdownBlocksCallbacks(
            onSourceChange = { source = it },
            onActiveText = { activeText = it },
            onTap = { editing = true }
        )
        DescriptionSection(source, editing, activeText, callbacks, tableTemplate)
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        // Wide screens (landscape, tablets) show the card's fields and the description side by
        // side, so the description is not far below the fold and stays visible with the keyboard.
        val twoPane = maxWidth >= TwoPaneMinWidth
        Scaffold(
            // The whole screen rides above the keyboard, bottom bar included: padding only the
            // content left a bar-sized gap, because Scaffold reserves the bar's height itself.
            modifier = Modifier.fillMaxSize().imePadding(),
            topBar = {
                EditorTopBar(barColor, editing, onBack, { editing = !editing }, cardActions)
            }
        ) { padding ->
            if (twoPane) {
                Row(Modifier.padding(padding).fillMaxSize()) {
                    EditorPane(Modifier.weight(1f)) {
                        header()
                        footer()
                    }
                    EditorPane(Modifier.weight(1f)) { description() }
                }
            } else {
                EditorPane(Modifier.padding(padding)) {
                    header()
                    description()
                    footer()
                }
            }
        }
    }
}

/** The format toolbar while editing, the empty-state button and the framed description. */
@Composable
private fun DescriptionSection(
    source: String,
    editing: Boolean,
    activeText: TextCommandTarget?,
    callbacks: MarkdownBlocksCallbacks,
    tableTemplate: String
) {
    if (editing) {
        EditorToolbar(
            editorActions(activeText) {
                callbacks.onSourceChange(withTable(source, tableTemplate))
            }
        )
    }
    if (!editing && source.isBlank()) {
        TextButton(onClick = callbacks.onTap) { Text(stringResource(R.string.editor_empty)) }
    }
    DescriptionFrame(editing) {
        MarkdownBlocks(
            source = source,
            editable = editing,
            callbacks = callbacks,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** A scrolling column of the editor: one pane on a phone, each side of the two on wide screens. */
@Composable
private fun EditorPane(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

/** A panel of its own, outlined while editing, so it is clear where the description is. */
@Composable
private fun DescriptionFrame(editing: Boolean, content: @Composable () -> Unit) {
    val border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary).takeIf { editing }
    Panel(border = border) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.editor_description_label),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.semantics { heading() }
            )
            Box(Modifier.fillMaxWidth().heightIn(min = 96.dp)) { content() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorTopBar(
    barColor: Color,
    editing: Boolean,
    onBack: () -> Unit,
    onToggleEditing: () -> Unit,
    cardActions: @Composable RowScope.() -> Unit
) {
    TopAppBar(
        // The card title is right below, in its own field.
        title = {},
        colors = boardBarColors(barColor),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.editor_back))
            }
        },
        actions = {
            IconButton(onClick = onToggleEditing) {
                if (editing) {
                    Icon(Icons.Filled.Check, stringResource(R.string.editor_done))
                } else {
                    Icon(Icons.Filled.Edit, stringResource(R.string.editor_edit))
                }
            }
            cardActions()
        }
    )
}

private fun editorActions(target: TextCommandTarget?, addTable: () -> Unit) = EditorActions(
    bold = { target?.apply(MarkdownEdits::toggleBold) },
    italic = { target?.apply(MarkdownEdits::toggleItalic) },
    heading = { target?.apply(MarkdownEdits::toggleHeading) },
    bulletList = { target?.apply(MarkdownListEdits::toggleBulletList) },
    taskList = { target?.apply(MarkdownListEdits::toggleTaskList) },
    addTable = addTable
)

/** Appends [table] as a new block, separated from the previous one by a blank line. */
private fun withTable(source: String, table: String): String {
    val separator = when {
        source.isEmpty() || source.endsWith("\n\n") -> ""
        source.endsWith("\n") -> "\n"
        else -> "\n\n"
    }
    return source + separator + table
}
