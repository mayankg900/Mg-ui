package com.example.aura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.AuraUiState
import com.example.aura.data.LauncherApp
import com.example.aura.data.MOCK_TRACKS
import com.example.aura.data.POMODORO_PRESETS
import com.example.aura.data.SpotlightCommand
import com.example.aura.data.SpotlightEngine
import com.example.ui.theme.AuraPalettes
import com.example.ui.theme.AuraPerfMode
import com.example.ui.theme.AuraThemeId
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OverlayBackdrop(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9903060D))
            .clickable(interactionSource = interaction, indication = null, onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
        ) {
            content()
        }
    }
}

@Composable
fun SpotlightSheet(
    state: AuraUiState,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLaunchTopMatch: () -> Unit,
    onExecuteCommand: (SpotlightCommand) -> Unit,
    onCopyResult: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onToggleZen: () -> Unit,
    onClearCache: () -> Unit,
    onSearchWeb: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    val focusRequester = remember { FocusRequester() }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val computation = remember(state.spotlightQuery) {
        SpotlightEngine.evaluate(state.spotlightQuery)
    }
    val matchedCommands = remember(state.spotlightQuery) {
        SpotlightEngine.matchCommands(state.spotlightQuery)
    }
    val filtered = remember(state.apps, state.hiddenPackages, state.spotlightQuery) {
        val visible = state.apps.filterNot { it.packageName in state.hiddenPackages }
        val q = state.spotlightQuery.trim().lowercase(Locale.US)
        if (q.isEmpty()) visible else visible.filter {
            it.label.lowercase(Locale.US).contains(q) ||
                it.packageName.lowercase(Locale.US).contains(q) ||
                it.category.label.lowercase(Locale.US).contains(q)
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("spotlight_sheet")
                .widthIn(max = 590.dp)
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .auraGlassSurface(cornerRadius = 26.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (state.spotlightQuery.isEmpty()) {
                        Text(
                            text = "Apps, math, units, todo…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textTertiary,
                        )
                    }
                    BasicTextField(
                        value = state.spotlightQuery,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = palette.textPrimary),
                        cursorBrush = SolidColor(palette.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { onLaunchTopMatch() }),
                        modifier = Modifier
                            .testTag("spotlight_search_input")
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                }
                Text(
                    text = "ESC",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = palette.textTertiary,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("spotlight_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                }
            }

            // Inline Spotlight Scientific Math / Unit / Base Converter result
            if (computation != null) {
                Row(
                    modifier = Modifier
                        .testTag("spotlight_math_result")
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.accentSoft)
                        .border(1.dp, palette.accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(computation.value))
                            onCopyResult(computation.value)
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                        Column {
                            Text(
                                text = "= ${computation.value}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = computation.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = computation.badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                            ),
                            color = palette.accent,
                        )
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", tint = palette.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Quick action chips when query is empty
            if (state.spotlightQuery.isBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionPill("Settings", Icons.Rounded.Settings, onOpenSettings, Modifier.weight(1f))
                    QuickActionPill("Home", Icons.Rounded.Home, onOpenHomeSettings, Modifier.weight(1f))
                    QuickActionPill("Zen", Icons.Rounded.CenterFocusStrong, onToggleZen, Modifier.weight(1f))
                    QuickActionPill("Trim RAM", Icons.Rounded.CleaningServices, onClearCache, Modifier.weight(1f))
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f, fill = false),
            ) {
                if (matchedCommands.isNotEmpty()) {
                    items(matchedCommands, key = { it.id }) { cmd ->
                        Row(
                            modifier = Modifier
                                .testTag("spotlight_cmd_${cmd.id}")
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accentSoft.copy(alpha = 0.45f))
                                .clickable { onExecuteCommand(cmd) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cmd.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text(cmd.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            Text(
                                text = cmd.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp),
                                color = palette.accent,
                            )
                        }
                    }
                }

                if (filtered.isEmpty() && computation == null && matchedCommands.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No matches",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .testTag("spotlight_result_${app.packageName}")
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AuraAppBadge(app = app, size = 38.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text(
                                    text = "${app.category.label} • ${app.packageName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (state.freeformEnabled) {
                                Text("Freeform", style = MaterialTheme.typography.labelSmall, color = palette.positive)
                            }
                        }
                    }
                }

                if (state.spotlightQuery.trim().isNotEmpty() && computation == null) {
                    val webQuery = state.spotlightQuery.trim()
                    item(key = "web_search_fallback") {
                        Row(
                            modifier = Modifier
                                .testTag("spotlight_web_search")
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable { onSearchWeb(webQuery) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Search web", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text(webQuery, style = MaterialTheme.typography.bodySmall, color = palette.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text("WEB", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp), color = palette.accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppContextMenuSheet(
    app: LauncherApp,
    freeformEnabled: Boolean,
    isHidden: Boolean,
    onLaunchNormal: () -> Unit,
    onLaunchFreeform: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleHide: () -> Unit,
    onOpenInfo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("app_context_menu")
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .auraGlassSurface(cornerRadius = 26.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AuraAppBadge(app = app, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.label, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = "${app.category.label} • ${app.packageName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                }
            }

            ContextMenuRow(
                icon = Icons.Rounded.PlayArrow,
                label = "Open ${app.label}",
                sub = if (freeformEnabled) "Fullscreen" else "Standard",
                accent = palette.accent,
                onClick = onLaunchNormal,
            )
            ContextMenuRow(
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                label = "Open Freeform",
                sub = "Floating window",
                accent = palette.positive,
                onClick = onLaunchFreeform,
            )
            ContextMenuRow(
                icon = Icons.Rounded.PushPin,
                label = if (app.pinned) "Unpin from Dock" else "Pin to Dock",
                sub = "Dock shortcut",
                accent = palette.accent,
                onClick = onTogglePin,
            )
            ContextMenuRow(
                icon = Icons.Rounded.VisibilityOff,
                label = if (isHidden) "Unhide from Vault" else "Hide in Vault",
                sub = "PIN-locked privacy",
                accent = palette.warning,
                onClick = onToggleHide,
            )
            ContextMenuRow(
                icon = Icons.Rounded.Info,
                label = "App Info",
                sub = "Storage & perms",
                accent = palette.textSecondary,
                onClick = onOpenInfo,
            )
        }
    }
}

@Composable
private fun ContextMenuRow(
    icon: ImageVector,
    label: String,
    sub: String,
    accent: Color,
    onClick: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = palette.textTertiary)
        }
    }
}

@Composable
fun ControlCenterSheet(
    state: AuraUiState,
    onSelectTheme: (AuraThemeId) -> Unit,
    onSetPerfMode: (AuraPerfMode) -> Unit,
    onToggleFreeform: () -> Unit,
    onToggle24h: () -> Unit,
    onToggleZen: () -> Unit,
    onToggleImmersive: () -> Unit,
    onCycleSwipeDown: () -> Unit,
    onOpenVault: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onClearCache: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenFailsafe: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current

    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("control_center_sheet")
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .auraGlassSurface(cornerRadius = 28.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(stringResource(R.string.aura_control_center), style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                    Text(
                        text = "${state.systemStatus.deviceModel} • Android ${state.systemStatus.androidVersion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("control_center_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                }
            }

            // Telemetry cards row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusMiniTile(
                    icon = Icons.Rounded.Wifi,
                    label = if (state.systemStatus.wifiConnected) state.systemStatus.wifiSsid else "Offline",
                    sub = if (state.systemStatus.wifiLinkMbps > 0) "${state.systemStatus.wifiLinkMbps} Mbps" else "Wi-Fi",
                    accent = if (state.systemStatus.wifiConnected) palette.accent else palette.textTertiary,
                    onClick = onOpenWifiSettings,
                    modifier = Modifier.weight(1f),
                )
                StatusMiniTile(
                    icon = if (state.systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    label = "${state.systemStatus.batteryLevel}%",
                    sub = if (state.systemStatus.isCharging) "Charging" else "Battery",
                    accent = if (state.systemStatus.isCharging) palette.positive else palette.textPrimary,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f),
                )
                StatusMiniTile(
                    icon = Icons.Rounded.Memory,
                    label = "${state.systemStatus.ramUsedMb} MB",
                    sub = state.systemStatus.ramTier.label,
                    accent = if (state.systemStatus.ramRatio > 0.8f) palette.warning else palette.accent,
                    onClick = onClearCache,
                    modifier = Modifier.weight(1f),
                )
                StatusMiniTile(
                    icon = Icons.Rounded.Brightness6,
                    label = "${state.systemStatus.brightnessPercent}%",
                    sub = "Display",
                    accent = palette.accent,
                    onClick = onOpenDisplaySettings,
                    modifier = Modifier.weight(1f),
                )
            }

            // 5-Theme Handcrafted Picker (scrollable across all widths)
            Text("Theme", style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic), color = palette.textSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuraThemeId.entries.forEach { tid ->
                    val tp = AuraPalettes.forId(tid)
                    val selected = state.themeId == tid
                    Column(
                        modifier = Modifier
                            .testTag("theme_chip_${tid.id}")
                            .width(86.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) tp.accentSoft else Color.White.copy(alpha = 0.06f))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) tp.accent else palette.glassBorder,
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable { onSelectTheme(tid) }
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(tp.bgTop, tp.accent)))
                        )
                        Text(
                            text = tid.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                            color = if (selected) tp.accent else palette.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Performance Mode switch
            Text("Engine", style = MaterialTheme.typography.titleSmall, color = palette.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuraPerfMode.entries.forEach { mode ->
                    val selected = state.perfMode == mode
                    Row(
                        modifier = Modifier
                            .testTag("perf_mode_${mode.id}")
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.accentSoft else Color.White.copy(alpha = 0.06f))
                            .border(
                                width = 1.dp,
                                color = if (selected) palette.accent else palette.glassBorder,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable { onSetPerfMode(mode) }
                            .padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = if (selected) palette.accent else palette.textSecondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = if (mode == AuraPerfMode.ADRENO_308) "Adreno 308" else "Flagship",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                            color = if (selected) palette.accent else palette.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Launcher toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ToggleTile(Icons.AutoMirrored.Rounded.OpenInNew, "Freeform", state.freeformEnabled, palette.positive, onToggleFreeform, Modifier.weight(1f).testTag("cc_freeform_toggle"))
                ToggleTile(Icons.Rounded.Schedule, "24h", state.use24HourClock, palette.accent, onToggle24h, Modifier.weight(1f).testTag("cc_24h_toggle"))
                ToggleTile(Icons.Rounded.CenterFocusStrong, "Zen", state.zenMode, palette.accent, onToggleZen, Modifier.weight(1f).testTag("cc_zen_toggle"))
            }

            // Smart Launcher 6 inspired Immersive Mode, Swipe ↓ Gesture & Vault
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ToggleTile(Icons.Rounded.Fullscreen, "Immersive", state.immersiveMode, palette.accent, onToggleImmersive, Modifier.weight(1f).testTag("cc_immersive_toggle"))
                ToggleTile(Icons.Rounded.Search, "Swipe ↓: ${state.swipeDownAction.shortLabel}", state.swipeDownAction != com.example.aura.SwipeDownAction.OFF, palette.positive, onCycleSwipeDown, Modifier.weight(1.25f).testTag("cc_swipe_down_toggle"))
                ToggleTile(Icons.Rounded.Lock, "Vault", state.hiddenPackages.isNotEmpty(), palette.warning, onOpenVault, Modifier.weight(0.9f).testTag("cc_vault_button"))
            }

            // Real Android Media Volume slider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = "Media volume", tint = palette.accent, modifier = Modifier.size(18.dp))
                Slider(
                    value = state.mediaVolumePercent / 100f,
                    onValueChange = { onVolumeChange((it * 100f).toInt()) },
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accent,
                        activeTrackColor = palette.accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                    ),
                    modifier = Modifier.testTag("cc_volume_slider").weight(1f),
                )
                Text(
                    text = "${state.mediaVolumePercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textSecondary,
                )
            }

            // System shortcuts & Zero-Brick Failsafe
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionPill("Sound", Icons.Rounded.VolumeUp, onOpenSoundSettings, Modifier.weight(1f))
                QuickActionPill("Settings", Icons.Rounded.Settings, onOpenSettings, Modifier.weight(1f))
                QuickActionPill("Home", Icons.Rounded.Home, onOpenHomeSettings, Modifier.weight(1f))
                QuickActionPill("Failsafe", Icons.Rounded.Security, onOpenFailsafe, Modifier.weight(1f))
            }

            // Local SAF Backup / Restore (zero storage permissions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionPill("Backup", Icons.Rounded.Upload, onExportBackup, Modifier.weight(1f).testTag("cc_backup_button"))
                QuickActionPill("Restore", Icons.Rounded.Download, onImportBackup, Modifier.weight(1f).testTag("cc_restore_button"))
            }
        }
    }
}

