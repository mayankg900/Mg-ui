package com.example.aura.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import java.util.Locale

enum class AppCategory(val label: String) {
    ALL("All"),
    STUDY("Study"),
    MEDIA("Media"),
    TOOLS("Tools"),
    SYSTEM("System"),
}

data class LauncherApp(
    val label: String,
    val packageName: String,
    val category: AppCategory,
    val accent: Color,
    val glyph: String,
    val pinned: Boolean = false,
    val isRealInstalled: Boolean = false,
    val iconBitmap: ImageBitmap? = null,
    val hasActiveDot: Boolean = false,
)

enum class RamHealthTier(val label: String) {
    OPTIMAL("Optimal"),
    BALANCED("Balanced"),
    HIGH("High Load"),
}

data class SystemStatus(
    val batteryLevel: Int = 84,
    val isCharging: Boolean = true,
    val wifiConnected: Boolean = true,
    val wifiSsid: String = "Jodhpur-5G",
    val wifiLinkMbps: Int = 72,
    val ramUsedMb: Long = 1180,
    val ramTotalMb: Long = 2048,
    val androidVersion: String = "7.1.1 (API 25)",
    val deviceModel: String = "Lenovo TB-X304L",
    val storageUsedGb: Float = 9.4f,
    val storageTotalGb: Float = 16.0f,
    val tempCelsius: Int = 34,
    val brightnessPercent: Int = 68,
) {
    val ramRatio: Float
        get() = (ramUsedMb.toFloat() / ramTotalMb.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    val ramFreeMb: Long
        get() = (ramTotalMb - ramUsedMb).coerceAtLeast(0L)

    val ramTier: RamHealthTier
        get() = when {
            ramRatio >= 0.84f -> RamHealthTier.HIGH
            ramRatio >= 0.65f -> RamHealthTier.BALANCED
            else -> RamHealthTier.OPTIMAL
        }

    val storageRatio: Float
        get() = (storageUsedGb / storageTotalGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
}

data class MediaTrack(
    val title: String,
    val artist: String,
    val durationSec: Int,
    val accent: Color,
)

data class PomodoroState(
    val presetMinutes: Int = 25,
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedSessions: Int = 0,
) {
    val progress: Float
        get() = 1f - (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1).toFloat())

    val formatted: String
        get() = formatDuration(remainingSeconds)
}

enum class LiveIslandTab(val label: String) {
    MEDIA("Media"),
    FOCUS("Focus"),
    SYSTEM("System"),
}

fun formatDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

val POMODORO_PRESETS: List<Int> = listOf(15, 25, 45, 50)

val MOCK_APPS: List<LauncherApp> = listOf(
    LauncherApp("TigerBeats", "com.mayank.tigerbeats", AppCategory.MEDIA, Color(0xFFF97316), "music", pinned = true, hasActiveDot = true),
    LauncherApp("Chrome", "com.android.chrome", AppCategory.TOOLS, Color(0xFF38BDF8), "globe", pinned = true, hasActiveDot = true),
    LauncherApp("YouTube", "com.google.android.youtube", AppCategory.MEDIA, Color(0xFFEF4444), "play", pinned = true),
    LauncherApp("Notes & PDF", "com.mayank.notes", AppCategory.STUDY, Color(0xFF34D399), "book", pinned = true, hasActiveDot = true),
    LauncherApp("Files", "com.android.documentsui", AppCategory.TOOLS, Color(0xFFEAB308), "folder", pinned = true),
    LauncherApp("Termux", "com.termux", AppCategory.TOOLS, Color(0xFF94A3B8), "terminal", pinned = true),
    LauncherApp("NCERT Physics", "in.gov.ncert.epathshala", AppCategory.STUDY, Color(0xFF60A5FA), "atom"),
    LauncherApp("AnkiDroid", "com.ichi2.anki", AppCategory.STUDY, Color(0xFF818CF8), "layers"),
    LauncherApp("VLC Player", "org.videolan.vlc", AppCategory.MEDIA, Color(0xFFFB923C), "film"),
    LauncherApp("Gallery", "com.android.gallery3d", AppCategory.MEDIA, Color(0xFFEC4899), "image"),
    LauncherApp("Calculator", "com.android.calculator2", AppCategory.TOOLS, Color(0xFF14B8A6), "calculator"),
    LauncherApp("Play Store", "com.android.vending", AppCategory.SYSTEM, Color(0xFF22C55E), "shopping-bag"),
    LauncherApp("Settings", "com.android.settings", AppCategory.SYSTEM, Color(0xFF64748B), "settings"),
    LauncherApp("Clock", "com.android.deskclock", AppCategory.SYSTEM, Color(0xFFA855F7), "clock"),
)

val MOCK_TRACKS: List<MediaTrack> = listOf(
    MediaTrack("Midnight Orbit", "TigerBeats • Lo-Fi", 214, Color(0xFFF97316)),
    MediaTrack("Glass Rain", "Ambient Focus", 186, Color(0xFF38BDF8)),
    MediaTrack("Quantum Drift", "Deep Synth", 242, Color(0xFF34D399)),
)
