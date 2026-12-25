package com.example.aura.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.data.MOCK_TRACKS
import com.example.aura.data.PomodoroState
import com.example.aura.data.SystemStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ClockWidgetStyle(val id: String, val label: String) {
    EDITORIAL("editorial", "Prism Type"),
    LED_MATRIX("led_matrix", "LED Matrix"),
    ANALOG_DOT("analog_dot", "Radial Dial"),
}

private val LED_GLYPHS: Map<Char, List<String>> = mapOf(
    '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
    '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
    '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
    '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
    '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
    '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
    '6' to listOf("00110", "01000", "10000", "11110", "10001", "10001", "01110"),
    '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
    '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
    '9' to listOf("01110", "10001", "10001", "01111", "00001", "00010", "01100"),
    ':' to listOf("0", "0", "1", "0", "1", "0", "0"),
)

/**
 * Smoked Optical Liquid Glass Bento Card — diagonal sunlight streak + dual-corner bevel rim.
 */
@Composable
fun BentoWidgetCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    val base = modifier.auraGlassSurface(cornerRadius = 22.dp, accentRim = accentBorder, tier = AuraGlassTier.L2_CARD)
    val clickableMod = if (onClick != null) {
        base.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick,
        )
    } else base

    Box(modifier = clickableMod.padding(contentPadding)) {
        content()
    }
}

/**
 * Borderless StandBy-inspired Monumental Hero Clock floating directly over the moody bokeh canvas.
 * Supports Prism Editorial (default), LED Dot-Matrix (Nothing hint), and Radial Analog Dial.
 */