@Composable
fun FailsafeDrawerSheet(
    apps: List<LauncherApp>,
    onLaunchApp: (LauncherApp) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(apps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) apps
        else apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
    }
    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("failsafe_drawer_sheet")
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .background(Color(0xFF0B0F17), RoundedCornerShape(18.dp))
                .border(1.dp, palette.accent, RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = palette.accent)
                    Text("Failsafe", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Box(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                    if (query.isEmpty()) {
                        Text("Filter apps…", style = MaterialTheme.typography.bodySmall, color = palette.textTertiary)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = palette.textPrimary),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.testTag("failsafe_search_input").fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear filter", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (filteredApps.isEmpty()) {
                    item {
                        Text(
                            text = "No matches",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textTertiary,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                } else {
                    items(filteredApps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .clickable { onLaunchApp(app) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(app.label, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                            Text(app.category.label, color = palette.textTertiary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionPill("Settings", Icons.Rounded.Settings, onOpenSettings, Modifier.weight(1f))
                QuickActionPill("Home", Icons.Rounded.Home, onOpenHomeSettings, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ZenFocusView(
    state: AuraUiState,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
    onSelectPreset: (Int) -> Unit = {},
    onTogglePlayPause: () -> Unit,
    onExitZen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val track = MOCK_TRACKS[state.trackIndex % MOCK_TRACKS.size]

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timePattern = if (state.use24HourClock) "HH:mm" else "hh:mm"
    val timeBig = remember(nowMillis / 60_000L, timePattern) {
        SimpleDateFormat(timePattern, Locale.US).format(Date(nowMillis))
    }
    val ampm = remember(nowMillis / 60_000L) {
        SimpleDateFormat("a", Locale.US).format(Date(nowMillis)).uppercase(Locale.US)
    }
    val dateLine = remember(nowMillis / 60_000L) {
        SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date(nowMillis))
    }

    Box(
        modifier = modifier.fillMaxSize().padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                text = "ZEN",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.2.sp),
                color = palette.accent,
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = timeBig,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = if (palette.id.prefersMonoClock) JetBrainsMonoFontFamily else MaterialTheme.typography.displayLarge.fontFamily,
                        fontSize = 84.sp,
                        lineHeight = 86.sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = palette.textPrimary,
                )
                if (!state.use24HourClock) {
                    Text(
                        text = ampm,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = palette.accent,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }
            }

            Text(text = dateLine, style = MaterialTheme.typography.titleMedium, color = palette.textSecondary)

            Row(
                modifier = Modifier
                    .auraGlassSurface(cornerRadius = 999.dp, tier = AuraGlassTier.L3_DOCK, accentRim = true)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                MiniProgressRing(
                    progress = state.pomodoro.progress,
                    ringColor = if (state.pomodoro.isRunning) palette.positive else palette.accent,
                    centerText = state.pomodoro.formatted,
                    size = 64.dp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (state.pomodoro.isRunning) "Focusing…" else "Ready for ${state.pomodoro.presetMinutes}m sprint",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .liquidAccentPill(active = true, strokeWidth = 1.2.dp)
                                .clickable { onTogglePomodoro() }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (state.pomodoro.isRunning) "Pause" else "Start",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontStyle = FontStyle.Italic,
                                ),
                                color = palette.accent,
                            )
                        }
                        IconButton(onClick = onResetPomodoro) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = palette.textSecondary)
                        }
                    }
                }
                Box(modifier = Modifier.size(width = 1.dp, height = 38.dp).background(palette.glassBorder))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AudioEqualizerBars(color = track.accent, active = state.isPlaying)
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.aura_cd_play_pause),
                            tint = palette.textPrimary,
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                POMODORO_PRESETS.forEach { mins ->
                    val active = state.pomodoro.presetMinutes == mins
                    Box(
                        modifier = Modifier
                            .testTag("zen_preset_$mins")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (active) Modifier.liquidAccentPill(active = true, strokeWidth = 1.dp)
                                else Modifier.auraGlassSurface(cornerRadius = 999.dp, tier = AuraGlassTier.L1_TILE, strokeWidth = 0.8.dp)
                            )
                            .clickable { onSelectPreset(mins) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${mins}m",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (active) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .testTag("zen_exit_button")
                    .minimumInteractiveComponentSize()
                    .auraGlassSurface(cornerRadius = 999.dp)
                    .clickable { onExitZen() }
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.aura_zen_exit),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun StatusMiniTile(
    icon: ImageVector,
    label: String,
    sub: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp), color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(sub, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = palette.textTertiary, maxLines = 1)
    }
}

@Composable
private fun ToggleTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) activeColor.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.06f))
            .border(
                width = 1.dp,
                color = if (active) activeColor.copy(alpha = 0.7f) else palette.glassBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (active) activeColor else palette.textSecondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.size(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = if (active) activeColor else palette.textPrimary, maxLines = 1)
    }
}

@Composable
private fun QuickActionPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
        Spacer(Modifier.size(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
