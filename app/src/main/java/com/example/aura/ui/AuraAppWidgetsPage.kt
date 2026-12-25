package com.example.aura.ui

import android.appwidget.AppWidgetHostView
import android.os.Bundle
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.aura.bridge.AuraAppWidgetController
import com.example.aura.bridge.AvailableAppWidget
import com.example.aura.bridge.MAX_WIDGETS_PER_PAGE
import com.example.aura.bridge.PlacedAppWidget
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette

/**
 * Dedicated multi-page open-canvas host for real Android App Widgets (`AppWidgetHostView`).
 * Keeps Home (Page 0) and Set 1 (Page 1) uncluttered while giving users unlimited overflow pages.
 */
@Composable
fun AuraAppWidgetsPage(
    widgetPageIndex: Int,
    widgetPageCount: Int,
    widgets: List<PlacedAppWidget>,
    editMode: Boolean,
    isWideTablet: Boolean,
    controller: AuraAppWidgetController,
    onAddWidget: () -> Unit,
    onAddPage: () -> Unit,
    onRemoveEmptyPage: () -> Unit,
    onToggleEditMode: () -> Unit,
    onMoveWidget: (Int, Int) -> Unit,
    onToggleWidth: (Int) -> Unit,
    onCycleHeight: (Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val pageTitle = if (widgetPageCount == 1) "Widgets" else "Widgets ${widgetPageIndex + 1}"

    Column(
        modifier = modifier
            .testTag("app_widgets_page_$widgetPageIndex")
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isWideTablet) 24.dp else 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = pageTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = palette.textPrimary,
                )
                if (widgets.isNotEmpty()) {
                    Text(
                        text = "${widgets.size}/$MAX_WIDGETS_PER_PAGE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.textTertiary,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (widgets.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .testTag("widgets_edit_toggle_$widgetPageIndex")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (editMode) Modifier.liquidAccentPill(active = true, strokeWidth = 1.dp)
                                else Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                            )
                            .clickable { onToggleEditMode() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = if (editMode) palette.accent else palette.textSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (editMode) "Done" else "Edit",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (editMode) palette.accent else palette.textPrimary,
                        )
                    }
                } else if (widgetPageIndex > 0) {
                    Box(
                        modifier = Modifier
                            .testTag("widgets_remove_page_$widgetPageIndex")
                            .minimumInteractiveComponentSize()
                            .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                            .clickable { onRemoveEmptyPage() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Remove",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                }

                if (widgetPageCount < 6) {
                    Row(
                        modifier = Modifier
                            .testTag("widgets_new_page_button")
                            .minimumInteractiveComponentSize()
                            .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                            .clickable { onAddPage() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Page",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .testTag("widgets_add_button_$widgetPageIndex")
                        .minimumInteractiveComponentSize()
                        .liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                        .clickable { onAddWidget() }
                        .padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Widget",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                    )
                }
            }
        }

        if (widgets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp)
                    .auraGlassSurface(cornerRadius = 26.dp, tier = AuraGlassTier.L2_CARD, strokeWidth = 1.dp)
                    .padding(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(36.dp),
                    )
                    Text(
                        text = "Empty canvas",
                        style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Add app widgets here so Home stays clean.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .testTag("widgets_empty_add_cta")
                            .minimumInteractiveComponentSize()
                            .liquidAccentPill(active = true, strokeWidth = 1.2.dp)
                            .clickable { onAddWidget() }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Add Widget",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.accent,
                        )
                    }
                }
            }
        } else {
            val rows = remember(widgets, isWideTablet) {
                if (!isWideTablet) {
                    widgets.map { listOf(it) }
                } else {
                    buildList {
                        var i = 0
                        while (i < widgets.size) {
                            val current = widgets[i]
                            if (current.fullWidth || i + 1 >= widgets.size || widgets[i + 1].fullWidth) {
                                add(listOf(current))
                                i += 1
                            } else {
                                add(listOf(current, widgets[i + 1]))
                                i += 2
                            }
                        }
                    }
                }
            }

            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rowItems.forEach { item ->
                        HostedAppWidgetCard(
                            widget = item,
                            editMode = editMode,
                            isWideTablet = isWideTablet,
                            canMoveLeft = item.pageIndex > 0,
                            controller = controller,
                            onMoveLeft = { onMoveWidget(item.appWidgetId, -1) },
                            onMoveRight = { onMoveWidget(item.appWidgetId, +1) },
                            onToggleWidth = { onToggleWidth(item.appWidgetId) },
                            onCycleHeight = { onCycleHeight(item.appWidgetId) },
                            onRemove = { onRemoveWidget(item.appWidgetId) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HostedAppWidgetCard(
    widget: PlacedAppWidget,
    editMode: Boolean,
    isWideTablet: Boolean,
    canMoveLeft: Boolean,
    controller: AuraAppWidgetController,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onToggleWidth: () -> Unit,
    onCycleHeight: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val context = LocalContext.current
    val provider = remember(widget.appWidgetId, widget.providerComponent) {
        controller.findProviderInfo(widget.appWidgetId, widget.providerComponent)
    }

    val heightTag = when {
        widget.heightDp <= 170 -> "S"
        widget.heightDp <= 250 -> "M"
        else -> "L"
    }

    Column(
        modifier = modifier
            .testTag("hosted_widget_${widget.appWidgetId}")
            .auraGlassSurface(
                cornerRadius = 24.dp,
                tier = AuraGlassTier.L2_CARD,
                accentRim = editMode,
                strokeWidth = if (editMode) 1.3.dp else 1.dp,
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (editMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = widget.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 4.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (canMoveLeft) {
                        WidgetMiniActionIcon(Icons.Rounded.ArrowBack, "Previous page", onMoveLeft)
                    }
                    WidgetMiniActionIcon(Icons.Rounded.ArrowForward, "Next page", onMoveRight)
                    if (isWideTablet) {
                        WidgetMiniActionPill(if (widget.fullWidth) "Full" else "½", onToggleWidth)
                    }
                    WidgetMiniActionPill(heightTag, onCycleHeight)
                    IconButton(onClick = onRemove, modifier = Modifier.testTag("remove_widget_${widget.appWidgetId}")) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove widget",
                            tint = palette.warning,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        if (provider == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(widget.heightDp.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(widget.label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Text("Widget unavailable", style = MaterialTheme.typography.bodySmall, color = palette.textTertiary)
                }
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    val view = controller.createHostView(ctx, widget.appWidgetId, provider)
                    if (view != null) {
                        (view.parent as? ViewGroup)?.removeView(view)
                        view.apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            val opts = Bundle()
                            val minW = if (widget.fullWidth || !isWideTablet) 320 else 160
                            updateAppWidgetSize(opts, minW, widget.heightDp, minW + 180, widget.heightDp)
                        }
                    } else {
                        android.widget.TextView(context).apply {
                            text = widget.label
                            setTextColor(android.graphics.Color.WHITE)
                        }
                    }
                },
                update = { view ->
                    if (view is AppWidgetHostView) {
                        val minW = if (widget.fullWidth || !isWideTablet) 320 else 160
                        runCatching {
                            view.updateAppWidgetSize(Bundle(), minW, widget.heightDp, minW + 180, widget.heightDp)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(widget.heightDp.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
        }
    }
}

@Composable
private fun WidgetMiniActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    IconButton(onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.accent,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun WidgetMiniActionPill(label: String, onClick: () -> Unit) {
    val palette = LocalAuraPalette.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
            ),
            color = palette.textPrimary,
        )
    }
}

/**
 * Real Android App Widget Picker modal (`AppWidgetManager.getInstalledProviders()`).
 * Auto-selects "New Page" when the current widget page is occupied.
 */
@Composable
fun AppWidgetPickerSheet(
    availableWidgets: List<AvailableAppWidget>,
    placedWidgets: List<PlacedAppWidget>,
    widgetPageCount: Int,
    targetPage: Int, // -1 means create a new page
    controller: AuraAppWidgetController,
    onSelectTargetPage: (Int) -> Unit,
    onPickWidget: (AvailableAppWidget) -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(availableWidgets, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) availableWidgets
        else availableWidgets.filter {
            it.label.lowercase().contains(q) ||
                it.appLabel.lowercase().contains(q) ||
                it.packageName.lowercase().contains(q)
        }
    }

    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("app_widget_picker_sheet")
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .auraGlassSurface(cornerRadius = 28.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Add Widget",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = palette.textPrimary,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("widget_picker_close")) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                }
            }

            // Target page selector (auto-routes overflow to a New Page)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (p in 0 until widgetPageCount) {
                    val count = placedWidgets.count { it.pageIndex == p }
                    val selected = targetPage == p
                    val label = if (widgetPageCount == 1) "Widgets ($count/$MAX_WIDGETS_PER_PAGE)" else "W${p + 1} ($count/$MAX_WIDGETS_PER_PAGE)"
                    Box(
                        modifier = Modifier
                            .testTag("widget_target_page_$p")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (selected) Modifier.liquidAccentPill(active = true, strokeWidth = 1.dp)
                                else Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.8.dp)
                            )
                            .clickable { onSelectTargetPage(p) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
                if (widgetPageCount < 6) {
                    val selected = targetPage == -1
                    Row(
                        modifier = Modifier
                            .testTag("widget_target_new_page")
                            .minimumInteractiveComponentSize()
                            .then(
                                if (selected) Modifier.liquidAccentPill(active = true, strokeWidth = 1.dp)
                                else Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.8.dp)
                            )
                            .clickable { onSelectTargetPage(-1) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = if (selected) palette.accent else palette.textSecondary, modifier = Modifier.size(14.dp))
                        Text(
                            text = "New Page",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }

            // Search input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Box(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                    if (query.isEmpty()) {
                        Text("Filter widgets…", style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic), color = palette.textTertiary)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.testTag("widget_picker_search").fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = palette.textSecondary, modifier = Modifier.size(17.dp))
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (availableWidgets.isEmpty()) "No app widgets available" else "No matches",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textTertiary,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filtered, key = { it.component.flattenToShortString() }) { widget ->
                        val iconBitmap = remember(widget.component) {
                            runCatching { controller.loadWidgetIcon(widget)?.toBitmap(96, 96)?.asImageBitmap() }.getOrNull()
                        }
                        Row(
                            modifier = Modifier
                                .testTag("pick_widget_${widget.packageName}")
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, palette.glassBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .clickable { onPickWidget(widget) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap,
                                    contentDescription = widget.label,
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.accentSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = widget.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = widget.appLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "${widget.minWidthDp}×${widget.minHeightDp}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = palette.accent,
                            )
                        }
                    }
                }
            }
        }
    }
}
