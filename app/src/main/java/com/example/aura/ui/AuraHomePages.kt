package com.example.aura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.AuraUiState
import com.example.aura.data.LauncherApp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette

/**
 * Page 0 — Flagship uncluttered HOME canvas inspired by iOS 26 / One UI / HyperOS / Realme UI / RedMagic UI.
 * Left swipe reveals Page 1 ("Set 1") full Optical Glass Smart Widgets & Studio suite.
 */
@Composable
fun AuraHomeOverviewPage(
    state: AuraUiState,
    isWideTablet: Boolean,
    onCycleClockStyle: () -> Unit,
    onJumpToSetOne: () -> Unit,
    onOpenWeather: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onSelectCategory: (com.example.aura.data.AppCategory) -> Unit,
    onToggleFreeform: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onOptimizeRam: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongPressApp: (LauncherApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val visibleApps = state.apps.filterNot { it.packageName in state.hiddenPackages }

    if (isWideTablet) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                DotHeroClockWidget(
                    style = state.clockStyle,
                    use24Hour = state.use24HourClock,
                    showSeconds = state.showSeconds,
                    deviceModel = state.systemStatus.deviceModel,
                    ramTierLabel = state.systemStatus.ramTier.label,
                    onCycleStyle = onCycleClockStyle,
                )

                // Optical Glass Quick Search pill (One UI / iPhone Spotlight feel)
                Row(
                    modifier = Modifier
                        .testTag("home_search_pill")
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.1.dp)
                        .clickable { onOpenSpotlight() }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                    Text(
                        text = "Search…",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = palette.textTertiary,
                    )
                }

                // Smart Launcher 6 inspired 5-in-1 Liquid Glass Widget Stack
                SmartWidgetStackCard(
                    state = state,
                    onOpenWeather = onOpenWeather,
                    onRefreshWeather = onRefreshWeather,
                    onJumpToSetOne = onJumpToSetOne,
                    onTogglePomodoro = onTogglePomodoro,
                    onTrimRam = onOptimizeRam,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Quick Trim RAM & Set 1 navigation pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                            .clickable { onOptimizeRam() }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "  Trim RAM",
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                            color = palette.accent,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp)
                            .clickable { onJumpToSetOne() }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "  Set 1",
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontSize = 11.5.sp),
                            color = palette.textPrimary,
                        )
                    }
                }
            }

            WorkspaceAppGridPanel(
                apps = visibleApps,
                recentPackages = state.recentPackages,
                selectedCategory = state.selectedCategory,
                freeformEnabled = state.freeformEnabled,
                activePackage = state.activePackage,
                onSelectCategory = onSelectCategory,
                onToggleFreeform = onToggleFreeform,
                onOpenWidgets = onOpenWidgets,
                onOpenSpotlight = onOpenSpotlight,
                onLaunchApp = onLaunchApp,
                onLongPressApp = onLongPressApp,
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight(),
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DotHeroClockWidget(
                style = state.clockStyle,
                use24Hour = state.use24HourClock,
                showSeconds = state.showSeconds,
                deviceModel = state.systemStatus.deviceModel,
                ramTierLabel = state.systemStatus.ramTier.label,
                onCycleStyle = onCycleClockStyle,
            )

            // Quick Search + Trim RAM row on Portrait Home
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .testTag("home_search_pill_portrait")
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.05.dp)
                        .clickable { onOpenSpotlight() }
                        .padding(horizontal = 15.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Search…",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = palette.textTertiary,
                    )
                }
                Row(
                    modifier = Modifier
                        .testTag("home_trim_pill_portrait")
                        .minimumInteractiveComponentSize()
                        .liquidAccentPill(active = true, strokeWidth = 1.05.dp)
                        .clickable { onOptimizeRam() }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CleaningServices,
                        contentDescription = "Trim RAM",
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Trim",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                        ),
                        color = palette.accent,
                    )
                }
            }

            // Smart Launcher 6 inspired 5-in-1 Liquid Glass Widget Stack
            SmartWidgetStackCard(
                state = state,
                onOpenWeather = onOpenWeather,
                onRefreshWeather = onRefreshWeather,
                onJumpToSetOne = onJumpToSetOne,
                onTogglePomodoro = onTogglePomodoro,
                onTrimRam = onOptimizeRam,
                modifier = Modifier.fillMaxWidth(),
            )

            WorkspaceAppGridPanel(
                apps = visibleApps,
                recentPackages = state.recentPackages,
                selectedCategory = state.selectedCategory,
                freeformEnabled = state.freeformEnabled,
                activePackage = state.activePackage,
                onSelectCategory = onSelectCategory,
                onToggleFreeform = onToggleFreeform,
                onOpenWidgets = onOpenWidgets,
                onOpenSpotlight = onOpenSpotlight,
                onLaunchApp = onLaunchApp,
                onLongPressApp = onLongPressApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }
    }
}

