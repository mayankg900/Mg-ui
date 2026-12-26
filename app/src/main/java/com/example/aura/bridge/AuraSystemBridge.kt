package com.example.aura.bridge

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.aura.data.AppCategory
import com.example.aura.data.LauncherApp
import com.example.aura.data.MOCK_APPS
import com.example.aura.data.SystemStatus
import org.json.JSONArray
import org.json.JSONObject

/**
 * Native Kotlin implementation of AuraAndroidBridge contract for TB-X304L.
 * Keeps a 64-entry 72px LruCache for app icons with OOM safety for 2 GB RAM devices.
 */
class AuraSystemBridge(private val context: Context) {
    private val appContext = context.applicationContext
    private val iconCache = LruCache<String, ImageBitmap>(64)

    companion object {
        private const val ICON_PX = 72
    }

    fun evictIconCache() {
        iconCache.evictAll()
    }

    fun loadApps(): List<LauncherApp> {
        val realApps = queryInstalledApps()
        if (realApps.size >= 8) return realApps
        val seen = realApps.map { it.packageName }.toSet()
        val extras = MOCK_APPS.filter { it.packageName !in seen }
        return realApps + extras
    }

    fun queryInstalledApps(): List<LauncherApp> {
        return try {
            val pm = appContext.packageManager
            val main = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(main, 0)
                .map { ri -> ri to ri.loadLabel(pm).toString() }
                .sortedBy { (_, label) -> label.lowercase() }

            val ownPkg = appContext.packageName
            var idx = 0
            resolveInfos.mapNotNull { (ri, label) ->
                val pkg = ri.activityInfo.packageName
                if (pkg == ownPkg) return@mapNotNull null
                val category = guessCategory(pkg, label)
                val icon = loadCachedIcon(pm, pkg)
                val app = LauncherApp(
                    label = label,
                    packageName = pkg,
                    category = category,
                    accent = accentForCategory(category),
                    glyph = glyphForApp(pkg, label),
                    pinned = idx < 6,
                    isRealInstalled = true,
                    iconBitmap = icon,
                    hasActiveDot = idx == 0 || idx == 2,
                )
                idx++
                app
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadCachedIcon(pm: PackageManager, pkg: String): ImageBitmap? {
        iconCache.get(pkg)?.let { return it }
        return try {
            val d = pm.getApplicationIcon(pkg)
            val bmp = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            d.setBounds(0, 0, ICON_PX, ICON_PX)
            d.draw(canvas)
            val imageBitmap = bmp.asImageBitmap()
            iconCache.put(pkg, imageBitmap)
            imageBitmap
        } catch (_: OutOfMemoryError) {
            iconCache.evictAll()
            null
        } catch (_: Exception) {
            null
        }
    }

    fun getInstalledAppsJson(): String {
        val arr = JSONArray()
        loadApps().forEach { app ->
            val o = JSONObject()
            o.put("label", app.label)
            o.put("packageName", app.packageName)
            o.put("category", app.category.label)
            o.put("pinned", app.pinned)
            o.put("glyph", app.glyph)
            arr.put(o)
        }
        return arr.toString()
    }

    fun launchApp(packageName: String, freeform: Boolean): Boolean {
        return FreeformLaunchHelper.launch(appContext, packageName, freeform)
    }

    fun openAppInfo(packageName: String): Boolean {
        return FreeformLaunchHelper.openAppInfo(appContext, packageName)
    }

    fun getSystemStatus(): SystemStatus {
        var batteryLevel = 84
        var isCharging = false
        var tempC = 32
        try {
            val bat = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            if (bat != null) {
                val raw = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, 84)
                val scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                batteryLevel = ((raw * 100f) / scale).toInt().coerceIn(0, 100)
                val st = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL
                val tempTenths = bat.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320)
                tempC = (tempTenths / 10).coerceIn(15, 65)
            }
        } catch (_: Exception) {
        }

        var ramUsedMb = 1180L
        var ramTotalMb = 2048L
        try {
            val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            if (am != null) {
                val mi = ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                ramTotalMb = (mi.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
                ramUsedMb = ((mi.totalMem - mi.availMem) / (1024L * 1024L)).coerceAtLeast(0L)
            }
        } catch (_: Exception) {
        }

        var wifiOn = false
        var ssid = "Offline"
        var linkMbps = 0
        try {
            val wm = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wm != null && wm.isWifiEnabled) {
                wifiOn = true
                @Suppress("DEPRECATION")
                val info = wm.connectionInfo
                @Suppress("DEPRECATION")
                val rawSsid = info?.ssid?.removeSurrounding("\"")
                @Suppress("DEPRECATION")
                linkMbps = (info?.linkSpeed ?: 0).coerceAtLeast(0)
                ssid = if (rawSsid.isNullOrBlank() || rawSsid == "<unknown ssid>") {
                    if (hasActiveNetwork()) "Wi-Fi Connected" else "Wi-Fi Ready"
                } else {
                    rawSsid
                }
            } else if (hasActiveNetwork()) {
                wifiOn = true
                ssid = "Connected"
            }
        } catch (_: Exception) {
            if (hasActiveNetwork()) {
                wifiOn = true
                ssid = "Wi-Fi Connected"
            }
        }

        var usedGb = 9.4f
        var totalGb = 16.0f
        try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.toDouble()
            val availBytes = stat.availableBytes.toDouble()
            totalGb = (totalBytes / (1024.0 * 1024.0 * 1024.0)).toFloat().coerceAtLeast(1f)
            usedGb = ((totalBytes - availBytes) / (1024.0 * 1024.0 * 1024.0)).toFloat().coerceAtLeast(0f)
        } catch (_: Exception) {
        }

        var brightnessPct = 68
        try {
            val raw = Settings.System.getInt(appContext.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 173)
            brightnessPct = ((raw / 255f) * 100f).toInt().coerceIn(1, 100)
        } catch (_: Exception) {
        }

        return SystemStatus(
            batteryLevel = batteryLevel,
            isCharging = isCharging,
            wifiConnected = wifiOn,
            wifiSsid = ssid,
            wifiLinkMbps = linkMbps,
            ramUsedMb = ramUsedMb,
            ramTotalMb = ramTotalMb,
            androidVersion = "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            deviceModel = Build.MODEL ?: "Lenovo TB-X304L",
            storageUsedGb = usedGb,
            storageTotalGb = totalGb,
            tempCelsius = tempC,
            brightnessPercent = brightnessPct,
        )
    }