@Composable
fun DotHeroClockWidget(
    style: ClockWidgetStyle,
    use24Hour: Boolean,
    showSeconds: Boolean,
    deviceModel: String,
    ramTierLabel: String,
    onCycleStyle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val perSecond = style == ClockWidgetStyle.ANALOG_DOT || showSeconds || style == ClockWidgetStyle.LED_MATRIX
    LaunchedEffect(perSecond) {
        while (true) {
            val now = System.currentTimeMillis()
            nowMillis = now
            val waitMs = if (perSecond) {
                (1_000L - (now % 1_000L) + 20L).coerceIn(50L, 1_020L)
            } else {
                (60_000L - (now % 60_000L) + 50L).coerceIn(250L, 60_050L)
            }
            delay(waitMs)
        }
    }

    val cal = remember(nowMillis / 1000L) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val timeText = remember(nowMillis / 1000L, use24Hour, showSeconds) {
        val pat = when {
            use24Hour && showSeconds -> "HH:mm:ss"
            use24Hour -> "HH:mm"
            showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
        SimpleDateFormat(pat, Locale.US).format(Date(nowMillis))
    }
    val colonVisible = (cal.get(Calendar.SECOND) % 2) == 0
    val ampm = remember(nowMillis / 60_000L) {
        SimpleDateFormat("a", Locale.US).format(Date(nowMillis)).uppercase(Locale.US)
    }
    val dateShort = remember(nowMillis / 60_000L) {
        SimpleDateFormat("EEEE • d MMM", Locale.US).format(Date(nowMillis))
    }
    val greeting = remember(nowMillis / 60_000L) {
        when (cal.get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Late night lab"
        }
    }

    Column(
        modifier = modifier
            .testTag("hero_clock_card")
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCycleStyle,
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Sleek Moha Lab-inspired status badge row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .liquidAccentPill(active = true, strokeWidth = 1.dp)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(palette.accent)
                )
                Text(
                    text = ramTierLabel.uppercase(Locale.US),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.1.sp,
                    ),
                    color = palette.accent,
                )
            }
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = palette.textSecondary,
            )
        }

        // Monumental hero clock floating cleanly on open bokeh wallpaper
        when (style) {
            ClockWidgetStyle.EDITORIAL -> {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (showSeconds) 52.sp else 74.sp,
                            lineHeight = 76.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-3.0).sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                    if (!use24Hour) {
                        Text(
                            text = ampm,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = palette.accent,
                            modifier = Modifier.padding(bottom = 14.dp),
                        )
                    }
                }
            }

            ClockWidgetStyle.LED_MATRIX -> {
                val ledText = remember(nowMillis / 1000L, use24Hour) {
                    SimpleDateFormat(if (use24Hour) "HH:mm" else "hh:mm", Locale.US).format(Date(nowMillis))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LedDotMatrixClockCanvas(
                        text = ledText,
                        activeColor = palette.textPrimary,
                        colonColor = palette.accent,
                        dimColor = Color.White.copy(alpha = 0.08f),
                        colonVisible = colonVisible,
                        modifier = Modifier.weight(1f).height(68.dp),
                    )
                    if (!use24Hour) {
                        Text(
                            text = ampm,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = palette.accent,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }

            ClockWidgetStyle.ANALOG_DOT -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    AnalogDotClockCanvas(
                        hour = cal.get(Calendar.HOUR),
                        minute = cal.get(Calendar.MINUTE),
                        second = cal.get(Calendar.SECOND),
                        tickColor = Color.White.copy(alpha = 0.28f),
                        majorTickColor = palette.textPrimary,
                        handColor = palette.textPrimary,
                        accentColor = palette.accent,
                        modifier = Modifier.size(92.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 30.sp,
                            ),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = if (use24Hour) "24H • RADIAL" else "$ampm • RADIAL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                letterSpacing = 1.sp,
                            ),
                            color = palette.accent,
                        )
                    }
                }
            }
        }

        Text(
            text = "$dateShort  •  $deviceModel",
            style = MaterialTheme.typography.bodySmall.copy(
                fontStyle = FontStyle.Italic,
                fontSize = 11.5.sp,
            ),
            color = palette.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Live Telemetry Sparkline Bento Card inspired directly by Moha Lab Screenshot 1!
 * Smooth glowing polyline sparkline + hairline progress bars for RAM, Temperature, and Battery.
 */
@Composable
fun LiquidTelemetrySparkCard(
    status: SystemStatus,
    ramHistory: List<Float>,
    onTrimRam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    BentoWidgetCard(modifier = modifier, contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "System",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = palette.textSecondary,
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", status.ramFreeMb / 1024f)} GB free",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            fontFeatureSettings = "tnum",
                        ),
                        color = palette.textPrimary,
                    )
                }

                // Glowing emerald Trim pill CTA
                Row(
                    modifier = Modifier
                        .testTag("ram_optimize_chip")
                        .minimumInteractiveComponentSize()
                        .liquidAccentPill(active = true, strokeWidth = 1.1.dp)
                        .clickable { onTrimRam() }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = "Trim RAM", tint = palette.accent, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Trim",
                        style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontSize = 11.sp),
                        color = palette.accent,
                    )
                }
            }

            // Smooth cubic Bezier oscilloscope sparkline
            SparklineCanvas(
                values = ramHistory,
                lineColor = palette.accent,
                modifier = Modifier.fillMaxWidth().height(38.dp),
            )

            // Triple real telemetry row (Temp • Battery • Storage)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TelemetryMetric(
                    label = "Temp",
                    value = "${status.tempCelsius}°C",
                    sub = if (status.tempCelsius <= 38) "Cool" else "Warm",
                    ratio = ((status.tempCelsius - 20f) / 40f).coerceIn(0.08f, 1f),
                    accent = if (status.tempCelsius <= 38) palette.positive else palette.warning,
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetric(
                    label = "Battery",
                    value = "${status.batteryLevel}%",
                    sub = if (status.isCharging) "Charging" else "Battery",
                    ratio = (status.batteryLevel / 100f).coerceIn(0.05f, 1f),
                    accent = if (status.isCharging) palette.positive else palette.accent,
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetric(
                    label = "Storage",
                    value = "${String.format(Locale.US, "%.1f", status.storageUsedGb)}G",
                    sub = "/ ${String.format(Locale.US, "%.0f", status.storageTotalGb)}G",
                    ratio = status.storageRatio.coerceIn(0.05f, 1f),
                    accent = if (status.storageRatio > 0.85f) palette.warning else palette.accent,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TelemetryMetric(
    label: String,
    value: String,
    sub: String,
    ratio: Float,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic, fontSize = 11.sp),
            color = palette.textTertiary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp,
            ),
            color = palette.textPrimary,
        )
        // Hairline glowing bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        Text(
            text = sub,
            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontSize = 10.sp),
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun SparklineCanvas(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val raw = if (values.size >= 2) values else listOf(0.55f, 0.62f, 0.54f, 0.58f, 0.50f, 0.56f)
        // Dynamic range scaling so real small RAM shifts stay crisp & readable
        val minV = (raw.minOrNull() ?: 0f) - 0.06f
        val maxV = (raw.maxOrNull() ?: 1f) + 0.06f
        val span = (maxV - minV).coerceAtLeast(0.18f)
        val stepX = size.width / (raw.size - 1).coerceAtLeast(1)

        val coords = raw.mapIndexed { i, v ->
            val norm = ((v - minV) / span).coerceIn(0.08f, 0.92f)
            Offset(i * stepX, size.height * (1f - norm))
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val midX = (prev.x + curr.x) * 0.5f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                startY = 0f,
                endY = size.height,
            ),
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        val last = coords.last()
        drawCircle(color = lineColor.copy(alpha = 0.30f), radius = 6.dp.toPx(), center = last)
        drawCircle(color = lineColor, radius = 2.8.dp.toPx(), center = last)
    }
}

