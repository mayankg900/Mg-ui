package com.example.aura.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.AuraUiState
import com.example.aura.data.LiveIslandTab
import com.example.aura.data.MOCK_TRACKS
import com.example.aura.data.POMODORO_PRESETS
import com.example.aura.data.formatDuration
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette

@Composable
fun AuraLiveIsland(
    state: AuraUiState,
    currentTimeShort: String,
    onToggleExpand: () -> Unit,
    onSelectTab: (LiveIslandTab) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekMedia: (Float) -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onSelectPomodoroPreset: (Int) -> Unit,
    onClearCache: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val haptics = LocalHapticFeedback.current
    val track = MOCK_TRACKS[state.trackIndex % MOCK_TRACKS.size]

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedContent(
            targetState = state.liveIslandExpanded,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(
                    initialScale = 0.90f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )).togetherWith(
                    fadeOut(tween(140)) + scaleOut(targetScale = 0.94f)
                )
            },
            label = "aura_live_island_morph",
        ) { expanded ->
            if (!expanded) {
                val weatherTemp = if (state.weather.isLoaded) {
                    state.weather.displayTemp(state.useFahrenheit)
                } else {
                    null
                }
                CompactLiveIslandPill(
                    timeText = currentTimeShort,
                    weatherTemp = weatherTemp,
                    trackTitle = track.title,
                    isPlaying = state.isPlaying,
                    pomodoroActive = state.pomodoro.isRunning,
                    pomodoroProgress = state.pomodoro.progress,
                    pomodoroText = state.pomodoro.formatted,
                    batteryLevel = state.systemStatus.batteryLevel,
                    isCharging = state.systemStatus.isCharging,
                    wifiConnected = state.systemStatus.wifiConnected,
                    accent = palette.accent,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleExpand()
                    },
                )
            } else {
                ExpandedLiveIslandCard(
                    state = state,
                    trackTitle = track.title,
                    trackArtist = track.artist,
                    trackDurationSec = track.durationSec,
                    trackAccent = track.accent,
                    onClose = onToggleExpand,
                    onSelectTab = onSelectTab,
                    onTogglePlayPause = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePlayPause()
                    },
                    onSeekMedia = onSeekMedia,
                    onPrevTrack = onPrevTrack,
                    onNextTrack = onNextTrack,
                    onTogglePomodoro = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePomodoro()
                    },
                    onResetPomodoro = onResetPomodoro,
                    onSelectPomodoroPreset = onSelectPomodoroPreset,
                    onClearCache = onClearCache,
                    onOpenControlCenter = onOpenControlCenter,
                )
            }
        }
    }
}