    private fun hasActiveNetwork(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    fun getSystemStatusJson(): String {
        val s = getSystemStatus()
        return JSONObject().apply {
            put("batteryLevel", s.batteryLevel)
            put("isCharging", s.isCharging)
            put("wifiConnected", s.wifiConnected)
            put("wifiSsid", s.wifiSsid)
            put("ramUsedMb", s.ramUsedMb)
            put("ramTotalMb", s.ramTotalMb)
            put("androidVersion", s.androidVersion)
            put("deviceModel", s.deviceModel)
        }.toString()
    }

    fun openSystemSettings(): Boolean = startSettings(Settings.ACTION_SETTINGS)

    fun openWifiSettings(): Boolean = startSettings(Settings.ACTION_WIFI_SETTINGS)

    fun openDisplaySettings(): Boolean = startSettings(Settings.ACTION_DISPLAY_SETTINGS)

    fun openSoundSettings(): Boolean = startSettings(Settings.ACTION_SOUND_SETTINGS)

    fun openHomeSettings(): Boolean =
        startSettings(Settings.ACTION_HOME_SETTINGS) || openSystemSettings()

    fun openWebSearch(query: String): Boolean {
        val clean = query.trim()
        if (clean.isEmpty()) return false
        return try {
            val encoded = android.net.Uri.encode(clean)
            val i = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=$encoded"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(i)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun dispatchMediaKey(keyCode: Int): Boolean {
        return try {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                ?: return false
            val down = android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, keyCode)
            val up = android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, keyCode)
            am.dispatchMediaKeyEvent(down)
            am.dispatchMediaKeyEvent(up)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getMediaVolumePercent(): Int {
        return try {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                ?: return 50
            val max = am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val cur = am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)
            ((cur * 100f) / max).toInt().coerceIn(0, 100)
        } catch (_: Exception) {
            50
        }
    }

    fun setMediaVolumePercent(percent: Int): Int {
        return try {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                ?: return percent
            val max = am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
            am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, target, 0)
            ((target * 100f) / max).toInt().coerceIn(0, 100)
        } catch (_: Exception) {
            percent.coerceIn(0, 100)
        }
    }

    private fun startSettings(action: String): Boolean {
        return try {
            val i = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(i)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun guessCategory(pkg: String, label: String): AppCategory {
        val s = "$pkg $label".lowercase()
        return when {
            listOf("music", "video", "youtube", "vlc", "tigerbeats", "gallery", "photo", "spotify", "media", "audio")
                .any { it in s } -> AppCategory.MEDIA
            listOf("book", "ncert", "anki", "note", "pdf", "doc", "study", "reader", "school", "khan")
                .any { it in s } -> AppCategory.STUDY
            listOf("settings", "vending", "clock", "store", "phone", "dialer", "contact", "message", "mms", "system")
                .any { it in s } -> AppCategory.SYSTEM
            else -> AppCategory.TOOLS
        }
    }

    private fun accentForCategory(cat: AppCategory): Color = when (cat) {
        AppCategory.STUDY -> Color(0xFF34D399)
        AppCategory.MEDIA -> Color(0xFFF97316)
        AppCategory.TOOLS -> Color(0xFF38BDF8)
        AppCategory.SYSTEM -> Color(0xFF94A3B8)
        AppCategory.ALL -> Color(0xFF38BDF8)
    }

    private fun glyphForApp(pkg: String, label: String): String {
        val s = "$pkg $label".lowercase()
        return when {
            "music" in s || "tigerbeats" in s || "audio" in s -> "music"
            "chrome" in s || "browser" in s || "web" in s -> "globe"
            "youtube" in s || "video" in s -> "play"
            "note" in s || "pdf" in s || "book" in s -> "book"
            "file" in s || "document" in s -> "folder"
            "termux" in s || "terminal" in s -> "terminal"
            "ncert" in s || "physics" in s -> "atom"
            "anki" in s -> "layers"
            "vlc" in s || "film" in s -> "film"
            "gallery" in s || "photo" in s -> "image"
            "calc" in s -> "calculator"
            "vending" in s || "store" in s -> "shopping-bag"
            "setting" in s -> "settings"
            "clock" in s || "alarm" in s -> "clock"
            else -> "app"
        }
    }
}
