package com.example.aura.ui

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aura.AuraUiState
import com.example.aura.AuraViewModel
import com.example.aura.bridge.AvailableAppWidget
import com.example.ui.theme.AuraDeskTheme
import com.example.ui.theme.LocalAuraPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class PendingWidgetRequest(
    val appWidgetId: Int,
    val provider: AppWidgetProviderInfo,
    val targetPage: Int,
)

@Composable
fun AuraDeskScreen(viewModel: AuraViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val totalPages = 2 + state.widgetPageCount
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })

    var pendingScrollPage by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(totalPages, pendingScrollPage) {
        val target = pendingScrollPage ?: return@LaunchedEffect
        if (target in 0 until totalPages) {
            pagerState.animateScrollToPage(target)
            pendingScrollPage = null
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    val stream = context.contentResolver.openOutputStream(uri)
                        ?: error("Cannot open destination")
                    stream.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
                }
            }
            if (result.isSuccess) {
                viewModel.showToast("Backup saved")
            } else {
                viewModel.showToast("Backup failed")
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val rawResult = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = context.contentResolver.openInputStream(uri)
                        ?: error("Cannot open file")
                    stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
            }
            rawResult.onSuccess { raw ->
                viewModel.importBackupJson(raw)
                    .onSuccess { msg -> viewModel.showToast(msg) }
                    .onFailure { err -> viewModel.showToast(err.message ?: "Invalid backup") }
            }.onFailure {
                viewModel.showToast("Restore failed")
            }
        }
    }

    var pendingWidget by remember { mutableStateOf<PendingWidgetRequest?>(null) }

    val configureWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val req = pendingWidget
        pendingWidget = null
        if (req != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                val placedPage = viewModel.commitPlacedWidget(req.appWidgetId, req.provider, req.targetPage)
                pendingScrollPage = 2 + placedPage
            } else {
                viewModel.widgetController.deleteWidgetId(req.appWidgetId)
            }
        }
    }

    val bindWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val req = pendingWidget ?: return@rememberLauncherForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            val configIntent = viewModel.widgetController.buildConfigureIntent(req.appWidgetId, req.provider)
            if (configIntent != null) {
                runCatching { configureWidgetLauncher.launch(configIntent) }.onFailure {
                    pendingWidget = null
                    val placedPage = viewModel.commitPlacedWidget(req.appWidgetId, req.provider, req.targetPage)
                    pendingScrollPage = 2 + placedPage
                }
            } else {
                pendingWidget = null
                val placedPage = viewModel.commitPlacedWidget(req.appWidgetId, req.provider, req.targetPage)
                pendingScrollPage = 2 + placedPage
            }
        } else {
            pendingWidget = null
            viewModel.widgetController.deleteWidgetId(req.appWidgetId)
            viewModel.showToast("Widget permission denied")
        }
    }

    fun startAddAppWidget(widget: AvailableAppWidget) {
        val targetPage = state.widgetPickerTargetPage
        val appWidgetId = viewModel.widgetController.allocateWidgetId()
        if (appWidgetId == null || appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            viewModel.showToast("Widget host unavailable")
            return
        }
        val req = PendingWidgetRequest(appWidgetId, widget.provider, targetPage)
        val bound = viewModel.widgetController.tryBindWidget(appWidgetId, widget.component)
        if (!bound) {
            pendingWidget = req
            runCatching {
                bindWidgetLauncher.launch(viewModel.widgetController.buildBindIntent(appWidgetId, widget.component))
            }.onFailure {
                pendingWidget = null
                viewModel.widgetController.deleteWidgetId(appWidgetId)
                viewModel.showToast("Cannot bind widget")
            }
            return
        }
        val configIntent = viewModel.widgetController.buildConfigureIntent(appWidgetId, widget.provider)
        if (configIntent != null) {
            pendingWidget = req
            runCatching { configureWidgetLauncher.launch(configIntent) }.onFailure {
                pendingWidget = null
                val placedPage = viewModel.commitPlacedWidget(appWidgetId, widget.provider, targetPage)
                pendingScrollPage = 2 + placedPage
            }
        } else {
            val placedPage = viewModel.commitPlacedWidget(appWidgetId, widget.provider, targetPage)
            pendingScrollPage = 2 + placedPage
        }
    }

    BackHandler(enabled = true) {
        if (!viewModel.handleBackPressed() && pagerState.currentPage != 0) {
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    AuraDeskTheme(themeId = state.themeId, perfMode = state.perfMode) {
        val palette = LocalAuraPalette.current
        val pinnedApps = remember(state.apps, state.pinnedPackages, state.hiddenPackages) {
            val visibleApps = state.apps.filterNot { it.packageName in state.hiddenPackages }
            val ordered = state.pinnedPackages.mapNotNull { pkg -> visibleApps.firstOrNull { it.packageName == pkg } }
            ordered.ifEmpty { visibleApps.filter { it.pinned }.ifEmpty { visibleApps.take(6) } }
        }

        // Swipe-up (App Drawer) & Swipe-down (configurable Search/Controls/Off) overscroll detector
        var overscrollUpAccum by remember { mutableFloatStateOf(0f) }
        var overscrollDownAccum by remember { mutableFloatStateOf(0f) }
        val swipeUpConnection = remember(state.allAppsOpen, state.zenMode, state.swipeDownAction) {
            object : NestedScrollConnection {
                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    if (source == NestedScrollSource.UserInput && !state.allAppsOpen && !state.zenMode) {
                        if (available.y < 0f) {
                            overscrollDownAccum = 0f
                            overscrollUpAccum += available.y
                            if (overscrollUpAccum < -130f) {
                                overscrollUpAccum = 0f
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.setAllAppsOpen(true)
                            }
                        } else if (available.y > 0f) {
                            overscrollUpAccum = 0f
                            if (state.swipeDownAction != com.example.aura.SwipeDownAction.OFF) {
                                overscrollDownAccum += available.y
                                if (overscrollDownAccum > 130f) {
                                    overscrollDownAccum = 0f
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when (state.swipeDownAction) {
                                        com.example.aura.SwipeDownAction.SPOTLIGHT -> viewModel.setSpotlightOpen(true)
                                        com.example.aura.SwipeDownAction.CONTROLS -> viewModel.setControlCenterOpen(true)
                                        com.example.aura.SwipeDownAction.OFF -> Unit
                                    }
                                }
                            }
                        }
                    }
                    return Offset.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    overscrollUpAccum = 0f
                    overscrollDownAccum = 0f
                    return Velocity.Zero
                }
            }
        }

        var dockSwipeUpAccum by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when {
                        event.key == Key.Escape -> viewModel.handleBackPressed()
                        event.isCtrlPressed && event.key == Key.K -> {
                            viewModel.setSpotlightOpen(!state.spotlightOpen)
                            true
                        }
                        event.key == Key.Slash &&
                            !state.spotlightOpen &&
                            !state.isScratchpadFocused &&
                            !state.allAppsOpen &&
                            !state.weatherSheetOpen &&
                            !state.widgetGalleryOpen &&
                            !state.widgetPickerOpen &&
                            !state.vaultOpen &&
                            !state.controlCenterOpen &&
                            !state.failsafeDrawerOpen -> {
                            viewModel.setSpotlightOpen(true)
                            true
                        }
                        event.key == Key.Enter && state.spotlightOpen -> {
                            viewModel.launchTopSpotlightMatch()
                        }
                        event.key == Key.Menu -> {
                            viewModel.setFailsafeDrawerOpen(true)
                            true
                        }
                        else -> false
                    }
                },
        ) {
            // Layer 0: Luminous amber-forest bokeh & volumetric rays / OLED dot matrix
            AuraWallpaperCanvas(
                palette = palette,
                perfMode = state.perfMode,
                zenMode = state.zenMode,
            )

            // Layer 1: Flagship Swipeable Home (Page 0) <-> Set 1 (Page 1) or Zen Focus Mode
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                AnimatedContent(
                    targetState = state.zenMode,
                    transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(160))) },
                    label = "zen_mode_transition",
                ) { isZen ->
                    if (isZen) {
                        ZenFocusView(
                            state = state,
                            onTogglePomodoro = viewModel::togglePomodoro,
                            onResetPomodoro = viewModel::resetPomodoro,
                            onSelectPreset = viewModel::setPomodoroPreset,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onExitZen = viewModel::toggleZenMode,
                        )
                    } else {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .nestedScroll(swipeUpConnection),
                        ) {
                            val isWideTablet = maxWidth >= 700.dp

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                // Reserve space for floating top Live Island
                                Spacer(modifier = Modifier.height(50.dp))

                                // Swipe LEFT -> Page 1 ("Set 1") Optical Glass Suite!
                                // Swipe RIGHT -> Page 0 ("Home") uncluttered canvas!
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                ) { page ->
                                    when (page) {
                                        0 -> AuraHomeOverviewPage(
                                            state = state,
                                            isWideTablet = isWideTablet,
                                            onCycleClockStyle = viewModel::cycleClockStyle,
                                            onJumpToSetOne = { scope.launch { pagerState.animateScrollToPage(1) } },
                                            onOpenWeather = { viewModel.setWeatherSheetOpen(true) },
                                            onRefreshWeather = { viewModel.refreshWeather() },
                                            onOpenWidgets = { viewModel.setWidgetGalleryOpen(true) },
                                            onOpenSpotlight = { viewModel.setSpotlightOpen(true) },
                                            onSelectCategory = viewModel::selectCategory,
                                            onToggleFreeform = viewModel::toggleFreeform,
                                            onTogglePomodoro = viewModel::togglePomodoro,
                                            onOptimizeRam = viewModel::clearIconCache,
                                            onLaunchApp = { viewModel.launchApp(it) },
                                            onLongPressApp = viewModel::openContextMenu,
                                        )
                                        1 -> AuraSetOneWidgetsPage(
                                            state = state,
                                            isWideTablet = isWideTablet,
                                            onBackToHome = { scope.launch { pagerState.animateScrollToPage(0) } },
                                            onOpenWeather = { viewModel.setWeatherSheetOpen(true) },
                                            onRefreshWeather = { viewModel.refreshWeather() },
                                            onWifiClick = viewModel::openWifiSettings,
                                            onToggleFreeform = viewModel::toggleFreeform,
                                            onToggle24h = viewModel::toggle24HourClock,
                                            onToggleZen = viewModel::toggleZenMode,
                                            onTogglePomodoro = viewModel::togglePomodoro,
                                            onResetPomodoro = viewModel::resetPomodoro,
                                            onTogglePlay = viewModel::togglePlayPause,
                                            onNextTrack = viewModel::nextTrack,
                                            onNoteChanged = viewModel::updateQuickNote,
                                            onClearNote = viewModel::clearQuickNote,
                                            onCopyNote = { viewModel.showToast("Note copied to clipboard") },
                                            onAddTask = viewModel::addFocusTask,
                                            onToggleTask = viewModel::toggleFocusTask,
                                            onDeleteTask = viewModel::deleteFocusTask,
                                            onClearCompletedTasks = viewModel::clearCompletedTasks,
                                            onAdjustDailyGoal = viewModel::adjustDailyGoal,
                                            onScratchpadFocusChanged = viewModel::setScratchpadFocused,
                                            onOptimizeRam = viewModel::clearIconCache,
                                        )
                                        else -> {
                                            val wPageIdx = page - 2
                                            val pageWidgets = remember(state.placedWidgets, wPageIdx) {
                                                state.placedWidgets.filter { it.pageIndex == wPageIdx }
                                            }
                                            AuraAppWidgetsPage(
                                                widgetPageIndex = wPageIdx,
                                                widgetPageCount = state.widgetPageCount,
                                                widgets = pageWidgets,
                                                editMode = state.widgetEditMode,
                                                isWideTablet = isWideTablet,
                                                controller = viewModel.widgetController,
                                                onAddWidget = { viewModel.openWidgetPicker(wPageIdx) },
                                                onAddPage = {
                                                    val nextIdx = viewModel.addWidgetPage()
                                                    pendingScrollPage = 2 + nextIdx
                                                },
                                                onRemoveEmptyPage = {
                                                    viewModel.removeEmptyWidgetPage(wPageIdx)
                                                    pendingScrollPage = (page - 1).coerceAtLeast(2)
                                                },
                                                onToggleEditMode = viewModel::toggleWidgetEditMode,
                                                onMoveWidget = { id, delta ->
                                                    val dest = viewModel.moveWidgetToPage(id, delta)
                                                    pendingScrollPage = 2 + dest
                                                },
                                                onToggleWidth = viewModel::toggleWidgetWidth,
                                                onCycleHeight = viewModel::cycleWidgetHeight,
                                                onRemoveWidget = viewModel::removePlacedWidget,
                                            )
                                        }
                                    }
                                }

                                // Page Indicator Pill + Floating Glass Capsule Dock (also supports swipe-up anywhere on Dock!)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = if (isWideTablet) 24.dp else 12.dp)
                                        .pointerInput(Unit) {
                                            detectVerticalDragGestures(
                                                onDragStart = { dockSwipeUpAccum = 0f },
                                                onVerticalDrag = { _, dragAmount ->
                                                    dockSwipeUpAccum += dragAmount
                                                    if (dockSwipeUpAccum < -64f) {
                                                        dockSwipeUpAccum = 0f
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        viewModel.setAllAppsOpen(true)
                                                    }
                                                },
                                            )
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    HomePageIndicatorPill(
                                        currentPage = pagerState.currentPage,
                                        widgetPageCount = state.widgetPageCount,
                                        onSelectPage = { target ->
                                            scope.launch { pagerState.animateScrollToPage(target.coerceIn(0, totalPages - 1)) }
                                        },
                                    )

                                    FloatingGlassDock(
                                        pinnedApps = pinnedApps,
                                        activePackage = state.activePackage,
                                        zenMode = state.zenMode,
                                        onOpenAllApps = { viewModel.setAllAppsOpen(true) },
                                        onOpenWidgets = { scope.launch { pagerState.animateScrollToPage(1) } },
                                        onLaunchApp = { viewModel.launchApp(it) },
                                        onOpenSpotlight = { viewModel.setSpotlightOpen(true) },
                                        onToggleZen = viewModel::toggleZenMode,
                                        onOpenControlCenter = { viewModel.setControlCenterOpen(true) },
                                    )
                                }
                            }
                        }

                        // Layer 2: Floating Optical Glass Live Island
                        LiveIslandClockHost(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp),
                        )
                    }
                }
            }

            // Layer 3: Full-screen Flagship All Apps Drawer (slides smoothly up from bottom!)
            AnimatedVisibility(
                visible = state.allAppsOpen,
                enter = fadeIn(tween(180)) + slideInVertically(tween(240)) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 2 },
            ) {
                val visibleApps = remember(state.apps, state.hiddenPackages) {
                    state.apps.filterNot { it.packageName in state.hiddenPackages }
                }
                FlagshipAllAppsDrawer(
                    apps = visibleApps,
                    recentPackages = state.recentPackages,
                    freeformEnabled = state.freeformEnabled,
                    onToggleFreeform = viewModel::toggleFreeform,
                    onOpenVault = viewModel::openVault,
                    onLaunchApp = { viewModel.launchApp(it) },
                    onLongPressApp = viewModel::openContextMenu,
                    onDismiss = { viewModel.setAllAppsOpen(false) },
                )
            }

            // Live Weather Full Forecast & City Search Sheet
            AnimatedVisibility(
                visible = state.weatherSheetOpen,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
            ) {
                AuraWeatherDetailSheet(
                    weather = state.weather,
                    useFahrenheit = state.useFahrenheit,
                    searchQuery = state.citySearchQuery,
                    searchResults = state.citySearchResults,
                    isSearching = state.citySearching,
                    onQueryChange = viewModel::updateCitySearchQuery,
                    onSelectLocation = viewModel::selectWeatherLocation,
                    onToggleUnit = viewModel::toggleTemperatureUnit,
                    onRefresh = { viewModel.refreshWeather() },
                    onDismiss = { viewModel.setWeatherSheetOpen(false) },
                )
            }

            // Other Overlays
            AnimatedVisibility(
                visible = state.widgetGalleryOpen,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
            ) {
                WidgetGallerySheet(
                    state = state,
                    onSelectClockStyle = viewModel::setClockStyle,
                    onSelectTheme = viewModel::setTheme,
                    onSelectBentoPage = { idx ->
                        viewModel.setBentoPage(idx)
                        viewModel.setWidgetGalleryOpen(false)
                        scope.launch { pagerState.animateScrollToPage(1) }
                    },
                    onAddAppWidget = {
                        val preferred = (pagerState.currentPage - 2).coerceAtLeast(0)
                        viewModel.openWidgetPicker(preferred)
                    },
                    onAddWidgetPage = {
                        val nextIdx = viewModel.addWidgetPage()
                        viewModel.setWidgetGalleryOpen(false)
                        pendingScrollPage = 2 + nextIdx
                    },
                    onDismiss = { viewModel.setWidgetGalleryOpen(false) },
                )
            }

            AnimatedVisibility(
                visible = state.widgetPickerOpen,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
            ) {
                AppWidgetPickerSheet(
                    availableWidgets = state.availableWidgets,
                    placedWidgets = state.placedWidgets,
                    widgetPageCount = state.widgetPageCount,
                    targetPage = state.widgetPickerTargetPage,
                    controller = viewModel.widgetController,
                    onSelectTargetPage = viewModel::setWidgetPickerTargetPage,
                    onPickWidget = ::startAddAppWidget,
                    onDismiss = viewModel::closeWidgetPicker,
                )
            }

            AnimatedVisibility(
                visible = state.spotlightOpen,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
            ) {
                SpotlightSheet(
                    state = state,
                    onQueryChange = viewModel::updateSpotlightQuery,
                    onLaunchApp = { viewModel.launchApp(it) },
                    onLaunchTopMatch = { viewModel.launchTopSpotlightMatch() },
                    onExecuteCommand = viewModel::executeSpotlightCommand,
                    onCopyResult = { viewModel.showToast("Copied $it") },
                    onOpenSettings = {
                        viewModel.setSpotlightOpen(false)
                        viewModel.openAndroidSettings()
                    },
                    onOpenHomeSettings = {
                        viewModel.setSpotlightOpen(false)
                        viewModel.openHomeSettings()
                    },
                    onToggleZen = viewModel::toggleZenMode,
                    onClearCache = viewModel::clearIconCache,
                    onSearchWeb = viewModel::searchWeb,
                    onDismiss = { viewModel.setSpotlightOpen(false) },
                )
            }

            AnimatedVisibility(
                visible = state.controlCenterOpen,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
            ) {
                ControlCenterSheet(
                    state = state,
                    onSelectTheme = viewModel::setTheme,
                    onSetPerfMode = viewModel::setPerfMode,
                    onToggleFreeform = viewModel::toggleFreeform,
                    onToggle24h = viewModel::toggle24HourClock,
                    onToggleZen = viewModel::toggleZenMode,
                    onToggleImmersive = viewModel::toggleImmersiveMode,
                    onCycleSwipeDown = viewModel::cycleSwipeDownAction,
                    onOpenVault = viewModel::openVault,
                    onVolumeChange = viewModel::setMediaVolume,
                    onExportBackup = { exportBackupLauncher.launch("aura_desk_backup.json") },
                    onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "text/plain")) },
                    onClearCache = viewModel::clearIconCache,
                    onOpenSettings = viewModel::openAndroidSettings,
                    onOpenWifiSettings = viewModel::openWifiSettings,
                    onOpenDisplaySettings = viewModel::openDisplaySettings,
                    onOpenSoundSettings = viewModel::openSoundSettings,
                    onOpenHomeSettings = viewModel::openHomeSettings,
                    onOpenFailsafe = { viewModel.setFailsafeDrawerOpen(true) },
                    onDismiss = { viewModel.setControlCenterOpen(false) },
                )
            }

            AnimatedVisibility(
                visible = state.vaultOpen,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(120)),
            ) {
                val hiddenApps = remember(state.apps, state.hiddenPackages) {
                    state.apps.filter { it.packageName in state.hiddenPackages }
                }
                AuraVaultSheet(
                    hasPin = state.hasVaultPin,
                    unlocked = state.vaultUnlocked,
                    hiddenApps = hiddenApps,
                    onSetPin = viewModel::setVaultPin,
                    onVerifyPin = viewModel::verifyVaultPin,
                    onLaunchApp = {
                        viewModel.closeVault()
                        viewModel.launchApp(it)
                    },
                    onUnhideApp = viewModel::toggleHideInVault,
                    onResetPin = viewModel::resetVaultPin,
                    onDismiss = viewModel::closeVault,
                )
            }

            AnimatedVisibility(
                visible = state.contextMenuApp != null,
                enter = fadeIn(tween(130)),
                exit = fadeOut(tween(110)),
            ) {
                state.contextMenuApp?.let { app ->
                    AppContextMenuSheet(
                        app = app,
                        freeformEnabled = state.freeformEnabled,
                        isHidden = app.packageName in state.hiddenPackages,
                        onLaunchNormal = { viewModel.launchApp(app, forceFreeform = false) },
                        onLaunchFreeform = { viewModel.launchApp(app, forceFreeform = true) },
                        onTogglePin = { viewModel.togglePinToDock(app) },
                        onToggleHide = { viewModel.toggleHideInVault(app) },
                        onOpenInfo = { viewModel.openAppInfo(app) },
                        onDismiss = { viewModel.openContextMenu(null) },
                    )
                }
            }

            AnimatedVisibility(
                visible = state.failsafeDrawerOpen,
                enter = fadeIn(tween(140)),
                exit = fadeOut(tween(120)),
            ) {
                val visibleFailsafeApps = remember(state.apps, state.hiddenPackages) {
                    state.apps.filterNot { it.packageName in state.hiddenPackages }
                }
                FailsafeDrawerSheet(
                    apps = visibleFailsafeApps,
                    onLaunchApp = { viewModel.launchApp(it, forceFreeform = false) },
                    onOpenSettings = viewModel::openAndroidSettings,
                    onOpenHomeSettings = viewModel::openHomeSettings,
                    onDismiss = { viewModel.setFailsafeDrawerOpen(false) },
                )
            }

            // Transient toast with optional one-tap Undo action
            AnimatedVisibility(
                visible = state.statusToast != null,
                enter = fadeIn(tween(160)) + slideInVertically { -it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically { -it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 112.dp),
            ) {
                state.statusToast?.let { msg ->
                    Row(
                        modifier = Modifier
                            .auraGlassSurface(cornerRadius = 999.dp, tier = AuraGlassTier.L3_DOCK, accentRim = true)
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                            color = palette.textPrimary,
                        )
                        state.toastActionLabel?.let { actionLabel ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .liquidAccentPill(active = true, strokeWidth = 1.dp)
                                    .clickable { viewModel.invokeToastAction() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.accent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveIslandClockHost(
    state: AuraUiState,
    viewModel: AuraViewModel,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            nowMillis = now
            val waitMs = (60_000L - (now % 60_000L) + 50L).coerceIn(250L, 60_050L)
            delay(waitMs)
        }
    }
    val pattern = if (state.use24HourClock) "HH:mm" else "hh:mm"
    val timeText = remember(nowMillis / 60_000L, pattern) {
        SimpleDateFormat(pattern, Locale.US).format(Date(nowMillis))
    }
    AuraLiveIsland(
        state = state,
        currentTimeShort = timeText,
        onToggleExpand = viewModel::toggleLiveIsland,
        onSelectTab = viewModel::setLiveIslandTab,
        onTogglePlayPause = viewModel::togglePlayPause,
        onSeekMedia = viewModel::seekMedia,
        onPrevTrack = viewModel::prevTrack,
        onNextTrack = viewModel::nextTrack,
        onTogglePomodoro = viewModel::togglePomodoro,
        onResetPomodoro = viewModel::resetPomodoro,
        onSelectPomodoroPreset = viewModel::setPomodoroPreset,
        onClearCache = viewModel::clearIconCache,
        onOpenControlCenter = {
            viewModel.toggleLiveIsland()
            viewModel.setControlCenterOpen(true)
        },
        modifier = modifier,
    )
}
