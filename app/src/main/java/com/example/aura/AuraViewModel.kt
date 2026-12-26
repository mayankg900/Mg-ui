package com.example.aura

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.appwidget.AppWidgetProviderInfo
import com.example.aura.bridge.AuraAppWidgetController
import com.example.aura.bridge.AuraSystemBridge
import com.example.aura.bridge.AvailableAppWidget
import com.example.aura.bridge.MAX_WIDGETS_PER_PAGE
import com.example.aura.bridge.PlacedAppWidget
import com.example.aura.data.AppCategory
import com.example.aura.data.AuraWeatherRepository
import com.example.aura.data.LauncherApp
import com.example.aura.data.LiveIslandTab
import com.example.aura.data.MOCK_TRACKS
import com.example.aura.data.PomodoroState
import com.example.aura.data.SpotlightCommand
import com.example.aura.data.SpotlightEngine
import com.example.aura.data.SystemStatus
import com.example.aura.data.WeatherLocation
import com.example.aura.data.WeatherSnapshot
import com.example.aura.ui.ClockWidgetStyle
import com.example.ui.theme.AuraPerfMode
import com.example.ui.theme.AuraThemeId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID

enum class SwipeDownAction(val id: String, val shortLabel: String) {
    SPOTLIGHT("spotlight", "Search"),
    CONTROLS("controls", "Controls"),
    OFF("off", "Off"),
}

data class FocusTask(
    val id: String,
    val title: String,
    val done: Boolean = false,
)

data class AuraUiState(
    val themeId: AuraThemeId = AuraThemeId.EMERALD_PRISM,
    val perfMode: AuraPerfMode = AuraPerfMode.ADRENO_308,
    val clockStyle: ClockWidgetStyle = ClockWidgetStyle.EDITORIAL,
    val bentoPage: Int = 0,
    val freeformEnabled: Boolean = true,
    val use24HourClock: Boolean = false,
    val showSeconds: Boolean = false,
    val zenMode: Boolean = false,
    val apps: List<LauncherApp> = emptyList(),
    val pinnedPackages: List<String> = emptyList(),
    val recentPackages: List<String> = emptyList(),
    val selectedCategory: AppCategory = AppCategory.ALL,
    val systemStatus: SystemStatus = SystemStatus(),
    val ramHistory: List<Float> = listOf(0.54f, 0.59f, 0.56f, 0.62f, 0.57f, 0.55f, 0.58f),
    val liveIslandExpanded: Boolean = false,
    val activeIslandTab: LiveIslandTab = LiveIslandTab.MEDIA,
    val trackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val mediaProgress: Float = 0.34f,
    val pomodoro: PomodoroState = PomodoroState(),
    val quickNote: String = "",
    val isScratchpadFocused: Boolean = false,
    val focusTasks: List<FocusTask> = emptyList(),
    val dailyGoalSprints: Int = 4,
    val todayCompletedSprints: Int = 0,
    val todayFocusMinutes: Int = 0,
    val sprintHistoryByDay: Map<String, Int> = emptyMap(),
    val spotlightOpen: Boolean = false,
    val spotlightQuery: String = "",
    val controlCenterOpen: Boolean = false,
    val widgetGalleryOpen: Boolean = false,
    val allAppsOpen: Boolean = false,
    val weatherSheetOpen: Boolean = false,
    val weather: WeatherSnapshot = WeatherSnapshot(),
    val useFahrenheit: Boolean = false,
    val citySearchQuery: String = "",
    val citySearchResults: List<WeatherLocation> = emptyList(),
    val citySearching: Boolean = false,
    val failsafeDrawerOpen: Boolean = false,
    val contextMenuApp: LauncherApp? = null,
    val widgetPageCount: Int = 1,
    val placedWidgets: List<PlacedAppWidget> = emptyList(),
    val widgetPickerOpen: Boolean = false,
    val widgetPickerTargetPage: Int = 0, // -1 = create new page
    val availableWidgets: List<AvailableAppWidget> = emptyList(),
    val widgetEditMode: Boolean = false,
    val hiddenPackages: Set<String> = emptySet(),
    val hasVaultPin: Boolean = false,
    val vaultOpen: Boolean = false,
    val vaultUnlocked: Boolean = false,
    val immersiveMode: Boolean = false,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.SPOTLIGHT,
    val mediaVolumePercent: Int = 50,
    val statusToast: String? = null,
    val toastActionLabel: String? = null,
    val activePackage: String = "com.mayank.tigerbeats",
)

class AuraViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("aura_desk_prefs", Context.MODE_PRIVATE)
    val bridge = AuraSystemBridge(application)
    val widgetController = AuraAppWidgetController(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<AuraUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var toastActionHandler: (() -> Unit)? = null
    private var pomodoroJob: Job? = null
    private var mediaJob: Job? = null
    private var citySearchJob: Job? = null
    private var lastAppsSignature: String = ""

    init {
        refreshAppsAndStatus(force = true)
        refreshWeather()
        startTelemetryLoop()
        startWeatherLoop()
    }

    private fun loadInitialState(): AuraUiState {
        val currentEpoch = 3
        val savedEpoch = prefs.getInt("design_epoch", 1)
        val migrated = savedEpoch < currentEpoch
        if (migrated) {
            prefs.edit()
                .putInt("design_epoch", currentEpoch)
                .putString("theme_id", AuraThemeId.EMERALD_PRISM.id)
                .putString("clock_style", ClockWidgetStyle.EDITORIAL.id)
                .apply()
        }
        val savedTheme = prefs.getString("theme_id", AuraThemeId.EMERALD_PRISM.id)
        val themeId = AuraThemeId.entries.firstOrNull { it.id == savedTheme } ?: AuraThemeId.EMERALD_PRISM
        val savedClock = prefs.getString("clock_style", ClockWidgetStyle.EDITORIAL.id)
        val clockStyle = ClockWidgetStyle.entries.firstOrNull { it.id == savedClock } ?: ClockWidgetStyle.EDITORIAL
        val savedPerf = prefs.getString("perf_mode", AuraPerfMode.ADRENO_308.id)
        val perfMode = AuraPerfMode.entries.firstOrNull { it.id == savedPerf } ?: AuraPerfMode.ADRENO_308
        val freeform = prefs.getBoolean("freeform", true)
        val use24h = prefs.getBoolean("use_24h", false)
        val showSeconds = prefs.getBoolean("show_seconds", false)
        val completedSessions = prefs.getInt("completed_sessions", 0)
        val presetMinutes = prefs.getInt("pomodoro_minutes", 25).coerceIn(5, 90)
        val savedPins = prefs.getString("pinned_packages", "")
            ?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        val savedRecents = prefs.getString("recent_packages", "")
            ?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        val savedNote = prefs.getString("quick_note", "") ?: ""
        val savedTasks = decodeFocusTasks(prefs.getString("focus_tasks_json", null))
        val dailyGoal = prefs.getInt("daily_goal_sprints", 4).coerceIn(1, 16)
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val lastFocusDay = prefs.getString("last_focus_day", todayKey) ?: todayKey
        val sprintHistory = decodeSprintHistory(prefs.getString("sprint_history_json", null)).toMutableMap()
        val todaySprints = if (lastFocusDay == todayKey) prefs.getInt("today_sprints", 0) else 0
        val todayMinutes = if (lastFocusDay == todayKey) prefs.getInt("today_focus_minutes", 0) else 0
        if (todaySprints > 0 && sprintHistory[todayKey] == null) {
            sprintHistory[todayKey] = todaySprints
        }
        if (lastFocusDay != todayKey) {
            prefs.edit()
                .putString("last_focus_day", todayKey)
                .putInt("today_sprints", 0)
                .putInt("today_focus_minutes", 0)
                .apply()
        }
        val weatherName = prefs.getString("weather_city", "Jodhpur") ?: "Jodhpur"
        val weatherRegion = prefs.getString("weather_region", "Rajasthan, IN") ?: "Rajasthan, IN"
        val weatherLat = prefs.getString("weather_lat", "26.2389")?.toDoubleOrNull() ?: 26.2389
        val weatherLon = prefs.getString("weather_lon", "73.0243")?.toDoubleOrNull() ?: 73.0243
        val useFahrenheit = prefs.getBoolean("use_fahrenheit", false)
        val savedWidgets = decodePlacedWidgets(prefs.getString("placed_widgets_json", null))
        val maxUsedPage = savedWidgets.maxOfOrNull { it.pageIndex } ?: 0
        val widgetPages = prefs.getInt("widget_page_count", 1).coerceAtLeast(maxUsedPage + 1).coerceIn(1, 6)
        val hiddenPkgs = prefs.getString("hidden_packages", "")
            ?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
        val hasPin = !prefs.getString("vault_pin_hash", null).isNullOrBlank()
        val immersive = prefs.getBoolean("immersive_mode", false)
        val savedSwipe = prefs.getString("swipe_down_action", SwipeDownAction.SPOTLIGHT.id)
        val swipeAction = SwipeDownAction.entries.firstOrNull { it.id == savedSwipe } ?: SwipeDownAction.SPOTLIGHT
        val cachedWeather = WeatherSnapshot.fromJsonString(prefs.getString("weather_cache_json", null))
        val initialWeather = if (cachedWeather != null && cachedWeather.locationName.equals(weatherName, ignoreCase = true)) {
            cachedWeather.copy(isLoading = false)
        } else {
            WeatherSnapshot(
                locationName = weatherName,
                region = weatherRegion,
                latitude = weatherLat,
                longitude = weatherLon,
                isLoading = true,
            )
        }
        return AuraUiState(
            themeId = themeId,
            perfMode = perfMode,
            clockStyle = clockStyle,
            freeformEnabled = freeform,
            use24HourClock = use24h,
            showSeconds = showSeconds,
            pinnedPackages = savedPins,
            recentPackages = savedRecents,
            quickNote = savedNote,
            focusTasks = savedTasks,
            dailyGoalSprints = dailyGoal,
            todayCompletedSprints = todaySprints,
            todayFocusMinutes = todayMinutes,
            sprintHistoryByDay = sprintHistory.toMap(),
            useFahrenheit = useFahrenheit,
            widgetPageCount = widgetPages,
            placedWidgets = savedWidgets,
            hiddenPackages = hiddenPkgs,
            hasVaultPin = hasPin,
            immersiveMode = immersive,
            swipeDownAction = swipeAction,
            mediaVolumePercent = bridge.getMediaVolumePercent(),
            weather = initialWeather,
            pomodoro = PomodoroState(
                presetMinutes = presetMinutes,
                totalSeconds = presetMinutes * 60,
                remainingSeconds = presetMinutes * 60,
                completedSessions = completedSessions,
            ),
        )
    }

    fun refreshAppsAndStatus(force: Boolean = false) {
        viewModelScope.launch {
            val (apps, status) = withContext(Dispatchers.IO) {
                bridge.loadApps() to bridge.getSystemStatus()
            }
            val sig = apps.joinToString("|") { it.packageName }
            _uiState.update { st ->
                val resolvedPins = if (st.pinnedPackages.isNotEmpty()) {
                    st.pinnedPackages.filter { pkg -> apps.any { it.packageName == pkg } }
                        .ifEmpty { apps.take(6).map { it.packageName } }
                } else {
                    apps.filter { it.pinned }.ifEmpty { apps.take(6) }.map { it.packageName }
                }
                val finalApps = if (force || sig != lastAppsSignature) {
                    lastAppsSignature = sig
                    apps.map { it.copy(pinned = it.packageName in resolvedPins) }
                } else {
                    st.apps
                }
                st.copy(
                    apps = finalApps,
                    pinnedPackages = resolvedPins,
                    systemStatus = status,
                    ramHistory = (st.ramHistory + status.ramRatio).takeLast(10),
                )
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                delay(20_000L)
                val status = withContext(Dispatchers.IO) { bridge.getSystemStatus() }
                _uiState.update { st ->
                    st.copy(
                        systemStatus = status,
                        ramHistory = (st.ramHistory + status.ramRatio).takeLast(10),
                    )
                }
            }
        }
    }

    private fun startWeatherLoop() {
        viewModelScope.launch {
            while (true) {
                delay(15 * 60_000L)
                refreshWeather(silent = true)
            }
        }
    }

    fun refreshWeather(silent: Boolean = false) {
        val current = _uiState.value.weather
        val location = WeatherLocation(
            name = current.locationName,
            region = current.region,
            latitude = current.latitude,
            longitude = current.longitude,
        )
        if (!silent) {
            _uiState.update { it.copy(weather = it.weather.copy(isLoading = true, errorMessage = null)) }
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { AuraWeatherRepository.fetchWeather(location) }
            result.onSuccess { snapshot ->
                prefs.edit().putString("weather_cache_json", snapshot.toJsonString()).apply()
                _uiState.update { it.copy(weather = snapshot) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        weather = it.weather.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Offline — tap to retry",
                        )
                    )
                }
            }
        }
    }

    fun selectWeatherLocation(location: WeatherLocation) {
        prefs.edit()
            .putString("weather_city", location.name)
            .putString("weather_region", location.region)
            .putString("weather_lat", location.latitude.toString())
            .putString("weather_lon", location.longitude.toString())
            .apply()
        _uiState.update {
            it.copy(
                citySearchQuery = "",
                citySearchResults = emptyList(),
                weather = WeatherSnapshot(
                    locationName = location.name,
                    region = location.region,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    isLoading = true,
                ),
            )
        }
        refreshWeather(silent = true)
        showToast("Weather set to ${location.name}")
    }

    fun setWeatherSheetOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                weatherSheetOpen = open,
                controlCenterOpen = if (open) false else it.controlCenterOpen,
                spotlightOpen = if (open) false else it.spotlightOpen,
                widgetGalleryOpen = if (open) false else it.widgetGalleryOpen,
                allAppsOpen = if (open) false else it.allAppsOpen,
                failsafeDrawerOpen = if (open) false else it.failsafeDrawerOpen,
                liveIslandExpanded = if (open) false else it.liveIslandExpanded,
                citySearchQuery = if (open) it.citySearchQuery else "",
                citySearchResults = if (open) it.citySearchResults else emptyList(),
                contextMenuApp = null,
            )
        }
    }

    fun toggleTemperatureUnit() {
        val next = !_uiState.value.useFahrenheit
        prefs.edit().putBoolean("use_fahrenheit", next).apply()
        _uiState.update { it.copy(useFahrenheit = next) }
        showToast(if (next) "Weather switched to °F" else "Weather switched to °C")
    }

    fun updateCitySearchQuery(query: String) {
        _uiState.update { it.copy(citySearchQuery = query) }
        citySearchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.update { it.copy(citySearchResults = emptyList(), citySearching = false) }
            return
        }
        citySearchJob = viewModelScope.launch {
            delay(320L)
            _uiState.update { it.copy(citySearching = true) }
            val result = withContext(Dispatchers.IO) { AuraWeatherRepository.searchCities(query) }
            _uiState.update {
                it.copy(
                    citySearchResults = result.getOrDefault(emptyList()),
                    citySearching = false,
                )
            }
        }
    }

    private fun syncMediaLoop(running: Boolean) {
        mediaJob?.cancel()
        if (!running) return
        mediaJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _uiState.update { st ->
                    if (!st.isPlaying) return@update st
                    val track = MOCK_TRACKS[st.trackIndex % MOCK_TRACKS.size]
                    val next = st.mediaProgress + (1f / track.durationSec.coerceAtLeast(1))
                    if (next >= 1f) {
                        st.copy(
                            trackIndex = (st.trackIndex + 1) % MOCK_TRACKS.size,
                            mediaProgress = 0f,
                        )
                    } else {
                        st.copy(mediaProgress = next)
                    }
                }
            }
        }
    }

    fun setTheme(themeId: AuraThemeId) {
        prefs.edit().putString("theme_id", themeId.id).apply()
        _uiState.update { it.copy(themeId = themeId) }
        showToast("Theme: ${themeId.displayName}")
    }

    fun setClockStyle(style: ClockWidgetStyle) {
        prefs.edit().putString("clock_style", style.id).apply()
        _uiState.update { it.copy(clockStyle = style) }
        showToast("Clock: ${style.label}")
    }

    fun cycleClockStyle() {
        val entries = ClockWidgetStyle.entries
        val next = entries[(entries.indexOf(_uiState.value.clockStyle) + 1) % entries.size]
        setClockStyle(next)
    }

    fun setBentoPage(page: Int) {
        _uiState.update { it.copy(bentoPage = page.coerceIn(0, 1)) }
    }

    fun setWidgetGalleryOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                widgetGalleryOpen = open,
                widgetPickerOpen = if (open) false else it.widgetPickerOpen,
                controlCenterOpen = if (open) false else it.controlCenterOpen,
                spotlightOpen = if (open) false else it.spotlightOpen,
                allAppsOpen = if (open) false else it.allAppsOpen,
                weatherSheetOpen = if (open) false else it.weatherSheetOpen,
                failsafeDrawerOpen = if (open) false else it.failsafeDrawerOpen,
                liveIslandExpanded = if (open) false else it.liveIslandExpanded,
                contextMenuApp = null,
            )
        }
    }

    fun openWidgetPicker(preferredWidgetPage: Int = 0) {
        val st = _uiState.value
        val clamped = preferredWidgetPage.coerceIn(0, (st.widgetPageCount - 1).coerceAtLeast(0))
        val countOnPage = st.placedWidgets.count { it.pageIndex == clamped }
        val autoTarget = if (countOnPage >= MAX_WIDGETS_PER_PAGE && st.widgetPageCount < 6) -1 else clamped
        _uiState.update {
            it.copy(
                widgetPickerOpen = true,
                widgetPickerTargetPage = autoTarget,
                widgetGalleryOpen = false,
                controlCenterOpen = false,
                spotlightOpen = false,
                allAppsOpen = false,
                weatherSheetOpen = false,
                failsafeDrawerOpen = false,
                liveIslandExpanded = false,
                contextMenuApp = null,
            )
        }
        viewModelScope.launch {
            val providers = withContext(Dispatchers.IO) { widgetController.loadAvailableWidgets() }
            _uiState.update { it.copy(availableWidgets = providers) }
        }
    }

    fun closeWidgetPicker() {
        _uiState.update { it.copy(widgetPickerOpen = false) }
    }

    fun setWidgetPickerTargetPage(targetPage: Int) {
        _uiState.update { it.copy(widgetPickerTargetPage = targetPage) }
    }

    fun addWidgetPage(): Int {
        var newIndex = _uiState.value.widgetPageCount - 1
        _uiState.update { st ->
            if (st.widgetPageCount >= 6) {
                showToast("Max 6 widget pages")
                return@update st
            }
            val nextCount = st.widgetPageCount + 1
            newIndex = nextCount - 1
            prefs.edit().putInt("widget_page_count", nextCount).apply()
            st.copy(widgetPageCount = nextCount)
        }
        return newIndex
    }

    fun removeEmptyWidgetPage(pageIdx: Int) {
        _uiState.update { st ->
            if (pageIdx <= 0 || st.widgetPageCount <= 1) return@update st
            if (st.placedWidgets.any { it.pageIndex == pageIdx }) return@update st
            val shifted = st.placedWidgets.map { w ->
                if (w.pageIndex > pageIdx) w.copy(pageIndex = w.pageIndex - 1) else w
            }
            val nextCount = (st.widgetPageCount - 1).coerceAtLeast(1)
            persistPlacedWidgets(shifted, nextCount)
            st.copy(widgetPageCount = nextCount, placedWidgets = shifted)
        }
    }

    fun toggleWidgetEditMode() {
        _uiState.update { it.copy(widgetEditMode = !it.widgetEditMode) }
    }

    fun commitPlacedWidget(appWidgetId: Int, provider: AppWidgetProviderInfo, requestedTargetPage: Int): Int {
        val label = runCatching { provider.loadLabel(getApplication<Application>().packageManager)?.toString() }
            .getOrNull().orEmpty().ifBlank { provider.provider.className.substringAfterLast('.') }
        var placedPage = 0
        var overflowed = false
        _uiState.update { st ->
            var nextCount = st.widgetPageCount
            val desiredPage = if (requestedTargetPage == -1 || requestedTargetPage >= nextCount) {
                if (nextCount < 6) {
                    nextCount += 1
                    nextCount - 1
                } else {
                    nextCount - 1
                }
            } else {
                requestedTargetPage.coerceIn(0, nextCount - 1)
            }
            val targetCount = st.placedWidgets.count { it.pageIndex == desiredPage }
            placedPage = if (targetCount >= MAX_WIDGETS_PER_PAGE && nextCount < 6) {
                nextCount += 1
                overflowed = true
                nextCount - 1
            } else {
                desiredPage
            }
            val density = getApplication<Application>().resources.displayMetrics.density.coerceAtLeast(1f)
            val estHeight = (provider.minHeight / density).toInt().coerceIn(160, 320)
            val newWidget = PlacedAppWidget(
                appWidgetId = appWidgetId,
                providerComponent = provider.provider.flattenToString(),
                label = label,
                pageIndex = placedPage,
                fullWidth = false,
                heightDp = if (estHeight <= 170) 160 else if (estHeight <= 250) 220 else 300,
            )
            val updated = st.placedWidgets + newWidget
            persistPlacedWidgets(updated, nextCount)
            st.copy(
                widgetPageCount = nextCount,
                placedWidgets = updated,
                widgetPickerOpen = false,
            )
        }
        showToast(if (overflowed) "Page full — added to new page" else "Added $label")
        return placedPage
    }

    fun removePlacedWidget(appWidgetId: Int) {
        widgetController.deleteWidgetId(appWidgetId)
        _uiState.update { st ->
            val updated = st.placedWidgets.filterNot { it.appWidgetId == appWidgetId }
            persistPlacedWidgets(updated, st.widgetPageCount)
            st.copy(placedWidgets = updated, widgetEditMode = if (updated.isEmpty()) false else st.widgetEditMode)
        }
        showToast("Widget removed")
    }

    fun moveWidgetToPage(appWidgetId: Int, delta: Int): Int {
        var newPage = 0
        _uiState.update { st ->
            val target = st.placedWidgets.firstOrNull { it.appWidgetId == appWidgetId } ?: return@update st
            var nextCount = st.widgetPageCount
            val desired = (target.pageIndex + delta).coerceAtLeast(0)
            if (desired >= nextCount) {
                if (nextCount >= 6) {
                    showToast("Max 6 widget pages")
                    return@update st
                }
                nextCount = desired + 1
            }
            newPage = desired
            val updated = st.placedWidgets.map {
                if (it.appWidgetId == appWidgetId) it.copy(pageIndex = desired) else it
            }
            persistPlacedWidgets(updated, nextCount)
            st.copy(widgetPageCount = nextCount, placedWidgets = updated)
        }
        showToast("Moved to Widgets ${newPage + 1}")
        return newPage
    }

    fun toggleWidgetWidth(appWidgetId: Int) {
        _uiState.update { st ->
            val updated = st.placedWidgets.map {
                if (it.appWidgetId == appWidgetId) it.copy(fullWidth = !it.fullWidth) else it
            }
            persistPlacedWidgets(updated, st.widgetPageCount)
            st.copy(placedWidgets = updated)
        }
    }

    fun cycleWidgetHeight(appWidgetId: Int) {
        _uiState.update { st ->
            val updated = st.placedWidgets.map { w ->
                if (w.appWidgetId != appWidgetId) w
                else {
                    val nextH = when {
                        w.heightDp <= 170 -> 230
                        w.heightDp <= 250 -> 320
                        else -> 160
                    }
                    w.copy(heightDp = nextH)
                }
            }
            persistPlacedWidgets(updated, st.widgetPageCount)
            st.copy(placedWidgets = updated)
        }
    }

    private fun persistPlacedWidgets(widgets: List<PlacedAppWidget>, pageCount: Int) {
        val arr = JSONArray()
        widgets.forEach { w ->
            arr.put(
                JSONObject()
                    .put("id", w.appWidgetId)
                    .put("component", w.providerComponent)
                    .put("label", w.label)
                    .put("page", w.pageIndex)
                    .put("full", w.fullWidth)
                    .put("h", w.heightDp)
            )
        }
        prefs.edit()
            .putInt("widget_page_count", pageCount)
            .putString("placed_widgets_json", arr.toString())
            .apply()
    }

    private fun decodePlacedWidgets(raw: String?): List<PlacedAppWidget> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", -1)
                    val comp = obj.optString("component").ifBlank { continue }
                    if (id < 0) continue
                    add(
                        PlacedAppWidget(
                            appWidgetId = id,
                            providerComponent = comp,
                            label = obj.optString("label", "Widget"),
                            pageIndex = obj.optInt("page", 0).coerceAtLeast(0),
                            fullWidth = obj.optBoolean("full", false),
                            heightDp = obj.optInt("h", 220).coerceIn(140, 420),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun setPerfMode(mode: AuraPerfMode) {
        prefs.edit().putString("perf_mode", mode.id).apply()
        _uiState.update { it.copy(perfMode = mode) }
        showToast(mode.label)
    }

    fun toggleFreeform() {
        val next = !_uiState.value.freeformEnabled
        prefs.edit().putBoolean("freeform", next).apply()
        _uiState.update { it.copy(freeformEnabled = next) }
        showToast(if (next) "Nougat Freeform Window Mode ON" else "Fullscreen Launch Mode")
    }

    fun toggle24HourClock() {
        val next = !_uiState.value.use24HourClock
        prefs.edit().putBoolean("use_24h", next).apply()
        _uiState.update { it.copy(use24HourClock = next) }
        showToast(if (next) "24-hour clock enabled" else "12-hour clock enabled")
    }

    fun toggleShowSeconds() {
        val next = !_uiState.value.showSeconds
        prefs.edit().putBoolean("show_seconds", next).apply()
        _uiState.update { it.copy(showSeconds = next) }
    }

    fun toggleZenMode() {
        _uiState.update {
            it.copy(
                zenMode = !it.zenMode,
                liveIslandExpanded = false,
                controlCenterOpen = false,
                spotlightOpen = false,
                widgetGalleryOpen = false,
                weatherSheetOpen = false,
                failsafeDrawerOpen = false,
                allAppsOpen = false,
                contextMenuApp = null,
            )
        }
    }

    fun selectCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleLiveIsland() {
        _uiState.update { it.copy(liveIslandExpanded = !it.liveIslandExpanded) }
    }

    fun setLiveIslandTab(tab: LiveIslandTab) {
        _uiState.update { it.copy(activeIslandTab = tab, liveIslandExpanded = true) }
    }

    fun togglePlayPause() {
        val next = !_uiState.value.isPlaying
        bridge.dispatchMediaKey(android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        _uiState.update { it.copy(isPlaying = next) }
        syncMediaLoop(next)
    }

    fun seekMedia(progress: Float) {
        _uiState.update { it.copy(mediaProgress = progress.coerceIn(0f, 1f)) }
    }

    fun nextTrack() {
        bridge.dispatchMediaKey(android.view.KeyEvent.KEYCODE_MEDIA_NEXT)
        _uiState.update {
            it.copy(
                trackIndex = (it.trackIndex + 1) % MOCK_TRACKS.size,
                mediaProgress = 0f,
                isPlaying = true,
            )
        }
        syncMediaLoop(true)
    }

    fun prevTrack() {
        bridge.dispatchMediaKey(android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        _uiState.update {
            it.copy(
                trackIndex = (it.trackIndex - 1 + MOCK_TRACKS.size) % MOCK_TRACKS.size,
                mediaProgress = 0f,
                isPlaying = true,
            )
        }
        syncMediaLoop(true)
    }

    fun setMediaVolume(percent: Int) {
        val applied = bridge.setMediaVolumePercent(percent)
        _uiState.update { it.copy(mediaVolumePercent = applied) }
    }

    fun exportBackupJson(): String {
        val st = _uiState.value
        val tasksArr = JSONArray().apply {
            st.focusTasks.forEach { t ->
                put(JSONObject().put("id", t.id).put("title", t.title).put("done", t.done))
            }
        }
        val sprintObj = JSONObject().apply {
            st.sprintHistoryByDay.forEach { (k, v) -> put(k, v) }
        }
        val pinsArr = JSONArray().apply { st.pinnedPackages.forEach { put(it) } }
        val hiddenArr = JSONArray().apply { st.hiddenPackages.forEach { put(it) } }
        return JSONObject()
            .put("aura_backup_version", 1)
            .put("theme_id", st.themeId.id)
            .put("perf_mode", st.perfMode.id)
            .put("clock_style", st.clockStyle.id)
            .put("freeform", st.freeformEnabled)
            .put("use_24h", st.use24HourClock)
            .put("immersive_mode", st.immersiveMode)
            .put("swipe_down_action", st.swipeDownAction.id)
            .put("daily_goal_sprints", st.dailyGoalSprints)
            .put("use_fahrenheit", st.useFahrenheit)
            .put("quick_note", st.quickNote)
            .put("weather_city", st.weather.locationName)
            .put("weather_region", st.weather.region)
            .put("weather_lat", st.weather.latitude)
            .put("weather_lon", st.weather.longitude)
            .put("focus_tasks", tasksArr)
            .put("sprint_history", sprintObj)
            .put("pinned_packages", pinsArr)
            .put("hidden_packages", hiddenArr)
            .toString(2)
    }

    fun importBackupJson(raw: String): Result<String> = runCatching {
        val obj = JSONObject(raw)
        if (!obj.has("aura_backup_version")) error("Invalid backup file")
        val theme = AuraThemeId.entries.firstOrNull { it.id == obj.optString("theme_id") } ?: _uiState.value.themeId
        val perf = AuraPerfMode.entries.firstOrNull { it.id == obj.optString("perf_mode") } ?: _uiState.value.perfMode
        val clock = ClockWidgetStyle.entries.firstOrNull { it.id == obj.optString("clock_style") } ?: _uiState.value.clockStyle
        val swipe = SwipeDownAction.entries.firstOrNull { it.id == obj.optString("swipe_down_action") } ?: _uiState.value.swipeDownAction
        val freeform = obj.optBoolean("freeform", _uiState.value.freeformEnabled)
        val use24h = obj.optBoolean("use_24h", _uiState.value.use24HourClock)
        val immersive = obj.optBoolean("immersive_mode", _uiState.value.immersiveMode)
        val goal = obj.optInt("daily_goal_sprints", _uiState.value.dailyGoalSprints).coerceIn(1, 16)
        val useF = obj.optBoolean("use_fahrenheit", _uiState.value.useFahrenheit)
        val note = obj.optString("quick_note", "")

        val tasksArr = obj.optJSONArray("focus_tasks")
        val tasks = buildList {
            if (tasksArr != null) {
                for (i in 0 until tasksArr.length()) {
                    val tObj = tasksArr.optJSONObject(i) ?: continue
                    val id = tObj.optString("id").ifBlank { UUID.randomUUID().toString() }
                    val title = tObj.optString("title").ifBlank { continue }
                    add(FocusTask(id = id, title = title, done = tObj.optBoolean("done", false)))
                }
            }
        }
        val historyObj = obj.optJSONObject("sprint_history")
        val history = buildMap {
            if (historyObj != null) {
                val keys = historyObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = historyObj.optInt(k, 0)
                    if (v > 0) put(k, v)
                }
            }
        }
        val pinsArr = obj.optJSONArray("pinned_packages")
        val pins = buildList {
            if (pinsArr != null) {
                for (i in 0 until pinsArr.length()) {
                    val p = pinsArr.optString(i)
                    if (p.isNotBlank()) add(p)
                }
            }
        }
        val hiddenArr = obj.optJSONArray("hidden_packages")
        val hidden = buildSet {
            if (hiddenArr != null) {
                for (i in 0 until hiddenArr.length()) {
                    val p = hiddenArr.optString(i)
                    if (p.isNotBlank()) add(p)
                }
            }
        }
        val city = obj.optString("weather_city", _uiState.value.weather.locationName)
        val region = obj.optString("weather_region", _uiState.value.weather.region)
        val lat = obj.optDouble("weather_lat", _uiState.value.weather.latitude)
        val lon = obj.optDouble("weather_lon", _uiState.value.weather.longitude)

        prefs.edit()
            .putString("theme_id", theme.id)
            .putString("perf_mode", perf.id)
            .putString("clock_style", clock.id)
            .putBoolean("freeform", freeform)
            .putBoolean("use_24h", use24h)
            .putBoolean("immersive_mode", immersive)
            .putString("swipe_down_action", swipe.id)
            .putInt("daily_goal_sprints", goal)
            .putBoolean("use_fahrenheit", useF)
            .putString("quick_note", note)
            .putString("weather_city", city)
            .putString("weather_region", region)
            .putString("weather_lat", lat.toString())
            .putString("weather_lon", lon.toString())
            .putString("pinned_packages", pins.joinToString(","))
            .putString("hidden_packages", hidden.joinToString(","))
            .apply()
        persistFocusTasks(tasks)
        persistSprintHistory(pruneSprintHistory(history))

        _uiState.update { st ->
            st.copy(
                themeId = theme,
                perfMode = perf,
                clockStyle = clock,
                freeformEnabled = freeform,
                use24HourClock = use24h,
                immersiveMode = immersive,
                swipeDownAction = swipe,
                dailyGoalSprints = goal,
                useFahrenheit = useF,
                quickNote = note,
                focusTasks = tasks,
                sprintHistoryByDay = pruneSprintHistory(history),
                pinnedPackages = pins.ifEmpty { st.pinnedPackages },
                hiddenPackages = hidden,
                weather = st.weather.copy(locationName = city, region = region, latitude = lat, longitude = lon),
            )
        }
        refreshWeather(silent = true)
        "Backup restored"
    }

    fun setPomodoroPreset(minutes: Int) {
        pomodoroJob?.cancel()
        val m = minutes.coerceIn(5, 90)
        prefs.edit().putInt("pomodoro_minutes", m).apply()
        _uiState.update {
            it.copy(
                pomodoro = it.pomodoro.copy(
                    presetMinutes = m,
                    totalSeconds = m * 60,
                    remainingSeconds = m * 60,
                    isRunning = false,
                )
            )
        }
        showToast("Focus sprint set to $m min")
    }

    fun togglePomodoro() {
        val currentlyRunning = _uiState.value.pomodoro.isRunning
        if (currentlyRunning) {
            pomodoroJob?.cancel()
            _uiState.update { it.copy(pomodoro = it.pomodoro.copy(isRunning = false)) }
        } else {
            _uiState.update {
                val p = if (it.pomodoro.remainingSeconds <= 0) {
                    it.pomodoro.copy(remainingSeconds = it.pomodoro.totalSeconds, isRunning = true)
                } else {
                    it.pomodoro.copy(isRunning = true)
                }
                it.copy(pomodoro = p)
            }
            pomodoroJob?.cancel()
            pomodoroJob = viewModelScope.launch {
                while (true) {
                    delay(1_000L)
                    var finished = false
                    _uiState.update { st ->
                        if (!st.pomodoro.isRunning) return@update st
                        val next = st.pomodoro.remainingSeconds - 1
                        if (next <= 0) {
                            finished = true
                            val newCount = st.pomodoro.completedSessions + 1
                            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            val newTodaySprints = st.todayCompletedSprints + 1
                            val newTodayMins = st.todayFocusMinutes + st.pomodoro.presetMinutes
                            val updatedHistory = pruneSprintHistory(st.sprintHistoryByDay + (todayKey to newTodaySprints))
                            persistSprintHistory(updatedHistory)
                            prefs.edit()
                                .putInt("completed_sessions", newCount)
                                .putString("last_focus_day", todayKey)
                                .putInt("today_sprints", newTodaySprints)
                                .putInt("today_focus_minutes", newTodayMins)
                                .apply()
                            st.copy(
                                todayCompletedSprints = newTodaySprints,
                                todayFocusMinutes = newTodayMins,
                                sprintHistoryByDay = updatedHistory,
                                pomodoro = st.pomodoro.copy(
                                    remainingSeconds = 0,
                                    isRunning = false,
                                    completedSessions = newCount,
                                )
                            )
                        } else {
                            st.copy(pomodoro = st.pomodoro.copy(remainingSeconds = next))
                        }
                    }
                    if (finished) {
                        showToast("Sprint done • 5m break")
                        break
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        pomodoroJob?.cancel()
        val mins = _uiState.value.pomodoro.presetMinutes
        _uiState.update {
            it.copy(
                pomodoro = it.pomodoro.copy(
                    remainingSeconds = it.pomodoro.totalSeconds,
                    isRunning = false,
                )
            )
        }
        showToast("Pomodoro reset to $mins:00")
    }

    fun updateQuickNote(text: String) {
        prefs.edit().putString("quick_note", text).apply()
        _uiState.update { it.copy(quickNote = text) }
    }

    fun clearQuickNote() {
        val previous = _uiState.value.quickNote
        if (previous.isEmpty()) return
        prefs.edit().putString("quick_note", "").apply()
        _uiState.update { it.copy(quickNote = "") }
        showToast("Note cleared", actionLabel = "Undo") {
            updateQuickNote(previous)
        }
    }

    fun setScratchpadFocused(focused: Boolean) {
        _uiState.update { it.copy(isScratchpadFocused = focused) }
    }

    fun addFocusTask(title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        val newTask = FocusTask(id = UUID.randomUUID().toString(), title = clean, done = false)
        _uiState.update { st ->
            val updated = listOf(newTask) + st.focusTasks
            persistFocusTasks(updated)
            st.copy(focusTasks = updated)
        }
    }

    fun toggleFocusTask(id: String) {
        _uiState.update { st ->
            val updated = st.focusTasks.map { if (it.id == id) it.copy(done = !it.done) else it }
            persistFocusTasks(updated)
            st.copy(focusTasks = updated)
        }
    }

    fun deleteFocusTask(id: String) {
        val snapshot = _uiState.value.focusTasks
        val removed = snapshot.firstOrNull { it.id == id } ?: return
        _uiState.update { st ->
            val updated = st.focusTasks.filterNot { it.id == id }
            persistFocusTasks(updated)
            st.copy(focusTasks = updated)
        }
        showToast("Deleted \"${removed.title.take(18)}\"", actionLabel = "Undo") {
            _uiState.update { st ->
                persistFocusTasks(snapshot)
                st.copy(focusTasks = snapshot)
            }
        }
    }

    fun clearCompletedTasks() {
        val snapshot = _uiState.value.focusTasks
        val updated = snapshot.filterNot { it.done }
        if (updated.size == snapshot.size) return
        _uiState.update { st ->
            persistFocusTasks(updated)
            st.copy(focusTasks = updated)
        }
        showToast("Cleared completed", actionLabel = "Undo") {
            _uiState.update { st ->
                persistFocusTasks(snapshot)
                st.copy(focusTasks = snapshot)
            }
        }
    }

    fun adjustDailyGoal(delta: Int) {
        _uiState.update { st ->
            val next = (st.dailyGoalSprints + delta).coerceIn(1, 16)
            prefs.edit().putInt("daily_goal_sprints", next).apply()
            st.copy(dailyGoalSprints = next)
        }
    }

    private fun persistFocusTasks(tasks: List<FocusTask>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("done", t.done)
            )
        }
        prefs.edit().putString("focus_tasks_json", arr.toString()).apply()
    }

    private fun persistSprintHistory(history: Map<String, Int>) {
        val obj = JSONObject()
        history.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString("sprint_history_json", obj.toString()).apply()
    }

    private fun decodeSprintHistory(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optInt(k, 0)
                    if (v > 0) put(k, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun pruneSprintHistory(history: Map<String, Int>): Map<String, Int> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -29)
        val cutoff = fmt.format(cal.time)
        return history.filterKeys { it >= cutoff }
    }

    private fun decodeFocusTasks(raw: String?): List<FocusTask> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").ifBlank { continue }
                    val title = obj.optString("title").ifBlank { continue }
                    add(FocusTask(id = id, title = title, done = obj.optBoolean("done", false)))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun togglePinToDock(app: LauncherApp) {
        _uiState.update { st ->
            val current = st.pinnedPackages.toMutableList()
            val added: Boolean
            if (app.packageName in current) {
                if (current.size <= 1) {
                    showToast("Keep at least 1 app pinned to Dock")
                    return@update st
                }
                current.remove(app.packageName)
                added = false
            } else {
                if (current.size >= 6) {
                    current.removeAt(current.lastIndex)
                }
                current.add(app.packageName)
                added = true
            }
            prefs.edit().putString("pinned_packages", current.joinToString(",")).apply()
            showToast(if (added) "Pinned ${app.label} to Dock" else "Unpinned ${app.label} from Dock")
            st.copy(
                pinnedPackages = current,
                apps = st.apps.map { it.copy(pinned = it.packageName in current) },
                contextMenuApp = null,
            )
        }
    }

    fun openContextMenu(app: LauncherApp?) {
        _uiState.update { it.copy(contextMenuApp = app) }
    }

    fun openAppInfo(app: LauncherApp) {
        _uiState.update { it.copy(contextMenuApp = null) }
        val ok = if (app.isRealInstalled) bridge.openAppInfo(app.packageName) else false
        showToast(if (ok) "Opening ${app.label} info" else "App info unavailable")
    }

    fun setSpotlightOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                spotlightOpen = open,
                spotlightQuery = if (open) it.spotlightQuery else "",
                controlCenterOpen = if (open) false else it.controlCenterOpen,
                allAppsOpen = if (open) false else it.allAppsOpen,
                weatherSheetOpen = if (open) false else it.weatherSheetOpen,
                widgetGalleryOpen = if (open) false else it.widgetGalleryOpen,
                failsafeDrawerOpen = if (open) false else it.failsafeDrawerOpen,
                liveIslandExpanded = if (open) false else it.liveIslandExpanded,
                contextMenuApp = null,
            )
        }
    }

    fun updateSpotlightQuery(query: String) {
        _uiState.update { it.copy(spotlightQuery = query) }
    }

    fun executeSpotlightCommand(cmd: SpotlightCommand) {
        _uiState.update { it.copy(spotlightOpen = false, spotlightQuery = "") }
        when (cmd) {
            is SpotlightCommand.ThemeSwitch -> setTheme(cmd.themeId)
            is SpotlightCommand.AddTask -> {
                addFocusTask(cmd.taskTitle)
                showToast("Task added")
            }
            SpotlightCommand.ToggleFreeform -> toggleFreeform()
            SpotlightCommand.ToggleZen -> toggleZenMode()
            SpotlightCommand.Toggle24h -> toggle24HourClock()
            SpotlightCommand.StartPomodoro -> {
                setLiveIslandTab(LiveIslandTab.FOCUS)
                togglePomodoro()
            }
            SpotlightCommand.ResetPomodoro -> resetPomodoro()
            SpotlightCommand.OpenWeather -> setWeatherSheetOpen(true)
            SpotlightCommand.TrimRam -> clearIconCache()
            SpotlightCommand.OpenSettings -> openAndroidSettings()
            SpotlightCommand.OpenWifi -> openWifiSettings()
            SpotlightCommand.OpenHome -> openHomeSettings()
            SpotlightCommand.OpenFailsafe -> setFailsafeDrawerOpen(true)
            SpotlightCommand.OpenVault -> openVault()
            SpotlightCommand.ToggleImmersive -> toggleImmersiveMode()
        }
    }

    fun openVault() {
        _uiState.update {
            it.copy(
                vaultOpen = true,
                vaultUnlocked = false,
                spotlightOpen = false,
                controlCenterOpen = false,
                allAppsOpen = false,
                weatherSheetOpen = false,
                widgetGalleryOpen = false,
                widgetPickerOpen = false,
                failsafeDrawerOpen = false,
                liveIslandExpanded = false,
                contextMenuApp = null,
            )
        }
    }

    fun closeVault() {
        _uiState.update { it.copy(vaultOpen = false, vaultUnlocked = false) }
    }

    fun setVaultPin(pin: String) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val saltHex = saltBytes.joinToString("") { "%02x".format(it) }
        val hashHex = sha256Hex("$saltHex:$pin")
        prefs.edit()
            .putString("vault_pin_salt", saltHex)
            .putString("vault_pin_hash", hashHex)
            .apply()
        _uiState.update { it.copy(hasVaultPin = true, vaultUnlocked = true) }
        showToast("Vault PIN saved")
    }

    fun verifyVaultPin(pin: String): Boolean {
        val saltHex = prefs.getString("vault_pin_salt", null) ?: return false
        val savedHash = prefs.getString("vault_pin_hash", null) ?: return false
        val candidate = sha256Hex("$saltHex:$pin")
        val ok = candidate == savedHash
        if (ok) {
            _uiState.update { it.copy(vaultUnlocked = true) }
        }
        return ok
    }

    fun resetVaultPin() {
        prefs.edit().remove("vault_pin_salt").remove("vault_pin_hash").apply()
        _uiState.update { it.copy(hasVaultPin = false, vaultUnlocked = false) }
    }

    fun toggleHideInVault(app: LauncherApp) {
        val currentlyHidden = app.packageName in _uiState.value.hiddenPackages
        _uiState.update { st ->
            val updated = if (currentlyHidden) st.hiddenPackages - app.packageName else st.hiddenPackages + app.packageName
            prefs.edit().putString("hidden_packages", updated.joinToString(",")).apply()
            st.copy(hiddenPackages = updated, contextMenuApp = null)
        }
        showToast(if (currentlyHidden) "${app.label} unhidden" else "${app.label} moved to Vault")
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun toggleImmersiveMode() {
        val next = !_uiState.value.immersiveMode
        prefs.edit().putBoolean("immersive_mode", next).apply()
        _uiState.update { it.copy(immersiveMode = next) }
        showToast(if (next) "Immersive ON" else "System bars shown")
    }

    fun cycleSwipeDownAction() {
        val entries = SwipeDownAction.entries
        val next = entries[(entries.indexOf(_uiState.value.swipeDownAction) + 1) % entries.size]
        prefs.edit().putString("swipe_down_action", next.id).apply()
        _uiState.update { it.copy(swipeDownAction = next) }
        showToast("Swipe ↓: ${next.shortLabel}")
    }

    fun searchWeb(query: String) {
        _uiState.update { it.copy(spotlightOpen = false, spotlightQuery = "") }
        val ok = bridge.openWebSearch(query)
        if (!ok) showToast("Browser unavailable")
    }

    fun setControlCenterOpen(open: Boolean) {
        val currentVol = if (open) bridge.getMediaVolumePercent() else _uiState.value.mediaVolumePercent
        _uiState.update {
            it.copy(
                controlCenterOpen = open,
                mediaVolumePercent = currentVol,
                spotlightOpen = if (open) false else it.spotlightOpen,
                allAppsOpen = if (open) false else it.allAppsOpen,
                weatherSheetOpen = if (open) false else it.weatherSheetOpen,
                widgetGalleryOpen = if (open) false else it.widgetGalleryOpen,
                failsafeDrawerOpen = if (open) false else it.failsafeDrawerOpen,
                liveIslandExpanded = if (open) false else it.liveIslandExpanded,
                contextMenuApp = null,
            )
        }
    }

    fun setAllAppsOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                allAppsOpen = open,
                spotlightOpen = if (open) false else it.spotlightOpen,
                controlCenterOpen = if (open) false else it.controlCenterOpen,
                weatherSheetOpen = if (open) false else it.weatherSheetOpen,
                widgetGalleryOpen = if (open) false else it.widgetGalleryOpen,
                failsafeDrawerOpen = if (open) false else it.failsafeDrawerOpen,
                liveIslandExpanded = if (open) false else it.liveIslandExpanded,
                contextMenuApp = null,
            )
        }
    }

    fun setFailsafeDrawerOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                failsafeDrawerOpen = open,
                controlCenterOpen = if (open) false else it.controlCenterOpen,
                spotlightOpen = if (open) false else it.spotlightOpen,
                allAppsOpen = if (open) false else it.allAppsOpen,
                weatherSheetOpen = if (open) false else it.weatherSheetOpen,
                widgetGalleryOpen = if (open) false else it.widgetGalleryOpen,
                liveIslandExpanded = if (open) false else it.liveIslandExpanded,
                contextMenuApp = null,
            )
        }
    }

    fun launchApp(app: LauncherApp, forceFreeform: Boolean? = null) {
        val useFreeform = forceFreeform ?: _uiState.value.freeformEnabled
        val updatedRecents = (listOf(app.packageName) + _uiState.value.recentPackages)
            .distinct()
            .take(4)
        prefs.edit().putString("recent_packages", updatedRecents.joinToString(",")).apply()

        _uiState.update {
            it.copy(
                activePackage = app.packageName,
                recentPackages = updatedRecents,
                spotlightOpen = false,
                spotlightQuery = "",
                allAppsOpen = false,
                weatherSheetOpen = false,
                widgetGalleryOpen = false,
                controlCenterOpen = false,
                failsafeDrawerOpen = false,
                liveIslandExpanded = false,
                contextMenuApp = null,
            )
        }
        val launched = if (app.isRealInstalled) {
            bridge.launchApp(app.packageName, useFreeform)
        } else {
            false
        }
        val msg = when {
            launched && useFreeform -> "Launched ${app.label} (Freeform)"
            launched -> "Launched ${app.label}"
            useFreeform -> "[Desk] ${app.label} • Freeform Window"
            else -> "[Desk] ${app.label}"
        }
        showToast(msg)
    }

    fun launchTopSpotlightMatch(): Boolean {
        val q = _uiState.value.spotlightQuery.trim()
        val cmd = SpotlightEngine.matchCommands(q).firstOrNull()
        val hidden = _uiState.value.hiddenPackages
        val app = _uiState.value.apps.firstOrNull {
            val lq = q.lowercase()
            it.packageName !in hidden &&
                (lq.isEmpty() || it.label.lowercase().contains(lq) || it.category.label.lowercase().contains(lq))
        }
        return when {
            cmd is SpotlightCommand.AddTask -> {
                executeSpotlightCommand(cmd)
                true
            }
            app != null -> {
                launchApp(app)
                true
            }
            cmd != null -> {
                executeSpotlightCommand(cmd)
                true
            }
            else -> false
        }
    }

    fun openAndroidSettings() {
        val ok = bridge.openSystemSettings()
        showToast(if (ok) "Opening Android Settings" else "Settings unavailable")
    }

    fun openWifiSettings() {
        val ok = bridge.openWifiSettings()
        showToast(if (ok) "Opening Wi-Fi Settings" else "Wi-Fi settings unavailable")
    }

    fun openDisplaySettings() {
        val ok = bridge.openDisplaySettings()
        showToast(if (ok) "Opening Display Settings" else "Display settings unavailable")
    }

    fun openSoundSettings() {
        val ok = bridge.openSoundSettings()
        showToast(if (ok) "Opening Sound Settings" else "Sound settings unavailable")
    }

    fun openHomeSettings() {
        val ok = bridge.openHomeSettings()
        showToast(if (ok) "Opening Default Home Picker" else "Home picker unavailable")
    }

    fun clearIconCache() {
        bridge.evictIconCache()
        refreshAppsAndStatus(force = true)
        showToast("Icon cache cleared • RAM refreshed")
    }

    fun handleBackPressed(): Boolean {
        val st = _uiState.value
        return when {
            st.contextMenuApp != null -> {
                openContextMenu(null)
                true
            }
            st.weatherSheetOpen -> {
                setWeatherSheetOpen(false)
                true
            }
            st.failsafeDrawerOpen -> {
                setFailsafeDrawerOpen(false)
                true
            }
            st.vaultOpen -> {
                closeVault()
                true
            }
            st.widgetPickerOpen -> {
                closeWidgetPicker()
                true
            }
            st.widgetEditMode -> {
                toggleWidgetEditMode()
                true
            }
            st.widgetGalleryOpen -> {
                setWidgetGalleryOpen(false)
                true
            }
            st.spotlightOpen -> {
                setSpotlightOpen(false)
                true
            }
            st.controlCenterOpen -> {
                setControlCenterOpen(false)
                true
            }
            st.allAppsOpen -> {
                setAllAppsOpen(false)
                true
            }
            st.liveIslandExpanded -> {
                toggleLiveIsland()
                true
            }
            st.zenMode -> {
                toggleZenMode()
                true
            }
            else -> false
        }
    }

    fun showToast(
        message: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
    ) {
        toastJob?.cancel()
        toastActionHandler = onAction
        _uiState.update { it.copy(statusToast = message, toastActionLabel = actionLabel) }
        val durationMs = if (actionLabel != null) 4_200L else 2_400L
        toastJob = viewModelScope.launch {
            delay(durationMs)
            toastActionHandler = null
            _uiState.update { it.copy(statusToast = null, toastActionLabel = null) }
        }
    }

    fun invokeToastAction() {
        val action = toastActionHandler ?: return
        toastJob?.cancel()
        toastActionHandler = null
        _uiState.update { it.copy(statusToast = null, toastActionLabel = null) }
        action()
    }

    override fun onCleared() {
        super.onCleared()
        pomodoroJob?.cancel()
        mediaJob?.cancel()
        toastJob?.cancel()
        citySearchJob?.cancel()
    }
}