/**
 * Page 1 — "Set 1" Optical Glass Smart Widget Suite revealed on LEFT SWIPE from Home!
 * Combines 2x2 Frosted Bubble Toggles, Pomodoro Radial Dial, Calendar Strip,
 * Live Telemetry Sparkline Card, Vinyl Deck, and Quick Scratchpad.
 */
@Composable
fun AuraSetOneWidgetsPage(
    state: AuraUiState,
    isWideTablet: Boolean,
    onBackToHome: () -> Unit,
    onOpenWeather: () -> Unit,
    onRefreshWeather: () -> Unit,
    onWifiClick: () -> Unit,
    onToggleFreeform: () -> Unit,
    onToggle24h: () -> Unit,
    onToggleZen: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onTogglePlay: () -> Unit,
    onNextTrack: () -> Unit,
    onNoteChanged: (String) -> Unit,
    onClearNote: () -> Unit,
    onCopyNote: () -> Unit,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearCompletedTasks: () -> Unit,
    onAdjustDailyGoal: (Int) -> Unit,
    onScratchpadFocusChanged: (Boolean) -> Unit,
    onOptimizeRam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current

    Column(
        modifier = modifier
            .testTag("set_one_page")
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isWideTablet) 24.dp else 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header strip with Back-to-Home optical pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Set 1",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = palette.textPrimary,
                )
            }
            Row(
                modifier = Modifier
                    .testTag("set_one_back_home")
                    .minimumInteractiveComponentSize()
                    .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp)
                    .clickable { onBackToHome() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to Home", tint = palette.accent, modifier = Modifier.size(16.dp))
                Text(
                    text = "Home",
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontSize = 11.sp),
                    color = palette.textPrimary,
                )
            }
        }

        if (isWideTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DotQuickToggleMatrixWidget(
                            wifiOn = state.systemStatus.wifiConnected,
                            freeformOn = state.freeformEnabled,
                            use24h = state.use24HourClock,
                            zenOn = state.zenMode,
                            onWifiClick = onWifiClick,
                            onFreeformClick = onToggleFreeform,
                            on24hClick = onToggle24h,
                            onZenClick = onToggleZen,
                            modifier = Modifier.weight(1.06f),
                        )
                        DotPomodoroDialWidget(
                            pomodoro = state.pomodoro,
                            onToggle = onTogglePomodoro,
                            onReset = onResetPomodoro,
                            modifier = Modifier.weight(0.94f),
                        )
                    }
                    DotCalendarStripWidget(modifier = Modifier.fillMaxWidth())
                    DailyFocusGoalCard(
                        completedSprints = state.todayCompletedSprints,
                        goalSprints = state.dailyGoalSprints,
                        focusMinutesToday = state.todayFocusMinutes,
                        sprintHistory = state.sprintHistoryByDay,
                        onAdjustGoal = onAdjustDailyGoal,
                        onStartSprint = onTogglePomodoro,
                        isRunning = state.pomodoro.isRunning,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DotVinylMusicWidget(
                        trackIndex = state.trackIndex,
                        isPlaying = state.isPlaying,
                        progress = state.mediaProgress,
                        onTogglePlay = onTogglePlay,
                        onNext = onNextTrack,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FocusTasksCard(
                        tasks = state.focusTasks,
                        onAddTask = onAddTask,
                        onToggleTask = onToggleTask,
                        onDeleteTask = onDeleteTask,
                        onClearCompleted = onClearCompletedTasks,
                        onInputFocusChanged = onScratchpadFocusChanged,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AuraWeatherHeroCard(
                        weather = state.weather,
                        useFahrenheit = state.useFahrenheit,
                        expanded = true,
                        onOpenSheet = onOpenWeather,
                        onRefresh = onRefreshWeather,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LiquidTelemetrySparkCard(
                        status = state.systemStatus,
                        ramHistory = state.ramHistory,
                        onTrimRam = onOptimizeRam,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SetOneScratchpadCard(
                        note = state.quickNote,
                        onNoteChanged = onNoteChanged,
                        onClearNote = onClearNote,
                        onCopyNote = onCopyNote,
                        onFocusChanged = onScratchpadFocusChanged,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            FocusTasksCard(
                tasks = state.focusTasks,
                onAddTask = onAddTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onClearCompleted = onClearCompletedTasks,
                onInputFocusChanged = onScratchpadFocusChanged,
                modifier = Modifier.fillMaxWidth(),
            )
            DailyFocusGoalCard(
                completedSprints = state.todayCompletedSprints,
                goalSprints = state.dailyGoalSprints,
                focusMinutesToday = state.todayFocusMinutes,
                sprintHistory = state.sprintHistoryByDay,
                onAdjustGoal = onAdjustDailyGoal,
                onStartSprint = onTogglePomodoro,
                isRunning = state.pomodoro.isRunning,
                modifier = Modifier.fillMaxWidth(),
            )
            AuraWeatherHeroCard(
                weather = state.weather,
                useFahrenheit = state.useFahrenheit,
                expanded = true,
                onOpenSheet = onOpenWeather,
                onRefresh = onRefreshWeather,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DotQuickToggleMatrixWidget(
                    wifiOn = state.systemStatus.wifiConnected,
                    freeformOn = state.freeformEnabled,
                    use24h = state.use24HourClock,
                    zenOn = state.zenMode,
                    onWifiClick = onWifiClick,
                    onFreeformClick = onToggleFreeform,
                    on24hClick = onToggle24h,
                    onZenClick = onToggleZen,
                    modifier = Modifier.weight(1.08f),
                )
                DotPomodoroDialWidget(
                    pomodoro = state.pomodoro,
                    onToggle = onTogglePomodoro,
                    onReset = onResetPomodoro,
                    modifier = Modifier.weight(0.92f),
                )
            }
            LiquidTelemetrySparkCard(
                status = state.systemStatus,
                ramHistory = state.ramHistory,
                onTrimRam = onOptimizeRam,
                modifier = Modifier.fillMaxWidth(),
            )
            DotCalendarStripWidget(modifier = Modifier.fillMaxWidth())
            DotVinylMusicWidget(
                trackIndex = state.trackIndex,
                isPlaying = state.isPlaying,
                progress = state.mediaProgress,
                onTogglePlay = onTogglePlay,
                onNext = onNextTrack,
                modifier = Modifier.fillMaxWidth(),
            )
            SetOneScratchpadCard(
                note = state.quickNote,
                onNoteChanged = onNoteChanged,
                onClearNote = onClearNote,
                onCopyNote = onCopyNote,
                onFocusChanged = onScratchpadFocusChanged,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SetOneScratchpadCard(
    note: String,
    onNoteChanged: (String) -> Unit,
    onClearNote: () -> Unit,
    onCopyNote: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    BentoWidgetCard(modifier = modifier, contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                    ),
                    color = palette.textSecondary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (note.isNotEmpty()) {
                                clipboard.setText(AnnotatedString(note))
                                onCopyNote()
                            }
                        },
                        enabled = note.isNotEmpty(),
                        modifier = Modifier.testTag("scratchpad_copy_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy note",
                            tint = if (note.isNotEmpty()) palette.accent else palette.textTertiary.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    IconButton(
                        onClick = onClearNote,
                        enabled = note.isNotEmpty(),
                        modifier = Modifier.testTag("scratchpad_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear scratchpad",
                            tint = if (note.isNotEmpty()) palette.textSecondary else palette.textTertiary.copy(alpha = 0.35f),
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 126.dp, max = 210.dp),
            ) {
                if (note.isEmpty()) {
                    Text(
                        text = stringResource(R.string.aura_notes_placeholder),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = palette.textTertiary,
                    )
                }
                BasicTextField(
                    value = note,
                    onValueChange = onNoteChanged,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = palette.textPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        lineHeight = 20.sp,
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier
                        .testTag("quick_scratchpad_input")
                        .fillMaxWidth()
                        .onFocusChanged { onFocusChanged(it.isFocused) },
                )
            }
        }
    }
}

