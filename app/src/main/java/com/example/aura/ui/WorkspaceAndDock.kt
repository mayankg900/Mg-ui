package com.example.aura.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.data.AppCategory
import com.example.aura.data.LauncherApp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette

/**
 * Open-Canvas App Workspace: ZERO giant enclosing box, ZERO nested tile borders!
 * Sculptural app badges float directly over the OLED dot-matrix / Liquid Glass wallpaper.
 */
@Composable
fun WorkspaceAppGridPanel(
    apps: List<LauncherApp>,
    recentPackages: List<String>,
    selectedCategory: AppCategory,
    freeformEnabled: Boolean,
    activePackage: String,
    onSelectCategory: (AppCategory) -> Unit,
    onToggleFreeform: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongPressApp: (LauncherApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val haptics = LocalHapticFeedback.current
    val filteredApps = remember(apps, selectedCategory) {
        if (selectedCategory == AppCategory.ALL) apps else apps.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Floating minimal filter bar directly on the canvas
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppCategory.entries.forEach { cat ->
                    val selected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .testTag("category_chip_${cat.name.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (selected) {
                                    Modifier.liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                                } else {
                                    Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                                }
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                                letterSpacing = 0.3.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }

            // Freeform optical glass pill
            Row(
                modifier = Modifier
                    .testTag("freeform_toggle_chip")
                    .minimumInteractiveComponentSize()
                    .then(
                        if (freeformEnabled) {
                            Modifier.liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                        } else {
                            Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                        }
                    )
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleFreeform()
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = "Freeform mode",
                    tint = if (freeformEnabled) palette.accent else palette.textTertiary,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "Freeform",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = 10.5.sp,
                        fontWeight = if (freeformEnabled) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (freeformEnabled) palette.accent else palette.textSecondary,
                )
            }

            // Widget Gallery frosted bubble medallion
            IconButton(
                onClick = onOpenWidgets,
                modifier = Modifier
                    .testTag("workspace_widgets_button")
                    .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "Open Widget Gallery",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }

            // Spotlight frosted bubble medallion
            IconButton(
                onClick = onOpenSpotlight,
                modifier = Modifier
                    .testTag("workspace_spotlight_button")
                    .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.aura_cd_spotlight),
                    tint = palette.textPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        // Open-canvas spacious floating app icons (no box clutter!)
        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = palette.textTertiary, modifier = Modifier.size(32.dp))
                    Text("No apps in ${selectedCategory.label}", style = MaterialTheme.typography.titleSmall, color = palette.textSecondary)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 98.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
            ) {
                items(
                    items = filteredApps,
                    key = { it.packageName },
                    contentType = { "app_icon" },
                ) { app ->
                    FloatingAppIcon(
                        app = app,
                        isActive = app.packageName == activePackage,
                        isRecent = app.packageName in recentPackages,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLaunchApp(app)
                        },
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongPressApp(app)
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FloatingAppIcon(
    app: LauncherApp,
    isActive: Boolean,
    isRecent: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .testTag("app_tile_${app.packageName}")
            .auraPressScale(interaction, pressedScale = 0.90f)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            AuraAppBadge(app = app, size = 60.dp)
            if (isRecent || isActive) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                        .border(1.5.dp, Color(0xFF0A0A0C), CircleShape)
                )
            }
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.1.sp,
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun FloatingGlassDock(
    pinnedApps: List<LauncherApp>,
    activePackage: String,
    zenMode: Boolean,
    onOpenAllApps: () -> Unit,
    onOpenWidgets: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onOpenSpotlight: () -> Unit,
    onToggleZen: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .auraGlassSurface(cornerRadius = 999.dp, tier = AuraGlassTier.L3_DOCK, strokeWidth = 1.15.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Big Round 6-Dot Optical Glass Drawer Button (flagship MI/One UI/RedMagic/Pixel vibe!)
        SixDotDrawerOrbButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenAllApps()
            },
        )

        DockDivider()

        pinnedApps.take(6).forEach { app ->
            val interaction = remember { MutableInteractionSource() }
            val isActive = app.packageName == activePackage || app.hasActiveDot
            Column(
                modifier = Modifier
                    .testTag("dock_app_${app.packageName}")
                    .minimumInteractiveComponentSize()
                    .auraPressScale(interaction, pressedScale = 0.88f)
                    .clickable(interactionSource = interaction, indication = null) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLaunchApp(app)
                    }
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                AuraAppBadge(app = app, size = 44.dp)
                Box(
                    modifier = Modifier
                        .size(width = if (app.packageName == activePackage) 12.dp else 4.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(if (isActive) palette.accent else Color.Transparent)
                )
            }
        }

        DockDivider()

        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenWidgets()
            },
            modifier = Modifier
                .testTag("dock_widgets_button")
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f)),
        ) {
            Icon(Icons.Rounded.GridView, contentDescription = "Widgets", tint = palette.textPrimary, modifier = Modifier.size(19.dp))
        }

        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleZen()
            },
            modifier = Modifier
                .testTag("dock_zen_button")
                .clip(CircleShape)
                .background(if (zenMode) palette.accentSoft else Color.White.copy(alpha = 0.06f)),
        ) {
            Icon(Icons.Rounded.CenterFocusStrong, contentDescription = stringResource(R.string.aura_cd_zen_mode), tint = if (zenMode) palette.accent else palette.textPrimary, modifier = Modifier.size(19.dp))
        }

        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenSpotlight()
            },
            modifier = Modifier
                .testTag("dock_spotlight_button")
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f)),
        ) {
            Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.aura_cd_spotlight), tint = palette.textPrimary, modifier = Modifier.size(19.dp))
        }

        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenControlCenter()
            },
            modifier = Modifier
                .testTag("dock_control_center_button")
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f)),
        ) {
            Icon(Icons.Rounded.Tune, contentDescription = stringResource(R.string.aura_cd_control_center), tint = palette.textPrimary, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun DockDivider() {
    val palette = LocalAuraPalette.current
    Box(
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .width(1.dp)
            .height(24.dp)
            .background(palette.glassBorder)
    )
}

/**
 * Prominent Big Round 6-Dot frosted optical glass orb button (3x2 grid of crisp glowing dots)
 * for instant one-tap access to the All Apps Drawer.
 */
@Composable
fun SixDotDrawerOrbButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .testTag("dock_all_apps_button")
            .minimumInteractiveComponentSize()
            .auraPressScale(interaction, pressedScale = 0.88f)
            .size(54.dp)
            .clip(CircleShape)
            .drawBehind {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                // Glowing translucent sphere core
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.36f),
                            Color(0xFF0E1613).copy(alpha = 0.88f),
                        ),
                        center = Offset(c.x - r * 0.25f, c.y - r * 0.28f),
                        radius = r * 1.25f,
                    ),
                    radius = r,
                    center = c,
                )
                // Top curved glass bubble specular arc
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.90f), Color.Transparent),
                    ),
                    startAngle = -148f,
                    sweepAngle = 114f,
                    useCenter = false,
                    topLeft = Offset(2.2.dp.toPx(), 2.2.dp.toPx()),
                    size = Size(size.width - 4.4.dp.toPx(), size.height - 4.4.dp.toPx()),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
                // Outer luminous accent bevel ring
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.86f),
                            palette.accent.copy(alpha = 0.45f),
                            palette.accent,
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                    radius = r - 0.9.dp.toPx(),
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val cols = 3
            val rows = 2
            val dx = size.width / (cols + 0.4f)
            val dy = size.height / (rows + 0.8f)
            val dotR = 3.1.dp.toPx()
            val startX = (size.width - (cols - 1) * dx) / 2f
            val startY = (size.height - (rows - 1) * dy) / 2f
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val isAccent = (r == 0 && c == 1) || (r == 1 && c == 1)
                    drawCircle(
                        color = if (isAccent) palette.accent else palette.textPrimary,
                        radius = dotR,
                        center = Offset(startX + c * dx, startY + r * dy),
                    )
                }
            }
        }
    }
}

/**
 * Floating iOS / One UI / HyperOS style Home <-> Set 1 <-> Widgets page indicator pill.
 * Tap any label to jump or swipe left/right anywhere on the canvas.
 */
@Composable
fun HomePageIndicatorPill(
    currentPage: Int,
    widgetPageCount: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val labels = remember(widgetPageCount) {
        buildList {
            add("Home")
            add("Set 1")
            if (widgetPageCount == 1) {
                add("Widgets")
            } else {
                for (i in 0 until widgetPageCount) add("W${i + 1}")
            }
        }
    }
    Row(
        modifier = modifier
            .auraGlassSurface(cornerRadius = 999.dp, tier = AuraGlassTier.L3_DOCK, strokeWidth = 1.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labels.forEachIndexed { idx, label ->
            val selected = currentPage == idx
            Row(
                modifier = Modifier
                    .testTag("home_page_indicator_$idx")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) palette.accent.copy(alpha = 0.22f) else Color.Transparent)
                    .clickable { onSelectPage(idx) }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = if (selected) 12.dp else 5.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(if (selected) palette.accent else Color.White.copy(alpha = 0.35f))
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 9.5.sp,
                    ),
                    color = if (selected) palette.accent else palette.textTertiary,
                )
            }
        }
    }
}
