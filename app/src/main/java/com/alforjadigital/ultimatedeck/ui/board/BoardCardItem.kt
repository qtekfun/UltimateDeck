// SPDX-FileCopyrightText: 2026 UltimateDeck contributors
// SPDX-License-Identifier: GPL-3.0-or-later

package com.alforjadigital.ultimatedeck.ui.board

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alforjadigital.ultimatedeck.R
import com.alforjadigital.ultimatedeck.domain.card.DueState
import com.alforjadigital.ultimatedeck.domain.card.dueState
import com.alforjadigital.ultimatedeck.ui.components.LabelPill
import com.alforjadigital.ultimatedeck.ui.components.panelColor
import com.alforjadigital.ultimatedeck.ui.theme.LabelBlue
import com.alforjadigital.ultimatedeck.ui.theme.SuccessColor
import com.alforjadigital.ultimatedeck.ui.theme.UltimateDeckTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val PreviewDate: LocalDate = LocalDate.parse("2026-10-01")

/** The column after the card's own, one tap away. */
data class NextColumn(val title: String, val onMove: () -> Unit)

/** A board card as seen at a glance: labels, title, due date, attachments, checklist, people. */
@Composable
fun BoardCardItem(
    card: CardUi,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
    actions: List<CustomAccessibilityAction> = emptyList(),
    shape: Shape = MaterialTheme.shapes.large,
    next: NextColumn? = null,
    onClick: (() -> Unit)? = null
) {
    val description = cardDescription(card, today)
    val openLabel = stringResource(R.string.board_card_open)
    val clickable = if (onClick !=
        null
    ) {
        Modifier.clickable(onClickLabel = openLabel, onClick = onClick)
    } else {
        Modifier
    }
    val colors = MaterialTheme.colorScheme
    val overdue = card.dueDate?.let { dueState(it, today) } == DueState.OVERDUE
    Surface(
        color = if (overdue) colors.errorContainer else panelColor(),
        contentColor = if (overdue) colors.onErrorContainer else colors.onSurface,
        shape = shape,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(clickable)
                    .semantics(mergeDescendants = true) {
                        contentDescription = description
                        customActions = actions
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (card.labels.isNotEmpty()) LabelRow(card.labels)
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium
                )
                if (card.checklistTotal > 0) ChecklistBar(card.checklistDone, card.checklistTotal)
                CardFooter(card, today)
            }
            next?.let { NextButton(it) }
        }
    }
}

@Composable
private fun NextButton(next: NextColumn) {
    FilledTonalIconButton(
        onClick = next.onMove,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.padding(end = 12.dp).size(width = 48.dp, height = 56.dp)
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            stringResource(R.string.board_action_move_to, next.title)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabelRow(labels: List<LabelUi>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEach { label -> LabelPill(label.name, label.color) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardFooter(card: CardUi, today: LocalDate) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Metadata wraps to a new line instead of squeezing the avatars.
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            card.dueDate?.let { DueBadge(it, today) }
            // The words are in the card's description for screen readers.
            if (card.pendingSync) {
                Icon(
                    Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = LocalContentColor.current,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (card.attachments > 0) {
                FooterItem(painterResource(R.drawable.ic_attachment), card.attachments.toString())
            }
            if (card.checklistTotal > 0) {
                val colors = MaterialTheme.colorScheme
                val complete = card.checklistDone == card.checklistTotal
                FooterItem(
                    rememberVectorPainter(Icons.Outlined.CheckCircle),
                    "${card.checklistDone}/${card.checklistTotal}",
                    if (complete) colors.primary else LocalContentColor.current
                )
            }
        }
        if (card.assignees.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            CardAvatars(card.assignees)
        }
    }
}

@Composable
private fun ChecklistBar(done: Int, total: Int) {
    LinearProgressIndicator(
        progress = { done.toFloat() / total },
        color = if (done == total) SuccessColor else MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
        drawStopIndicator = {},
        modifier = Modifier.fillMaxWidth()
    )
}

/** The due date, filled and spelled out when it is close or past, never told by color alone. */
@Composable
private fun DueBadge(due: LocalDate, today: LocalDate) {
    val colors = MaterialTheme.colorScheme
    val icon = rememberVectorPainter(Icons.Outlined.DateRange)
    val date = formatDate(due)
    val (text, fill) = when (dueState(due, today)) {
        DueState.OVERDUE -> stringResource(R.string.due_overdue, date) to
            (colors.error to colors.onError)

        DueState.TODAY -> stringResource(R.string.due_today, date) to
            (colors.tertiaryContainer to colors.onTertiaryContainer)

        DueState.TOMORROW -> stringResource(R.string.due_tomorrow, date) to
            (colors.tertiaryContainer to colors.onTertiaryContainer)

        DueState.LATER -> date to null
    }
    if (fill == null) {
        FooterItem(icon, text)
    } else {
        Surface(color = fill.first, shape = MaterialTheme.shapes.extraSmall) {
            Box(Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
                FooterItem(icon, text, fill.second)
            }
        }
    }
}

@Composable
private fun FooterItem(icon: Painter, text: String, color: Color = LocalContentColor.current) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

/** Due dates always show the year (SPEC.md, RF-03). */
private fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

@Composable
private fun cardDescription(card: CardUi, today: LocalDate): String {
    val parts = buildList {
        add(card.title)
        if (card.labels.isNotEmpty()) {
            val names = card.labels.joinToString { it.name }
            add(stringResource(R.string.board_card_labels, names))
        }
        card.dueDate?.let {
            val res = if (it.isBefore(
                    today
                )
            ) {
                R.string.board_card_overdue
            } else {
                R.string.board_card_due
            }
            add(stringResource(res, formatDate(it)))
        }
        if (card.attachments > 0) {
            add(
                pluralStringResource(
                    R.plurals.board_card_attachments,
                    card.attachments,
                    card.attachments
                )
            )
        }
        if (card.checklistTotal > 0) {
            add(
                pluralStringResource(
                    R.plurals.board_card_checklist,
                    card.checklistTotal,
                    card.checklistDone,
                    card.checklistTotal
                )
            )
        }
        if (card.assignees.isNotEmpty()) {
            add(stringResource(R.string.board_card_assignees, card.assignees.joinToString()))
        }
        if (card.pendingSync) add(stringResource(R.string.card_pending_sync))
    }
    return parts.joinToString(". ")
}

@Preview(showBackground = true)
@Composable
private fun BoardCardItemPreview() {
    val today = PreviewDate
    UltimateDeckTheme {
        BoardCardItem(
            card = CardUi(
                id = 1,
                title = "Drag cards between columns",
                labels = listOf(LabelUi("Feature", LabelBlue)),
                assignees = listOf("Ana García", "Luis Pérez"),
                dueDate = today.plusDays(2),
                attachments = 1,
                checklistDone = 3,
                checklistTotal = 5
            ),
            today = today,
            modifier = Modifier.padding(16.dp)
        )
    }
}
