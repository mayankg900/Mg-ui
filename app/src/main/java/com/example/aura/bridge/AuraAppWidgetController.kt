package com.example.aura.bridge

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache

const val AURA_APP_WIDGET_HOST_ID = 4096
const val MAX_WIDGETS_PER_PAGE = 4

data class AvailableAppWidget(
    val provider: AppWidgetProviderInfo,
    val component: ComponentName,
    val label: String,
    val appLabel: String,
    val packageName: String,
    val minWidthDp: Int,
    val minHeightDp: Int,
)

data class PlacedAppWidget(
    val appWidgetId: Int,
    val providerComponent: String,
    val label: String,
    val pageIndex: Int, // 0-based index among App Widget pages (pager page = 2 + pageIndex)
    val fullWidth: Boolean = false,
    val heightDp: Int = 220,
)

/**
 * Real Android AppWidgetHost / AppWidgetManager wrapper for AURA Desk OS.
 * Supports API 24 (Lenovo TAB4 10 Nougat) through API 37 with graceful error guards.
 */
class AuraAppWidgetController(private val context: Context) {
    private val appContext = context.applicationContext
    val appWidgetManager: AppWidgetManager? = runCatching {
        AppWidgetManager.getInstance(appContext)
    }.getOrNull()
    val appWidgetHost: AppWidgetHost = AppWidgetHost(appContext, AURA_APP_WIDGET_HOST_ID)

    private val previewIconCache = LruCache<String, Drawable>(48)
    private var listening = false

    fun startListening() {
        if (listening) return
        runCatching {
            appWidgetHost.startListening()
            listening = true
        }
    }

    fun stopListening() {
        if (!listening) return
        runCatching {
            appWidgetHost.stopListening()
            listening = false
        }
    }

    fun loadAvailableWidgets(): List<AvailableAppWidget> {
        val manager = appWidgetManager ?: return emptyList()
        val pm = appContext.packageManager
        val density = appContext.resources.displayMetrics.density.coerceAtLeast(1f)
        val providers = runCatching { manager.installedProviders }.getOrDefault(emptyList())
        return providers.mapNotNull { info ->
            val component = info.provider ?: return@mapNotNull null
            val appLabel = runCatching {
                val appInfo = pm.getApplicationInfo(component.packageName, 0)
                pm.getApplicationLabel(appInfo).toString()
            }.getOrDefault(component.packageName.substringAfterLast('.'))
            val widgetLabel = runCatching {
                info.loadLabel(pm)?.toString().orEmpty()
            }.getOrDefault("").ifBlank { appLabel }
            AvailableAppWidget(
                provider = info,
                component = component,
                label = widgetLabel,
                appLabel = appLabel,
                packageName = component.packageName,
                minWidthDp = (info.minWidth / density).toInt().coerceAtLeast(40),
                minHeightDp = (info.minHeight / density).toInt().coerceAtLeast(40),
            )
        }.sortedWith(
            compareBy<AvailableAppWidget> { it.appLabel.lowercase() }
                .thenBy { it.label.lowercase() }
        )
    }

    fun loadWidgetIcon(widget: AvailableAppWidget): Drawable? {
        val key = widget.component.flattenToShortString()
        previewIconCache.get(key)?.let { return it }
        val densityDpi = appContext.resources.displayMetrics.densityDpi
        val drawable = runCatching {
            widget.provider.loadIcon(appContext, densityDpi)
        }.getOrNull() ?: runCatching {
            appContext.packageManager.getApplicationIcon(widget.packageName)
        }.getOrNull()
        if (drawable != null) {
            previewIconCache.put(key, drawable)
        }
        return drawable
    }

    fun allocateWidgetId(): Int? = runCatching {
        appWidgetHost.allocateAppWidgetId()
    }.getOrNull()

    fun tryBindWidget(appWidgetId: Int, component: ComponentName): Boolean {
        val manager = appWidgetManager ?: return false
        return runCatching {
            manager.bindAppWidgetIdIfAllowed(appWidgetId, component)
        }.getOrDefault(false)
    }

    fun buildBindIntent(appWidgetId: Int, component: ComponentName): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, component)
        }

    fun buildConfigureIntent(appWidgetId: Int, provider: AppWidgetProviderInfo): Intent? {
        val configure = provider.configure ?: return null
        return Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
            component = configure
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
    }

    fun deleteWidgetId(appWidgetId: Int) {
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
    }

    fun findProviderInfo(appWidgetId: Int, componentString: String): AppWidgetProviderInfo? {
        val manager = appWidgetManager ?: return null
        runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()?.let { return it }
        val cn = ComponentName.unflattenFromString(componentString) ?: return null
        return runCatching {
            manager.installedProviders.firstOrNull { it.provider == cn }
        }.getOrNull()
    }

    fun createHostView(
        hostContext: Context,
        appWidgetId: Int,
        provider: AppWidgetProviderInfo,
    ): AppWidgetHostView? = runCatching {
        appWidgetHost.createView(hostContext, appWidgetId, provider).also { view ->
            view.setAppWidget(appWidgetId, provider)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.setClipToOutline(true)
            }
        }
    }.getOrNull()

    fun evictPreviewCache() {
        previewIconCache.evictAll()
    }
}
