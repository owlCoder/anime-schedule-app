package com.owlcoder.animeschedule.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.owlcoder.animeschedule.R
import com.owlcoder.animeschedule.domain.model.*

fun ToolShortcut.labelRes(): Int = when (this) {
    ToolShortcut.PLANNER -> R.string.watch_planner
    ToolShortcut.WEEK_OVERVIEW -> R.string.schedule_agenda
    ToolShortcut.FAVORITES -> R.string.favorites
    ToolShortcut.HISTORY -> R.string.watch_history
    ToolShortcut.CALENDAR -> R.string.activity_calendar
    ToolShortcut.SYNC -> R.string.sync_center
}
fun ToolShortcut.icon(): ImageVector = when (this) {
    ToolShortcut.PLANNER -> Icons.Default.Timer
    ToolShortcut.WEEK_OVERVIEW -> Icons.Default.DateRange
    ToolShortcut.FAVORITES -> Icons.Default.Star
    ToolShortcut.HISTORY -> Icons.Default.History
    ToolShortcut.CALENDAR -> Icons.Default.CalendarMonth
    ToolShortcut.SYNC -> Icons.Default.CloudSync
}
/** Each shortcut keeps its colour, as rows do in the iPhone's Settings. */
private fun ToolShortcut.tileColor(): Color = when (this) {
    ToolShortcut.PLANNER -> Color(0xFFFF9500)
    ToolShortcut.WEEK_OVERVIEW -> Color(0xFFFF3B30)
    ToolShortcut.FAVORITES -> Color(0xFFFFB800)
    ToolShortcut.HISTORY -> Color(0xFF5856D6)
    ToolShortcut.CALENDAR -> Color(0xFF34C759)
    ToolShortcut.SYNC -> Color(0xFF007AFF)
}
private fun ToolShortcut.shortLabelRes(): Int = when (this) {
    ToolShortcut.PLANNER -> R.string.shortcut_planner_label
    ToolShortcut.HISTORY -> R.string.shortcut_history_label
    ToolShortcut.CALENDAR -> R.string.shortcut_calendar_label
    ToolShortcut.WEEK_OVERVIEW -> R.string.shortcut_week_label
    ToolShortcut.SYNC -> R.string.shortcut_sync_label
    else -> labelRes()
}

@Composable
fun ToolShortcutBar(values: List<ToolShortcut>, onOpen: (ToolShortcut) -> Unit, onCustomize: () -> Unit) {
    val selected = values.normalizedShortcuts()
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("tool-shortcuts")) {
        val columns = if (selected.size == 3 && maxWidth >= 320.dp && fontScale <= 1.2f) 3 else 2
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.shortcuts_title), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onCustomize, Modifier.size(40.dp).testTag("shortcut-customize")) {
                    Icon(Icons.Default.Tune, stringResource(R.string.shortcuts_customize), Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            selected.chunked(columns).forEach { pair ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { value ->
                        val fullLabel = stringResource(value.labelRes())
                        Surface(onClick = { onOpen(value) },
                            modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 48.dp).testTag("shortcut-${value.name}").semantics { contentDescription = fullLabel },
                            shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(30.dp).background(value.tileColor(), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                                    Icon(value.icon(), null, Modifier.size(19.dp), tint = Color.White)
                                }
                                Text(stringResource(value.shortLabelRes()), style = MaterialTheme.typography.labelLarge,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (selected.size > 1) repeat(columns - pair.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolShortcutsSheet(values: List<ToolShortcut>, onChange: (List<ToolShortcut>) -> Unit, onDismiss: () -> Unit) {
    val selected = values.normalizedShortcuts()
    AppSheet(onDismissRequest = onDismiss, title = stringResource(R.string.shortcuts_title)) {
        Column(Modifier.fillMaxWidth().heightIn(max = 600.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.shortcuts_hint), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.shortcuts_selected, selected.size), Modifier.testTag("shortcut-selection-count"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            (selected + ToolShortcut.entries.filterNot { it in selected }).forEach { value ->
                val active = value in selected
                val enabled = active || selected.size < 4
                val tint = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f)
                val label = stringResource(value.labelRes())
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, border = BorderStroke(if (active) 1.dp else .5.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)) {
                    Row(Modifier.fillMaxWidth().toggleable(active, enabled = enabled, role = Role.Checkbox) { checked -> onChange(if (checked) selected + value else selected - value) }
                        .testTag("shortcut-choice-${value.name}").padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(value.icon(), null, Modifier.size(24.dp), tint = if (enabled) MaterialTheme.colorScheme.primary else tint)
                        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = tint)
                        if (active) {
                            Icon(Icons.Default.CheckCircle, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            val index = selected.indexOf(value)
                            fun move(offset: Int) { val next = selected.toMutableList(); next[index] = next[index + offset]; next[index + offset] = value; onChange(next) }
                            IconButton({ move(-1) }, Modifier.testTag("shortcut-up-${value.name}"), enabled = index > 0) { Icon(Icons.Default.ArrowUpward, stringResource(R.string.shortcuts_up, label)) }
                            IconButton({ move(1) }, Modifier.testTag("shortcut-down-${value.name}"), enabled = index < selected.lastIndex) { Icon(Icons.Default.ArrowDownward, stringResource(R.string.shortcuts_down, label)) }
                        } else Icon(Icons.Default.Add, null, Modifier.padding(12.dp), tint = tint)
                    }
                }
            }
            AppButton(stringResource(R.string.common_reset), { onChange(DefaultToolShortcuts) }, Modifier.fillMaxWidth(), variant = AppButtonVariant.Secondary, icon = Icons.Default.RestartAlt)
        }
    }
}
