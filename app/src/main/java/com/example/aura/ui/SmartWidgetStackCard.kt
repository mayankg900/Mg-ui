package com.example.aura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.AuraUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette
import kotlinx.coroutines.launch

/**
 * Smart Launcher 6 inspired 5-in-1 Liquid-Acrylic Glass Widget Stack!
 * Packs 5 live interactive widgets into ONE Home Page slot — swipe horizontally or tap dots.
 */
@Composable
fun SmartWidgetStackCard(
    state: AuraUiState,
    onOpenWeather: () -> Unit,
    onRefreshWeather: () -> Unit,
    onJumpToSetOne: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onTrimRam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val scope = rememberCoroutineScope()
    val stackLabels = listOf("Weather", "Tasks", "Focus", "System", "Notes")
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { stackLabels.size })

    Column(
        modifier = modifier.testTag("smart_widget_stack"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            when (page) {
                0 -> AuraWeatherHeroCard(
                    weather = state.weather,
                    useFahrenheit = state.useFahrenheit,
                    expanded = false,
                    onOpenSheet = onOpenWeather,
                    onRefresh = onRefreshWeather,
                    modifier = Modifier.fillMaxWidth(),
                )
                1 -> StackTasksCard(
                    doneCount = state.focusTasks.count { it.done },
                    totalCount = state.focusTasks.size,
                    nextTask = state.focusTasks.firstOrNull { !it.done }?.title,
                    completedSprints = state.todayCompletedSprints,
                    goalSprints = state.dailyGoalSprints,
                    onOpenSetOne = onJumpToSetOne,
                )
                2 -> StackPomodoroCard(
                    formatted = state.pomodoro.formatted,
                    progress = state.pomodoro.progress,
                    isRunning = state.pomodoro.isRunning,
                    presetMinutes = state.pomodoro.presetMinutes,
                    onToggle = onTogglePomodoro,
                    onOpenSetOne = onJumpToSetOne,
                )
                3 -> StackSystemCard(
                    ramUsedMb = state.systemStatus.ramUsedMb,
                    ramTotalMb = state.systemStatus.ramTotalMb,
                    batteryLevel = state.systemStatus.batteryLevel,
                    isCharging = state.systemStatus.isCharging,
                    storageLabel = "%.1f/%.0f GB".format(state.systemStatus.storageUsedGb, state.systemStatus.storageTotalGb),
                    onTrimRam = onTrimRam,
                )
                else -> StackNotesCard(
                    note = state.quickNote,
                    onOpenSetOne = onJumpToSetOne,
                )
            }
        }

        // Minimal tactile stack dot switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            stackLabels.forEachIndexed { idx, label ->
                val selected = pagerState.currentPage == idx
                Row(
                    modifier = Modifier
                        .testTag("stack_dot_$idx")
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = if (selected) 16.dp else 5.dp, height = 5.dp)
                            .clip(CircleShape)
                            .background(if (selected) palette.accent else Color.White.copy(alpha = 0.28f))
                    )
                    if (selected) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StackTasksCard(
    doneCount: Int,
    totalCount: Int,
    nextTask: String?,
    completedSprints: Int,
    goalSprints: Int,
    onOpenSetOne: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    BentoWidgetCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 148.dp),
        accentBorder = true,
        onClick = onOpenSetOne,
        contentPadding = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Text("Tasks", style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic), color = palette.textPrimary)
                }
                Text(
                    text = if (totalCount == 0) "0" else "$doneCount/$totalCount",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontFeatureSettings = "tnum"),
                    color = palette.accent,
                )
            }
            Text(
                text = nextTask ?: if (totalCount == 0) "Tap to add a task" else "All tasks done",
                style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic, fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$completedSprints/$goalSprints sprints today",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = palette.textSecondary,
            )
        }
    }
}

@Composable
private fun StackPomodoroCard(
    formatted: String,
    progress: Float,
    isRunning: Boolean,
    presetMinutes: Int,
    onToggle: () -> Unit,
    onOpenSetOne: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    BentoWidgetCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 148.dp),
        accentBorder = isRunning,
        onClick = onOpenSetOne,
        contentPadding = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MiniProgressRing(
                    progress = progress,
                    ringColor = if (isRunning) palette.positive else palette.accent,
                    centerText = formatted,
                    size = 66.dp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
                        Text("Focus", style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic), color = palette.textPrimary)
                    }
                    Text(
                        text = if (isRunning) "Running" else "${presetMinutes}m sprint",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRunning) palette.positive else palette.textSecondary,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .testTag("stack_pomodoro_toggle")
                    .minimumInteractiveComponentSize()
                    .liquidAccentPill(active = true, strokeWidth = 1.2.dp)
                    .clickable { onToggle() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isRunning) "Pause timer" else "Start timer",
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun StackSystemCard(
    ramUsedMb: Long,
    ramTotalMb: Long,
    batteryLevel: Int,
    isCharging: Boolean,
    storageLabel: String,
    onTrimRam: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    BentoWidgetCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 148.dp),
        accentBorder = false,
        contentPadding = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                    Text("System", style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic), color = palette.textPrimary)
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .liquidAccentPill(active = true, strokeWidth = 1.dp)
                        .clickable { onTrimRam() }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                    Text("Trim", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = palette.accent)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StackMetric("RAM", "$ramUsedMb/$ramTotalMb MB")
                StackMetric("Battery", if (isCharging) "$batteryLevel%+" else "$batteryLevel%")
                StackMetric("Storage", storageLabel)
            }
        }
    }
}

@Composable
private fun StackMetric(label: String, value: String) {
    val palette = LocalAuraPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                fontSize = 12.sp,
            ),
            color = palette.textPrimary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = palette.textTertiary,
        )
    }
}

@Composable
private fun StackNotesCard(
    note: String,
    onOpenSetOne: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    BentoWidgetCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 148.dp),
        accentBorder = false,
        onClick = onOpenSetOne,
        contentPadding = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Text("Notes", style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic), color = palette.textPrimary)
            }
            Text(
                text = note.ifBlank { "Tap to write a quick note…" },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    lineHeight = 19.sp,
                ),
                color = if (note.isBlank()) palette.textTertiary else palette.textPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
