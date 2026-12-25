package com.example.aura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.FocusTask
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Daily Focus Tasks Checklist built in exact Dark Liquid-Acrylic Glass style:
 * - Single unified L2_CARD with inset hairline dividers (zero boxed sub-cards!)
 * - 22×22dp custom emerald checkbox (radius 6dp)
 * - 4dp luminous emerald progress track
 * - Persisted locally via SharedPreferences
 */
@Composable
fun FocusTasksCard(
    tasks: List<FocusTask>,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onInputFocusChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val haptics = LocalHapticFeedback.current
    var draft by remember { mutableStateOf("") }
    val doneCount = tasks.count { it.done }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size.toFloat()

    BentoWidgetCard(modifier = modifier.testTag("focus_tasks_card"), contentPadding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tasks",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                        ),
                        color = palette.textPrimary,
                    )
                    if (tasks.isNotEmpty()) {
                        Text(
                            text = "$doneCount / ${tasks.size}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontFeatureSettings = "tnum",
                                fontSize = 11.sp,
                            ),
                            color = palette.textTertiary,
                        )
                    }
                }

                if (doneCount > 0) {
                    Box(
                        modifier = Modifier
                            .testTag("clear_done_tasks_button")
                            .minimumInteractiveComponentSize()
                            .liquidSecondaryPill(strokeWidth = 1.dp)
                            .clickable { onClearCompleted() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 10.5.sp,
                            ),
                            color = palette.accent,
                        )
                    }
                }
            }

            // 4dp luminous emerald progress track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                )
            }

            // Add task smoky-glass input + emerald + pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x9E0E1010))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "New task…",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = palette.textTertiary,
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                color = palette.textPrimary,
                                fontSize = 13.5.sp,
                            ),
                            cursorBrush = SolidColor(palette.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (draft.isNotBlank()) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onAddTask(draft)
                                        draft = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .testTag("focus_task_input")
                                .fillMaxWidth()
                                .onFocusChanged { onInputFocusChanged(it.isFocused) },
                        )
                    }
                }

                val canAdd = draft.isNotBlank()
                Box(
                    modifier = Modifier
                        .testTag("add_focus_task_button")
                        .minimumInteractiveComponentSize()
                        .graphicsLayer { alpha = if (canAdd) 1f else 0.42f }
                        .liquidAccentPill(active = canAdd, strokeWidth = 1.2.dp)
                        .clickable(enabled = canAdd) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddTask(draft)
                            draft = ""
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add task",
                        tint = if (draft.isNotBlank()) Color.White else palette.textTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Task rows separated by inset hairline rules (zero boxed sub-cards!)
            if (tasks.isNotEmpty()) {
                Column {
                    tasks.forEachIndexed { idx, task ->
                        if (idx > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Color.White.copy(alpha = 0.09f))
                            )
                        }
                        Row(
                            modifier = Modifier
                                .testTag("focus_task_row_${task.id}")
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleTask(task.id)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Exact 22×22dp custom emerald checkbox (radius 6dp)
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (task.done) palette.accent else Color.Transparent)
                                    .border(
                                        width = 1.4.dp,
                                        color = if (task.done) palette.accent else Color.White.copy(alpha = 0.34f),
                                        shape = RoundedCornerShape(6.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (task.done) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Completed",
                                        tint = Color(0xFF06100C),
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }

                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.5.sp,
                                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                                ),
                                color = if (task.done) palette.textTertiary else palette.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onDeleteTask(task.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Delete task",
                                    tint = palette.textTertiary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Daily Pomodoro Goal & Focus Minutes Tracker linked directly to completed focus sprints.
 */
@Composable
fun DailyFocusGoalCard(
    completedSprints: Int,
    goalSprints: Int,
    focusMinutesToday: Int,
    sprintHistory: Map<String, Int> = emptyMap(),
    onAdjustGoal: (Int) -> Unit,
    onStartSprint: () -> Unit,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val ratio = (completedSprints.toFloat() / goalSprints.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    // Real 7-day rolling sprint history + consecutive streak
    val weekCells = remember(sprintHistory, completedSprints) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEEEE", Locale.US)
        val todayKey = keyFmt.format(Calendar.getInstance().time)
        (6 downTo 0).map { offset ->
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val k = keyFmt.format(c.time)
            val count = if (k == todayKey) completedSprints else (sprintHistory[k] ?: 0)
            Triple(dayFmt.format(c.time), count, offset == 0)
        }
    }
    val streakDays = remember(sprintHistory, completedSprints) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        var streak = 0
        val c = Calendar.getInstance()
        val todayKey = keyFmt.format(c.time)
        for (i in 0 until 30) {
            val k = keyFmt.format(c.time)
            val count = if (k == todayKey) completedSprints else (sprintHistory[k] ?: 0)
            if (count > 0) {
                streak++
            } else if (i > 0) {
                break
            }
            c.add(Calendar.DAY_OF_YEAR, -1)
        }
        streak
    }

    BentoWidgetCard(modifier = modifier.testTag("daily_focus_goal_card"), contentPadding = 18.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LiquidGlassMedallion(
                        icon = Icons.Rounded.Timer,
                        contentDescription = "Focus goal",
                        size = 42.dp,
                        active = completedSprints >= goalSprints || isRunning,
                    )
                    Column {
                        Text(
                            text = "Focus Goal",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = if (streakDays > 0) "${focusMinutesToday}m • ${streakDays}d streak" else "${focusMinutesToday}m today",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontFeatureSettings = "tnum",
                                fontSize = 10.5.sp,
                            ),
                            color = if (streakDays > 0) palette.accent else palette.textTertiary,
                        )
                    }
                }

                // Goal target stepper (- / +)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onAdjustGoal(-1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease goal", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = "$completedSprints/$goalSprints",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.accent,
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onAdjustGoal(1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase goal", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                )
            }

            // Real 7-day sprint intensity strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                weekCells.forEach { (dayChar, count, isToday) ->
                    val intensity = (count.toFloat() / goalSprints.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (count > 0) palette.accent.copy(alpha = 0.28f + intensity * 0.72f)
                                    else Color.White.copy(alpha = if (isToday) 0.14f else 0.06f)
                                )
                                .border(
                                    width = if (isToday) 1.dp else 0.dp,
                                    color = if (isToday) palette.accent.copy(alpha = 0.65f) else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp),
                                )
                        )
                        Text(
                            text = dayChar,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                            ),
                            color = if (isToday) palette.accent else palette.textTertiary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (completedSprints >= goalSprints) "Goal met" else "${goalSprints - completedSprints} left",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textSecondary,
                )
                Box(
                    modifier = Modifier
                        .testTag("focus_goal_start_button")
                        .minimumInteractiveComponentSize()
                        .liquidOutlinedEmeraldPill(strokeWidth = 1.3.dp)
                        .clickable { onStartSprint() }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isRunning) "Pause" else "Start →",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.accent,
                    )
                }
            }
        }
    }
}
