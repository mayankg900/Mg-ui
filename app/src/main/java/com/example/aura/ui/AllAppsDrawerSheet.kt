package com.example.aura.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.data.AppCategory
import com.example.aura.data.LauncherApp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Full-screen flagship App Drawer fusing the best of:
 * - Samsung One UI (bottom-aligned search bar & smooth vertical pull)
 * - MIUI / HyperOS & Realme UI (category pill filter strip)
 * - RedMagic UI (glowing emerald accent pills + freeform status badge)
 * - iOS App Library (spacious smoked optical glass canvas & floating crystal icons)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FlagshipAllAppsDrawer(
    apps: List<LauncherApp>,
    recentPackages: List<String>,
    freeformEnabled: Boolean,
    onToggleFreeform: () -> Unit,
    onOpenVault: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongPressApp: (LauncherApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }
    var pullDownAccum by remember { mutableFloatStateOf(0f) }

    val filteredApps = remember(apps, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        apps.filter { app ->
            val catOk = selectedCategory == AppCategory.ALL || app.category == selectedCategory
            val qOk = q.isEmpty() ||
                app.label.lowercase(Locale.US).contains(q) ||
                app.packageName.lowercase(Locale.US).contains(q) ||
                app.category.label.lowercase(Locale.US).contains(q)
            catOk && qOk
        }.sortedBy { it.label.lowercase(Locale.US) }
    }

    val letterPositions = remember(filteredApps) {
        buildList {
            var last = '\u0000'
            filteredApps.forEachIndexed { idx, app ->
                val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
                val key = if (ch in 'A'..'Z') ch else '#'
                if (key != last) {
                    add(key to idx)
                    last = key
                }
            }
        }
    }

    val recentApps = remember(apps, recentPackages) {
        recentPackages.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }.take(4)
    }

    Box(
        modifier = modifier
            .testTag("all_apps_sheet")
            .fillMaxSize()
            .background(Color(0x99040806))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 980.dp)
                .fillMaxSize()
                .auraGlassSurface(cornerRadius = 32.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top swipe-down grab handle (Realme UI / One UI pull-down dismiss)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { pullDownAccum = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                pullDownAccum += dragAmount
                                if (pullDownAccum > 110f) {
                                    pullDownAccum = 0f
                                    onDismiss()
                                }
                            },
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    )
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(4.5.dp)
                        .clip(CircleShape)
                        .background(palette.textTertiary.copy(alpha = 0.55f))
                )
            }

            // Header with title, freeform toggle pill & close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Apps",
                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "${filteredApps.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontFeatureSettings = "tnum",
                            fontSize = 11.sp,
                        ),
                        color = palette.accent,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .testTag("drawer_freeform_toggle")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (freeformEnabled) Modifier.liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                                else Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                            )
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleFreeform()
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = "Freeform mode",
                            tint = if (freeformEnabled) palette.accent else palette.textTertiary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (freeformEnabled) "Freeform" else "Full",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 10.5.sp,
                            ),
                            color = if (freeformEnabled) palette.accent else palette.textSecondary,
                        )
                    }

                    IconButton(
                        onClick = onOpenVault,
                        modifier = Modifier
                            .testTag("drawer_vault_button")
                            .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Vault",
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .testTag("all_apps_close_button")
                            .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.aura_cd_close),
                            tint = palette.textPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            // MIUI / Realme UI Category filter strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppCategory.entries.forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .testTag("drawer_cat_${cat.name.lowercase(Locale.US)}")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (selected) Modifier.liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                                else Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                            ),
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }

            // Optional Recents bar (iPhone App Library / One UI suggested row)
            if (searchQuery.isEmpty() && selectedCategory == AppCategory.ALL && recentApps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .auraGlassSurface(cornerRadius = 22.dp, strokeWidth = 0.9.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "RECENT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp,
                        ),
                        color = palette.accent,
                    )
                    recentApps.forEach { app ->
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .auraPressScale(interaction, pressedScale = 0.92f)
                                .clickable(interactionSource = interaction, indication = null) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLaunchApp(app)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AuraAppBadge(app = app, size = 34.dp)
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                ),
                                color = palette.textPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Main scrollable crystal app grid + right-edge A-Z quick-jump rail
            if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = palette.textTertiary, modifier = Modifier.size(36.dp))
                        Text(
                            text = "No matches",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textSecondary,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = 94.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(vertical = 6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(filteredApps, key = { it.packageName }, contentType = { "drawer_app" }) { app ->
                            val interaction = remember { MutableInteractionSource() }
                            Column(
                                modifier = Modifier
                                    .testTag("drawer_app_${app.packageName}")
                                    .auraPressScale(interaction, pressedScale = 0.90f)
                                    .combinedClickable(
                                        interactionSource = interaction,
                                        indication = null,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onLaunchApp(app)
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onLongPressApp(app)
                                        },
                                    )
                                    .padding(vertical = 4.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                AuraAppBadge(app = app, size = 56.dp)
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    if (letterPositions.size > 3) {
                        Column(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .auraGlassSurface(cornerRadius = 999.dp, tier = AuraGlassTier.L1_TILE, strokeWidth = 0.8.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 2.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            letterPositions.forEach { (letter, targetIdx) ->
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .width(24.dp)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            scope.launch { gridState.animateScrollToItem(targetIdx) }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = letter.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.sp,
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

            // Bottom-aligned one-thumb Search Bar (IME Go launches top match!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.1.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search…",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = palette.textTertiary,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                        cursorBrush = SolidColor(palette.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                filteredApps.firstOrNull()?.let { top ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLaunchApp(top)
                                }
                            }
                        ),
                        modifier = Modifier
                            .testTag("drawer_search_input")
                            .fillMaxWidth(),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { searchQuery = "" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