@Composable
fun LedDotMatrixClockCanvas(
    text: String,
    activeColor: Color,
    colonColor: Color,
    dimColor: Color,
    colonVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val rows = 7
        val totalCols = text.sumOf { (LED_GLYPHS[it]?.firstOrNull()?.length ?: 0) + 1 } - 1
        if (totalCols <= 0) return@Canvas

        val pitch = minOf(size.width / totalCols.toFloat(), size.height / rows.toFloat())
        val dotRadius = pitch * 0.36f
        val startX = (size.width - totalCols * pitch) * 0.5f + pitch * 0.5f
        val startY = (size.height - rows * pitch) * 0.5f + pitch * 0.5f

        var colOffset = 0
        text.forEach { ch ->
            val glyph = LED_GLYPHS[ch] ?: return@forEach
            val isColon = ch == ':'
            for (r in 0 until rows) {
                val rowStr = glyph[r]
                for (c in rowStr.indices) {
                    val on = rowStr[c] == '1' && (!isColon || colonVisible)
                    drawCircle(
                        color = when {
                            on && isColon -> colonColor
                            on -> activeColor
                            else -> dimColor
                        },
                        radius = if (on && isColon) dotRadius * 1.12f else dotRadius,
                        center = Offset(startX + (colOffset + c) * pitch, startY + r * pitch),
                    )
                }
            }
            colOffset += glyph[0].length + 1
        }
    }
}

