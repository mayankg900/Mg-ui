package com.example.aura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.AuraUiState
import com.example.ui.theme.AuraPalettes
import com.example.ui.theme.AuraThemeId
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette

/**
 * Interactive standalone Widget Studio inspired by NewThing Widgets Pro.
 * Preview live Canvas widgets, pick Clock Face (LED Matrix / Analog Dial / Editorial),
 * switch Bento Deck page, and switch theme live.
 */
@Composable
fun WidgetGallerySheet(
    state: AuraUiState,
    onSelectClockStyle: (ClockWidgetStyle) -> Unit,
    onSelectTheme: (AuraThemeId) -> Unit,
    onSelectBentoPage: (Int) -> Unit,
    onAddAppWidget: () -> Unit,
    onAddWidgetPage: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current

    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("widget_gallery_sheet")
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .auraGlassSurface(cornerRadius = 28.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Widget Studio",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = palette.textPrimary,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("widget_gallery_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                }
            }

            Text(
                text = "CLOCK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    letterSpacing = 1.4.sp,
                ),
                color = palette.textTertiary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClockWidgetStyle.entries.forEach { style ->
                    val selected = state.clockStyle == style
                    Column(
                        modifier = Modifier
                            .testTag("clock_style_${style.id}")
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) palette.accentSoft else Color.White.copy(alpha = 0.06f))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) palette.accent else palette.glassBorder,
                                shape = RoundedCornerShape(20.dp),
                            )
                            .clickable { onSelectClockStyle(style) }
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (style) {
                                ClockWidgetStyle.LED_MATRIX -> LedDotMatrixClockCanvas(
                                    text = "10:42",
                                    activeColor = palette.textPrimary,
                                    colonColor = palette.accent,
                                    dimColor = Color.White.copy(alpha = 0.08f),
                                    colonVisible = true,
                                    modifier = Modifier.fillMaxWidth().height(42.dp),
                                )
                                ClockWidgetStyle.ANALOG_DOT -> AnalogDotClockCanvas(
                                    hour = 10,
                                    minute = 10,
                                    second = 32,
                                    tickColor = Color.White.copy(alpha = 0.25f),
                                    majorTickColor = palette.textPrimary,
                                    handColor = palette.textPrimary,
                                    accentColor = palette.accent,
                                    modifier = Modifier.size(52.dp),
                                )
                                ClockWidgetStyle.EDITORIAL -> Text(
                                    text = "10:42",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                    ),
                                    color = palette.textPrimary,
                                )
                            }
                        }
                        Text(
                            text = style.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.8.sp,
                            ),
                            color = if (selected) palette.accent else palette.textSecondary,
                        )
                    }
                }
            }

            // Home Bento Deck selector
            Text(
                text = "DECK",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    letterSpacing = 1.4.sp,
                ),
                color = palette.textTertiary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DeckPreviewChoice(
                    title = "Essentials",
                    desc = "Toggles • Pomodoro • Calendar • System",
                    selected = state.bentoPage == 0,
                    onClick = { onSelectBentoPage(0) },
                    modifier = Modifier.weight(1f),
                )
                DeckPreviewChoice(
                    title = "Studio",
                    desc = "Vinyl • Notes",
                    selected = state.bentoPage == 1,
                    onClick = { onSelectBentoPage(1) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Real Android App Widgets overflow controls
            Text(
                text = "APP WIDGETS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    letterSpacing = 1.4.sp,
                ),
                color = palette.textTertiary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .testTag("gallery_add_app_widget")
                        .weight(1.3f)
                        .minimumInteractiveComponentSize()
                        .liquidAccentPill(active = true, strokeWidth = 1.2.dp)
                        .clickable { onAddAppWidget() }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "  Add Widget",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                    )
                }
                Row(
                    modifier = Modifier
                        .testTag("gallery_add_widget_page")
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 1.dp)
                        .clickable { onAddWidgetPage() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "  New Page",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                    )
                }
            }

            // Theme mood strip (scrollable for all 5 themes across narrow & wide screens)
            Text(
                text = "THEME",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    letterSpacing = 1.4.sp,
                ),
                color = palette.textTertiary,
            )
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
                            .testTag("gallery_theme_chip_${tid.id}")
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
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(tp.bgTop, tp.accent)))
                        )
                        Text(
                            text = tid.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 10.sp,
                            ),
                            color = if (selected) tp.accent else palette.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckPreviewChoice(
    title: String,
    desc: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) palette.accentSoft else Color.White.copy(alpha = 0.06f))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) palette.accent else palette.glassBorder,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable { onClick() }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) palette.accent else palette.textPrimary,
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
            color = palette.textSecondary,
        )
    }
}