@Composable
private fun CompactLiveIslandPill(
    timeText: String,
    weatherTemp: String?,
    trackTitle: String,
    isPlaying: Boolean,
    pomodoroActive: Boolean,
    pomodoroProgress: Float,
    pomodoroText: String,
    batteryLevel: Int,
    isCharging: Boolean,
    wifiConnected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    val interaction = remember { MutableInteractionSource() }

    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val isCompactWidth = maxWidth < 400.dp

        Row(
            modifier = Modifier
                .testTag("live_island_pill")
                .minimumInteractiveComponentSize()
                .auraPressScale(interaction, pressedScale = 0.96f)
                .auraGlassSurface(
                    cornerRadius = 999.dp,
                    tier = AuraGlassTier.L3_DOCK,
                    accentRim = isPlaying || pomodoroActive,
                )
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = if (isCompactWidth) 12.dp else 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 8.dp else 12.dp),
        ) {
            // Left live badge: Pomodoro ring when active, EQ bars when playing, else status pip
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    pomodoroActive -> {
                        Canvas(modifier = Modifier.size(22.dp)) {
                            val stroke = 2.5.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.16f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke),
                            )
                            drawArc(
                                color = palette.positive,
                                startAngle = -90f,
                                sweepAngle = (pomodoroProgress.coerceIn(0.04f, 1f) * 360f),
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                        }
                    }
                    isPlaying -> AudioEqualizerBars(color = accent, active = true)
                    else -> Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                }
            }

            // Primary dynamic readout
            Text(
                text = when {
                    pomodoroActive -> if (isCompactWidth) pomodoroText else "Focus $pomodoroText"
                    isPlaying -> trackTitle
                    isCompactWidth -> "AURA"
                    else -> "AURA Live"
                },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = if (pomodoroActive || palette.id.prefersMonoClock) {
                        JetBrainsMonoFontFamily
                    } else {
                        MaterialTheme.typography.titleSmall.fontFamily
                    },
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = if (isCompactWidth) 112.dp else 170.dp),
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(palette.glassBorder)
            )

            Text(
                text = timeText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.textSecondary,
            )

            if (!isCompactWidth && weatherTemp != null && !pomodoroActive && !isPlaying) {
                Text(
                    text = weatherTemp,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.accent,
                )
            }

            if (!isCompactWidth) {
                Icon(
                    imageVector = if (wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = if (wifiConnected) "Wi-Fi connected" else "Wi-Fi offline",
                    tint = if (wifiConnected) accent else palette.textTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery $batteryLevel percent",
                    tint = if (isCharging) palette.positive else palette.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "$batteryLevel%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isCharging) palette.positive else palette.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun ExpandedLiveIslandCard(
    state: AuraUiState,
    trackTitle: String,
    trackArtist: String,
    trackDurationSec: Int,
    trackAccent: Color,
    onClose: () -> Unit,
    onSelectTab: (LiveIslandTab) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekMedia: (Float) -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onSelectPomodoroPreset: (Int) -> Unit,
    onClearCache: () -> Unit,
    onOpenControlCenter: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    val elapsedSec = (state.mediaProgress * trackDurationSec).toInt()

    Column(
        modifier = Modifier
            .testTag("live_island_expanded")
            .widthIn(min = 310.dp, max = 480.dp)
            .fillMaxWidth(0.94f)
            .auraGlassSurface(cornerRadius = 26.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Tab switcher + close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiveIslandTab.entries.forEach { tab ->
                    val selected = state.activeIslandTab == tab
                    Box(
                        modifier = Modifier
                            .testTag("island_tab_${tab.name.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) palette.accentSoft else Color.White.copy(alpha = 0.06f))
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("island_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.aura_cd_close),
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        when (state.activeIslandTab) {
            LiveIslandTab.MEDIA -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(trackAccent.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Track art",
                            tint = trackAccent,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trackTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = trackArtist,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    AudioEqualizerBars(color = trackAccent, active = state.isPlaying)
                }

                // Interactive seek bar + timestamps
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Slider(
                        value = state.mediaProgress,
                        onValueChange = onSeekMedia,
                        colors = SliderDefaults.colors(
                            thumbColor = trackAccent,
                            activeTrackColor = trackAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.14f),
                        ),
                        modifier = Modifier.testTag("media_seek_slider").fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatDuration(elapsedSec),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = palette.textTertiary,
                        )
                        Text(
                            text = formatDuration(trackDurationSec),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = palette.textTertiary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onPrevTrack, modifier = Modifier.testTag("media_prev_button")) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.aura_cd_prev_track),
                            tint = palette.textPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .testTag("media_play_pause_button")
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.accent)
                            .clickable { onTogglePlayPause() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.aura_cd_play_pause),
                            tint = Color(0xFF040712),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    IconButton(onClick = onNextTrack, modifier = Modifier.testTag("media_next_button")) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.aura_cd_next_track),
                            tint = palette.textPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            LiveIslandTab.FOCUS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MiniProgressRing(
                        progress = state.pomodoro.progress,
                        ringColor = if (state.pomodoro.isRunning) palette.positive else palette.accent,
                        centerText = state.pomodoro.formatted,
                        subtitle = "${state.pomodoro.presetMinutes}m sprint",
                        size = 82.dp,
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.aura_pomodoro_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "${state.pomodoro.completedSessions} done",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .testTag("pomodoro_toggle_button")
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.accent)
                                    .clickable { onTogglePomodoro() }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = if (state.pomodoro.isRunning) Icons.Rounded.Pause else Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = Color(0xFF040712),
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = if (state.pomodoro.isRunning) "Pause" else "Start",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF040712),
                                    )
                                }
                            }
                            IconButton(
                                onClick = onResetPomodoro,
                                modifier = Modifier
                                    .testTag("pomodoro_reset_button")
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.08f)),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset timer",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                // Sprint duration preset pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    POMODORO_PRESETS.forEach { mins ->
                        val active = state.pomodoro.presetMinutes == mins
                        Box(
                            modifier = Modifier
                                .testTag("pomodoro_preset_$mins")
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) palette.accentSoft else Color.White.copy(alpha = 0.06f))
                                .clickable { onSelectPomodoroPreset(mins) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (active) palette.accent else palette.textSecondary,
                            )
                        }
                    }
                }
            }

            LiveIslandTab.SYSTEM -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MiniProgressRing(
                        progress = state.systemStatus.batteryLevel / 100f,
                        ringColor = if (state.systemStatus.isCharging) palette.positive else palette.accent,
                        centerText = "${state.systemStatus.batteryLevel}%",
                        subtitle = if (state.systemStatus.isCharging) "Charging" else "Battery",
                        size = 74.dp,
                    )
                    MiniProgressRing(
                        progress = state.systemStatus.ramRatio,
                        ringColor = if (state.systemStatus.ramRatio > 0.8f) palette.warning else palette.accent,
                        centerText = "${(state.systemStatus.ramRatio * 100).toInt()}%",
                        subtitle = state.systemStatus.ramTier.label,
                        size = 74.dp,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = state.systemStatus.deviceModel,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "${state.systemStatus.ramUsedMb}/${state.systemStatus.ramTotalMb} MB",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                        )
                        Text(
                            text = "${state.systemStatus.tempCelsius}°C • ${state.systemStatus.wifiSsid}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textTertiary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onClearCache() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Text("Free RAM", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentSoft)
                            .clickable { onOpenControlCenter() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Text("Controls", style = MaterialTheme.typography.titleSmall, color = palette.accent)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Zero-idle audio equalizer bars: only spins up rememberInfiniteTransition while playing!
 */
@Composable
fun AudioEqualizerBars(
    color: Color,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val values = if (active) {
        val transition = rememberInfiniteTransition(label = "eq_bars")
        val p1 by transition.animateFloat(
            initialValue = 0.30f,
            targetValue = 1.00f,
            animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
            label = "eq1",
        )
        val p2 by transition.animateFloat(
            initialValue = 0.90f,
            targetValue = 0.28f,
            animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
            label = "eq2",
        )
        val p3 by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(380, easing = LinearEasing), RepeatMode.Reverse),
            label = "eq3",
        )
        listOf(p1, p2, p3)
    } else {
        listOf(0.32f, 0.50f, 0.32f)
    }

    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        values.forEach { scale ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(14.dp)
                    .graphicsLayer {
                        scaleY = scale
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun MiniProgressRing(
    progress: Float,
    ringColor: Color,
    centerText: String,
    subtitle: String? = null,
    size: Dp = 74.dp,
) {
    val palette = LocalAuraPalette.current
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = 6.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = Color.White.copy(alpha = 0.12f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = (progress.coerceIn(0f, 1f) * 360f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = palette.textTertiary,
                )
            }
        }
    }
}