@Composable
fun AnalogDotClockCanvas(
    hour: Int,
    minute: Int,
    second: Int,
    tickColor: Color,
    majorTickColor: Color,
    handColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = minOf(cx, cy) - 4.dp.toPx()

        drawCircle(color = tickColor.copy(alpha = 0.35f), radius = radius, center = Offset(cx, cy), style = Stroke(1.dp.toPx()))
        val tickRadius = radius - 5.dp.toPx()
        for (i in 0 until 60) {
            val angle = ((i * 6f) - 90f) * PI.toFloat() / 180f
            val isMajor = i % 5 == 0
            drawCircle(
                color = if (isMajor) majorTickColor else tickColor,
                radius = if (isMajor) 2.1.dp.toPx() else 1.0.dp.toPx(),
                center = Offset(cx + cos(angle) * tickRadius, cy + sin(angle) * tickRadius),
            )
        }
        val hourAngle = ((((hour % 12) + minute / 60f) * 30f) - 90f) * PI.toFloat() / 180f
        drawLine(handColor, Offset(cx, cy), Offset(cx + cos(hourAngle) * radius * 0.48f, cy + sin(hourAngle) * radius * 0.48f), 3.6.dp.toPx(), StrokeCap.Round)
        val minAngle = (((minute + second / 60f) * 6f) - 90f) * PI.toFloat() / 180f
        drawLine(handColor, Offset(cx, cy), Offset(cx + cos(minAngle) * radius * 0.70f, cy + sin(minAngle) * radius * 0.70f), 2.4.dp.toPx(), StrokeCap.Round)
        val secAngle = ((second * 6f) - 90f) * PI.toFloat() / 180f
        drawLine(accentColor, Offset(cx - cos(secAngle) * radius * 0.14f, cy - sin(secAngle) * radius * 0.14f), Offset(cx + cos(secAngle) * radius * 0.76f, cy + sin(secAngle) * radius * 0.76f), 1.5.dp.toPx(), StrokeCap.Round)
        drawCircle(accentColor, 3.2.dp.toPx(), Offset(cx, cy))
    }
}

/**
 * 2x2 Frosted Glass Bubble Toggle Matrix (the best 20% of Nothing OS fused with Moha Lab glass spheres!).
 */
@Composable
fun DotQuickToggleMatrixWidget(
    wifiOn: Boolean,
    freeformOn: Boolean,
    use24h: Boolean,
    zenOn: Boolean,
    onWifiClick: () -> Unit,
    onFreeformClick: () -> Unit,
    on24hClick: () -> Unit,
    onZenClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BentoWidgetCard(modifier = modifier, contentPadding = 14.dp) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSphereToggle(if (wifiOn) Icons.Rounded.Wifi else Icons.Rounded.WifiOff, "Wi-Fi", wifiOn, onWifiClick, Modifier.weight(1f).testTag("bento_toggle_wifi"))
                GlassSphereToggle(Icons.AutoMirrored.Rounded.OpenInNew, "Freeform", freeformOn, onFreeformClick, Modifier.weight(1f).testTag("bento_toggle_freeform"))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassSphereToggle(Icons.Rounded.Schedule, if (use24h) "24H" else "12H", use24h, on24hClick, Modifier.weight(1f).testTag("bento_toggle_24h"))
                GlassSphereToggle(Icons.Rounded.CenterFocusStrong, "Zen", zenOn, onZenClick, Modifier.weight(1f).testTag("bento_toggle_zen"))
            }
        }
    }
}

@Composable
private fun GlassSphereToggle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        LiquidGlassMedallion(icon = icon, contentDescription = label, size = 48.dp, active = active)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontStyle = FontStyle.Italic,
                fontSize = 10.sp,
            ),
            color = if (active) palette.accent else palette.textTertiary,
            maxLines = 1,
        )
    }
}

