package com.example.aura.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.aura.data.HourlyForecastItem
import com.example.aura.data.PRESET_CITIES
import com.example.aura.data.WeatherLocation
import com.example.aura.data.WeatherSnapshot
import com.example.aura.data.convertTemp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAuraPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Spacious, non-compact optical Liquid Glass Weather Hero card.
 * Displays live Open-Meteo conditions, temperature, H/L, humidity & wind — tap to open full forecast.
 */
@Composable
fun AuraWeatherHeroCard(
    weather: WeatherSnapshot,
    useFahrenheit: Boolean,
    expanded: Boolean = false,
    onOpenSheet: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current

    BentoWidgetCard(
        modifier = modifier.testTag("weather_hero_card"),
        accentBorder = true,
        onClick = onOpenSheet,
        contentPadding = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Top location + live indicator + refresh row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = weather.locationName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp,
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (weather.isLoaded && weather.updatedAtLabel.isNotEmpty()) {
                        val staleSuffix = if (weather.errorMessage != null) " • Cached" else ""
                        Text(
                            text = "• ${weather.updatedAtLabel}$staleSuffix",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                            ),
                            color = if (weather.errorMessage != null) palette.warning else palette.textTertiary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .testTag("weather_refresh_button")
                        .minimumInteractiveComponentSize()
                        .clickable { onRefresh() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (weather.isLoading) {
                        CircularProgressIndicator(
                            color = palette.accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh weather",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            if (weather.isLoaded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        WeatherConditionGlyph(
                            weatherCode = weather.weatherCode,
                            isDay = weather.isDay,
                            size = 52.dp,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = weather.displayTemp(useFahrenheit),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 40.sp,
                                    lineHeight = 42.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.textPrimary,
                            )
                            Text(
                                text = weather.conditionLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.5.sp,
                                ),
                                color = palette.accent,
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = weather.displayHighLow(useFahrenheit),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                            ),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "Feels ${weather.displayFeelsLike(useFahrenheit)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                            ),
                            color = palette.textTertiary,
                        )
                    }
                }

                // Breathable secondary telemetry row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    WeatherStatChip(Icons.Rounded.WaterDrop, "${weather.humidityPercent}%", "Humidity")
                    WeatherStatChip(Icons.Rounded.Air, "${weather.windKmh} km/h", "Wind")
                    Text(
                        text = "Forecast",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                        ),
                        color = palette.accent,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }

                if (expanded && weather.hourly.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.glassBorder.copy(alpha = 0.35f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        weather.hourly.take(5).forEach { item ->
                            HourlyMiniColumn(item = item, useFahrenheit = useFahrenheit)
                        }
                    }
                }
            } else if (weather.isLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircularProgressIndicator(
                        color = palette.accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Syncing…",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = palette.textSecondary,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = palette.warning,
                        modifier = Modifier.size(24.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offline",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                        )
                        Text(
                            text = weather.errorMessage ?: "Tap to retry",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .testTag("weather_retry_button")
                            .minimumInteractiveComponentSize()
                            .liquidAccentPill(active = true, strokeWidth = 1.dp)
                            .clickable { onRefresh() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Retry",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.accent,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full Forecast, Unit Toggle (°C/°F), and Live City Search Sheet backed by Open-Meteo Geocoding API.
 */
@Composable
fun AuraWeatherDetailSheet(
    weather: WeatherSnapshot,
    useFahrenheit: Boolean,
    searchQuery: String,
    searchResults: List<WeatherLocation>,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit,
    onSelectLocation: (WeatherLocation) -> Unit,
    onToggleUnit: () -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalAuraPalette.current

    OverlayBackdrop(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .testTag("weather_detail_sheet")
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .auraGlassSurface(cornerRadius = 28.dp, tier = AuraGlassTier.L4_MODAL, accentRim = true)
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "WEATHER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.6.sp,
                        ),
                        color = palette.accent,
                    )
                    Text(
                        text = if (weather.region.isNotBlank()) "${weather.locationName}, ${weather.region}" else weather.locationName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .testTag("weather_unit_toggle")
                            .minimumInteractiveComponentSize()
                            .liquidAccentPill(active = true, strokeWidth = 1.dp)
                            .clickable { onToggleUnit() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (useFahrenheit) "°F" else "°C",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
                            color = palette.accent,
                        )
                    }
                    IconButton(onClick = onRefresh, modifier = Modifier.testTag("weather_sheet_refresh")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh weather", tint = palette.textSecondary)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("weather_sheet_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.aura_cd_close), tint = palette.textSecondary)
                    }
                }
            }

            if (weather.isLoaded) {
                // Hero live readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        WeatherConditionGlyph(weatherCode = weather.weatherCode, isDay = weather.isDay, size = 72.dp)
                        Column {
                            Text(
                                text = weather.displayTemp(useFahrenheit),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 60.sp,
                                    lineHeight = 62.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.textPrimary,
                            )
                            Text(
                                text = weather.conditionLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                                color = palette.accent,
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(weather.displayHighLow(useFahrenheit), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = palette.textPrimary)
                        Text("Feels ${weather.displayFeelsLike(useFahrenheit)}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        if (weather.updatedAtLabel.isNotEmpty()) {
                            val staleTag = if (weather.errorMessage != null) " • Cached" else " • Open-Meteo"
                            Text(
                                text = "${weather.updatedAtLabel}$staleTag",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = if (weather.errorMessage != null) palette.warning else palette.textTertiary,
                            )
                        }
                    }
                }

                // 3-stat optical bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DetailMetricBox(Icons.Rounded.Thermostat, "Feels", weather.displayFeelsLike(useFahrenheit), Modifier.weight(1f))
                    DetailMetricBox(Icons.Rounded.WaterDrop, "Humidity", "${weather.humidityPercent}%", Modifier.weight(1f))
                    DetailMetricBox(Icons.Rounded.Air, "Wind", "${weather.windKmh} km/h", Modifier.weight(1f))
                }

                // Hourly forecast
                if (weather.hourly.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "HOURS",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, letterSpacing = 1.4.sp),
                            color = palette.textTertiary,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .auraGlassSurface(cornerRadius = 22.dp, strokeWidth = 0.9.dp)
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            weather.hourly.take(6).forEach { item ->
                                HourlyMiniColumn(item = item, useFahrenheit = useFahrenheit)
                            }
                        }
                    }
                }
            } else if (weather.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.accent)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .auraGlassSurface(cornerRadius = 20.dp, strokeWidth = 1.dp)
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Offline", style = MaterialTheme.typography.titleSmall, color = palette.warning)
                        Text(weather.errorMessage ?: "Tap to retry", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .liquidAccentPill(active = true, strokeWidth = 1.dp)
                            .clickable { onRefresh() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Retry", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = palette.accent)
                    }
                }
            }

            // Live City Search (Open-Meteo Geocoding)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "CITY",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, letterSpacing = 1.4.sp),
                    color = palette.textTertiary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                    Box(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                        if (searchQuery.isEmpty()) {
                            Text("Search city…", style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic), color = palette.textTertiary)
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val first = searchResults.firstOrNull()
                                    if (first != null) onSelectLocation(first) else onRefresh()
                                },
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier.testTag("weather_city_search_input").fillMaxWidth(),
                        )
                    }
                    if (isSearching) {
                        CircularProgressIndicator(
                            color = palette.accent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.padding(end = 10.dp).size(16.dp),
                        )
                    } else if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("weather_city_search_clear"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }

                if (searchResults.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        searchResults.forEach { city ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable { onSelectLocation(city) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(city.name, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text(city.region, style = MaterialTheme.typography.bodySmall, color = palette.textTertiary)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PRESET_CITIES.forEach { city ->
                        val active = city.name.equals(weather.locationName, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .then(
                                    if (active) Modifier.liquidAccentPill(active = true, strokeWidth = 1.dp)
                                    else Modifier.auraGlassSurface(cornerRadius = 999.dp, strokeWidth = 0.9.dp)
                                )
                                .clickable { onSelectLocation(city) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = if (active) palette.accent else palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStatChip(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String) {
    val palette = LocalAuraPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = label, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
        Text(value, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp), color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = palette.textTertiary)
    }
}

@Composable
private fun DetailMetricBox(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalAuraPalette.current
    Column(
        modifier = modifier
            .auraGlassSurface(cornerRadius = 18.dp, tier = AuraGlassTier.L1_TILE, strokeWidth = 0.9.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic, fontWeight = FontWeight.SemiBold), color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textTertiary)
    }
}

@Composable
private fun HourlyMiniColumn(item: HourlyForecastItem, useFahrenheit: Boolean) {
    val palette = LocalAuraPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = item.hourLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.5.sp),
            color = if (item.hourLabel == "Now") palette.accent else palette.textTertiary,
        )
        WeatherConditionGlyph(weatherCode = item.weatherCode, isDay = true, size = 28.dp)
        Text(
            text = "${convertTemp(item.tempC, useFahrenheit)}°",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
            color = palette.textPrimary,
        )
        if (item.precipChance > 0) {
            Text(
                text = "${item.precipChance}%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = palette.accent,
            )
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

/**
 * Custom luminous optical Canvas weather icon (Sun, Moon, Cloud, Rain, Snow, Storm).
 */
@Composable
fun WeatherConditionGlyph(
    weatherCode: Int,
    isDay: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAuraPalette.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        val isClear = weatherCode in 0..1
        val isPartly = weatherCode == 2
        val isRain = weatherCode in 51..67 || weatherCode in 80..82
        val isStorm = weatherCode in 95..99
        val isSnow = weatherCode in 71..77 || weatherCode in 85..86

        // Soft glowing sun / moon orb
        if (isClear || isPartly) {
            val orbCenter = if (isPartly) Offset(w * 0.62f, h * 0.36f) else Offset(cx, cy)
            val orbR = if (isPartly) w * 0.18f else w * 0.23f
            val coreColor = if (isDay) Color(0xFFFCD34D) else Color(0xFFE2E8F0)
            val glowColor = if (isDay) Color(0xFFF59E0B) else palette.accent

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.45f), Color.Transparent),
                    center = orbCenter,
                    radius = orbR * 2.1f,
                ),
                radius = orbR * 2.1f,
                center = orbCenter,
            )
            drawCircle(color = coreColor, radius = orbR, center = orbCenter)
            if (isDay && isClear) {
                for (i in 0 until 8) {
                    val a = (i * 45f) * PI.toFloat() / 180f
                    drawLine(
                        color = coreColor.copy(alpha = 0.85f),
                        start = Offset(orbCenter.x + cos(a) * orbR * 1.35f, orbCenter.y + sin(a) * orbR * 1.35f),
                        end = Offset(orbCenter.x + cos(a) * orbR * 1.65f, orbCenter.y + sin(a) * orbR * 1.65f),
                        strokeWidth = w * 0.05f,
                        cap = StrokeCap.Round,
                    )
                }
            } else if (!isDay && isClear) {
                drawCircle(
                    color = palette.bgMid,
                    radius = orbR * 0.82f,
                    center = Offset(orbCenter.x + orbR * 0.42f, orbCenter.y - orbR * 0.22f),
                )
            }
        }

        // Frosted optical cloud layer
        if (!isClear) {
            val cloudY = if (isRain || isStorm || isSnow) h * 0.48f else h * 0.56f
            val cloudBrush = Brush.verticalGradient(
                colors = listOf(Color(0xF5F8FAFC), Color(0xC2CBD5E1)),
                startY = cloudY - h * 0.20f,
                endY = cloudY + h * 0.16f,
            )
            drawCircle(cloudBrush, radius = w * 0.19f, center = Offset(w * 0.36f, cloudY))
            drawCircle(cloudBrush, radius = w * 0.23f, center = Offset(w * 0.52f, cloudY - h * 0.08f))
            drawCircle(cloudBrush, radius = w * 0.17f, center = Offset(w * 0.67f, cloudY + h * 0.01f))
            drawRoundRect(
                brush = cloudBrush,
                topLeft = Offset(w * 0.22f, cloudY - h * 0.02f),
                size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.18f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.09f),
            )
        }

        // Rain drops
        if (isRain || isStorm) {
            val dropColor = if (isStorm) Color(0xFF38BDF8) else palette.accent
            listOf(0.36f, 0.52f, 0.68f).forEachIndexed { idx, fx ->
                val y0 = h * (0.70f + (idx % 2) * 0.04f)
                drawLine(
                    color = dropColor,
                    start = Offset(w * fx, y0),
                    end = Offset(w * (fx - 0.05f), y0 + h * 0.14f),
                    strokeWidth = w * 0.048f,
                    cap = StrokeCap.Round,
                )
            }
        }

        // Snow dots
        if (isSnow) {
            listOf(0.36f, 0.52f, 0.67f).forEachIndexed { idx, fx ->
                drawCircle(
                    color = Color.White,
                    radius = w * 0.04f,
                    center = Offset(w * fx, h * (0.74f + (idx % 2) * 0.07f)),
                )
            }
        }
    }
}