@Composable
fun DotPomodoroDialWidget(
    pomodoro: PomodoroState,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    BentoWidgetCard(
        modifier = modifier,
        accentBorder = pomodoro.isRunning,
        onClick = onToggle,
        contentPadding = 14.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension / 2f - 4.dp.toPx()
                    val ticks = 24
                    val lit = (pomodoro.progress.coerceIn(0f, 1f) * ticks).toInt()
                    for (i in 0 until ticks) {
                        val a = ((i * (360f / ticks)) - 90f) * PI.toFloat() / 180f
                        val inner = r - 7.dp.toPx()
                        drawLine(
                            color = if (i < lit || (pomodoro.isRunning && i == lit)) palette.accent else Color.White.copy(alpha = 0.16f),
                            start = Offset(cx + cos(a) * inner, cy + sin(a) * inner),
                            end = Offset(cx + cos(a) * r, cy + sin(a) * r),
                            strokeWidth = 2.2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
                Text(
                    text = pomodoro.formatted,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    color = palette.textPrimary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (pomodoro.isRunning) "Focusing" else "${pomodoro.presetMinutes}m sprint",
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontSize = 10.sp),
                    color = if (pomodoro.isRunning) palette.accent else palette.textSecondary,
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onReset),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset focus timer",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DotVinylMusicWidget(
    trackIndex: Int,
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    val track = MOCK_TRACKS[trackIndex % MOCK_TRACKS.size]
    val angle = if (isPlaying) {
        val inf = rememberInfiniteTransition(label = "vinyl_spin")
        val a by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(8_000, easing = LinearEasing), RepeatMode.Restart),
            label = "vinyl_angle",
        )
        a
    } else 0f

    BentoWidgetCard(modifier = modifier, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.size(54.dp).graphicsLayer { rotationZ = angle }, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension / 2f
                    drawCircle(color = Color(0xFF1A1D1B), radius = r, center = c)
                    drawCircle(color = Color.White.copy(alpha = 0.14f), radius = r * 0.78f, center = c, style = Stroke(1.dp.toPx()))
                    drawCircle(color = palette.accent.copy(alpha = 0.85f), radius = r * 0.34f, center = c)
                    drawCircle(color = Color(0xFF0A0C0B), radius = r * 0.10f, center = c)
                    drawArc(
                        color = palette.accent,
                        startAngle = -90f,
                        sweepAngle = progress.coerceIn(0f, 1f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isPlaying) "Now playing" else "Paused",
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic, fontSize = 9.5.sp),
                    color = if (isPlaying) palette.accent else palette.textTertiary,
                )
                Text(track.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = palette.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .testTag("vinyl_play_pause_button")
                        .minimumInteractiveComponentSize()
                        .clickable { onTogglePlay() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .liquidAccentPill(active = isPlaying),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/pause",
                            tint = if (isPlaying) palette.accent else palette.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .testTag("vinyl_next_button")
                        .minimumInteractiveComponentSize()
                        .clickable { onNext() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DotCalendarStripWidget(modifier: Modifier = Modifier) {
    val palette = LocalAuraPalette.current
    val cal = remember { Calendar.getInstance() }
    val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val today = cal.get(Calendar.DAY_OF_MONTH)
    val currentMonth = cal.get(Calendar.MONTH)
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val activeIdx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val labels = listOf("M", "T", "W", "T", "F", "S", "S")
    // Exact Calendar week dates (handles month & year rollover properly)
    val weekDates = remember(today, currentMonth) {
        (0 until 7).map { idx ->
            val d = Calendar.getInstance().apply {
                timeInMillis = cal.timeInMillis
                add(Calendar.DAY_OF_YEAR, idx - activeIdx)
            }
            Triple(
                d.get(Calendar.DAY_OF_MONTH),
                idx == activeIdx,
                d.get(Calendar.MONTH) == currentMonth,
            )
        }
    }

    BentoWidgetCard(modifier = modifier, contentPadding = 14.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(monthTitle, style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic), color = palette.textSecondary)
                Text("$today/$daysInMonth", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, fontFeatureSettings = "tnum"), color = palette.accent)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                labels.forEachIndexed { idx, d ->
                    val (dateNum, isToday, inMonth) = weekDates[idx]
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(d, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp), color = if (isToday) palette.accent else palette.textTertiary)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .then(if (isToday) Modifier.liquidAccentPill(active = true) else Modifier.clip(CircleShape).background(Color.White.copy(alpha = if (inMonth) 0.06f else 0.02f))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$dateNum",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = when {
                                    isToday -> palette.accent
                                    inMonth -> palette.textPrimary
                                    else -> palette.textTertiary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
