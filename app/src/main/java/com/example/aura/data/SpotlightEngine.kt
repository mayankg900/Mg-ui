package com.example.aura.data

import com.example.ui.theme.AuraThemeId
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed interface SpotlightCommand {
    val id: String
    val title: String
    val subtitle: String
    val badge: String

    data class ThemeSwitch(val themeId: AuraThemeId) : SpotlightCommand {
        override val id = "theme_${themeId.id}"
        override val title = "Switch to ${themeId.displayName}"
        override val subtitle = "Instant Liquid Glass theme"
        override val badge = "THEME"
    }

    data class AddTask(val taskTitle: String) : SpotlightCommand {
        override val id = "add_task_${taskTitle.hashCode()}"
        override val title = "Add task: $taskTitle"
        override val subtitle = "Saves directly to Today's Focus Tasks"
        override val badge = "TASK"
    }

    data object ToggleFreeform : SpotlightCommand {
        override val id = "toggle_freeform"
        override val title = "Toggle Nougat Freeform Mode"
        override val subtitle = "Launch apps in centered floating windows"
        override val badge = "WINDOW"
    }

    data object ToggleZen : SpotlightCommand {
        override val id = "toggle_zen"
        override val title = "Enter Zen Focus Mode"
        override val subtitle = "Minimal clock & Pomodoro sprint"
        override val badge = "FOCUS"
    }

    data object Toggle24h : SpotlightCommand {
        override val id = "toggle_24h"
        override val title = "Toggle 12h / 24h Clock"
        override val subtitle = "Switch system clock format"
        override val badge = "CLOCK"
    }

    data object StartPomodoro : SpotlightCommand {
        override val id = "start_pomodoro"
        override val title = "Start / Pause Pomodoro Timer"
        override val subtitle = "Open Live Island Focus timer"
        override val badge = "TIMER"
    }

    data object ResetPomodoro : SpotlightCommand {
        override val id = "reset_pomodoro"
        override val title = "Reset Pomodoro Timer"
        override val subtitle = "Restore current sprint countdown"
        override val badge = "TIMER"
    }

    data object OpenWeather : SpotlightCommand {
        override val id = "open_weather"
        override val title = "Live Weather Forecast"
        override val subtitle = "Hourly outlook & city search"
        override val badge = "WEATHER"
    }

    data object TrimRam : SpotlightCommand {
        override val id = "trim_ram"
        override val title = "Trim Icon Cache & Refresh RAM"
        override val subtitle = "Reclaim bitmap cache on 2 GB RAM"
        override val badge = "SYSTEM"
    }

    data object OpenSettings : SpotlightCommand {
        override val id = "open_settings"
        override val title = "Android Settings"
        override val subtitle = "System configuration"
        override val badge = "SYSTEM"
    }

    data object OpenWifi : SpotlightCommand {
        override val id = "open_wifi"
        override val title = "Wi-Fi Settings"
        override val subtitle = "Manage wireless network"
        override val badge = "NETWORK"
    }

    data object OpenHome : SpotlightCommand {
        override val id = "open_home"
        override val title = "Switch Default Home App"
        override val subtitle = "Choose system launcher"
        override val badge = "HOME"
    }

    data object OpenFailsafe : SpotlightCommand {
        override val id = "open_failsafe"
        override val title = "Open Failsafe App Drawer"
        override val subtitle = "Zero-frills native recovery list"
        override val badge = "SAFE"
    }

    data object OpenVault : SpotlightCommand {
        override val id = "open_vault"
        override val title = "Private App Vault"
        override val subtitle = "PIN-locked hidden apps"
        override val badge = "VAULT"
    }

    data object ToggleImmersive : SpotlightCommand {
        override val id = "toggle_immersive"
        override val title = "Toggle Immersive Mode"
        override val subtitle = "Hide or show system bars"
        override val badge = "VIEW"
    }
}

data class SpotlightComputation(
    val value: String,
    val subtitle: String,
    val badge: String,
)

/**
 * Zero-dependency Spotlight engine:
 * - Scientific recursive-descent math parser (+ - * / % ^ ! sqrt sin cos tan sind cosd tand log ln abs pi e)
 * - Instant unit conversion (temperature, length, mass, data, time, speed)
 * - Instant base conversion (hex / binary / decimal)
 * - Quick command matching including `todo <task>` / `task <task>`
 */
object SpotlightEngine {
    private val allCommands: List<Pair<List<String>, SpotlightCommand>> = listOf(
        listOf("emerald", "prism", "default", "theme") to SpotlightCommand.ThemeSwitch(AuraThemeId.EMERALD_PRISM),
        listOf("liquid", "blue", "theme") to SpotlightCommand.ThemeSwitch(AuraThemeId.LIQUID_GLASS),
        listOf("obsidian", "fury", "ember", "orange", "theme") to SpotlightCommand.ThemeSwitch(AuraThemeId.OBSIDIAN_FURY),
        listOf("nothing", "dot", "red", "mono", "theme") to SpotlightCommand.ThemeSwitch(AuraThemeId.NOTHING_DOT),
        listOf("aurora", "frost", "green", "teal", "theme") to SpotlightCommand.ThemeSwitch(AuraThemeId.AURORA_FROST),
        listOf("freeform", "window", "nougat", "split") to SpotlightCommand.ToggleFreeform,
        listOf("zen", "focus", "calm", "minimal") to SpotlightCommand.ToggleZen,
        listOf("24h", "12h", "clock", "format", "hour") to SpotlightCommand.Toggle24h,
        listOf("pomodoro", "timer", "sprint", "study") to SpotlightCommand.StartPomodoro,
        listOf("reset", "restart", "pomodoro", "timer") to SpotlightCommand.ResetPomodoro,
        listOf("weather", "forecast", "temp", "rain", "climate") to SpotlightCommand.OpenWeather,
        listOf("ram", "trim", "cache", "clean", "memory", "boost") to SpotlightCommand.TrimRam,
        listOf("wifi", "network", "internet") to SpotlightCommand.OpenWifi,
        listOf("settings", "config", "android") to SpotlightCommand.OpenSettings,
        listOf("home", "launcher", "default") to SpotlightCommand.OpenHome,
        listOf("failsafe", "safe", "emergency", "recovery") to SpotlightCommand.OpenFailsafe,
        listOf("vault", "hidden", "hide", "private", "pin", "lock") to SpotlightCommand.OpenVault,
        listOf("immersive", "fullscreen", "bars", "status") to SpotlightCommand.ToggleImmersive,
    )

    private val numberFormat = DecimalFormat("#,##0.######", DecimalFormatSymbols(Locale.US))
    private val convertRegex = Regex("""^(-?\d+(?:\.\d+)?)\s*([a-z/]+)\s+(?:to|in)\s+([a-z/]+)$""")
    private val baseToRegex = Regex("""^(-?\d+)\s+(?:to|in)\s+(hex|bin|binary|oct|octal)$""")
    private val taskPrefixRegex = Regex("""^(?:todo|task|add)\s+(.+)$""", RegexOption.IGNORE_CASE)

    fun matchCommands(query: String): List<SpotlightCommand> {
        val raw = query.trim()
        if (raw.isEmpty()) return emptyList()

        val taskMatch = taskPrefixRegex.matchEntire(raw)
        val quickTask = taskMatch?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
            ?.let { SpotlightCommand.AddTask(it) }

        val q = raw.lowercase(Locale.US)
        val matched = allCommands
            .filter { (keywords, cmd) ->
                keywords.any { it.contains(q) || q.contains(it) } ||
                    cmd.title.lowercase(Locale.US).contains(q)
            }
            .map { it.second }
            .distinctBy { it.id }
            .take(if (quickTask != null) 3 else 4)

        return if (quickTask != null) listOf(quickTask) + matched else matched
    }

    fun evaluate(raw: String): SpotlightComputation? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return evaluateBase(trimmed)
            ?: evaluateUnitConversion(trimmed)
            ?: evaluateMath(trimmed)?.let { SpotlightComputation(it, "Tap to copy result", "CALC") }
    }

    private fun evaluateBase(raw: String): SpotlightComputation? {
        val low = raw.lowercase(Locale.US)
        if (low.startsWith("0x") && low.length > 2 && low.drop(2).all { it.isDigit() || it in 'a'..'f' }) {
            val v = low.drop(2).toLongOrNull(16) ?: return null
            return SpotlightComputation(
                value = numberFormat.format(v),
                subtitle = "Bin ${v.toString(2)}  •  Tap to copy",
                badge = "BASE 16→10",
            )
        }
        if (low.startsWith("0b") && low.length > 2 && low.drop(2).all { it == '0' || it == '1' }) {
            val v = low.drop(2).toLongOrNull(2) ?: return null
            return SpotlightComputation(
                value = numberFormat.format(v),
                subtitle = "Hex 0x${v.toString(16).uppercase(Locale.US)}  •  Tap to copy",
                badge = "BASE 2→10",
            )
        }
        val m = baseToRegex.matchEntire(low) ?: return null
        val num = m.groupValues[1].toLongOrNull() ?: return null
        return when (m.groupValues[2]) {
            "hex" -> SpotlightComputation(
                value = "0x${num.toString(16).uppercase(Locale.US)}",
                subtitle = "Decimal $num in hexadecimal",
                badge = "BASE 10→16",
            )
            "bin", "binary" -> SpotlightComputation(
                value = "0b${num.toString(2)}",
                subtitle = "Decimal $num in binary",
                badge = "BASE 10→2",
            )
            "oct", "octal" -> SpotlightComputation(
                value = "0o${num.toString(8)}",
                subtitle = "Decimal $num in octal",
                badge = "BASE 10→8",
            )
            else -> null
        }
    }

    private fun evaluateUnitConversion(raw: String): SpotlightComputation? {
        val m = convertRegex.matchEntire(raw.lowercase(Locale.US)) ?: return null
        val v = m.groupValues[1].toDoubleOrNull() ?: return null
        val from = normalizeUnit(m.groupValues[2])
        val to = normalizeUnit(m.groupValues[3])
        if (from == to) return null

        val result: Double? = when ("$from->$to") {
            // Temperature
            "c->f" -> (v * 9.0 / 5.0) + 32.0
            "f->c" -> (v - 32.0) * 5.0 / 9.0
            "c->k" -> v + 273.15
            "k->c" -> v - 273.15
            "f->k" -> (v - 32.0) * 5.0 / 9.0 + 273.15
            "k->f" -> (v - 273.15) * 9.0 / 5.0 + 32.0
            // Length
            "km->mi" -> v * 0.621371192
            "mi->km" -> v * 1.609344
            "m->ft" -> v * 3.2808399
            "ft->m" -> v * 0.3048
            "cm->in" -> v * 0.393700787
            "in->cm" -> v * 2.54
            "km->m" -> v * 1000.0
            "m->km" -> v / 1000.0
            "m->cm" -> v * 100.0
            "cm->m" -> v / 100.0
            // Mass
            "kg->lb" -> v * 2.20462262
            "lb->kg" -> v * 0.45359237
            "kg->g" -> v * 1000.0
            "g->kg" -> v / 1000.0
            // Data (binary MiB/GiB or decimal)
            "gb->mb" -> v * 1024.0
            "mb->gb" -> v / 1024.0
            "tb->gb" -> v * 1024.0
            "gb->tb" -> v / 1024.0
            "mb->kb" -> v * 1024.0
            "kb->mb" -> v / 1024.0
            // Time
            "h->min" -> v * 60.0
            "min->h" -> v / 60.0
            "min->s" -> v * 60.0
            "s->min" -> v / 60.0
            "h->s" -> v * 3600.0
            "s->h" -> v / 3600.0
            // Speed
            "km/h->mph" -> v * 0.621371192
            "mph->km/h" -> v * 1.609344
            "m/s->km/h" -> v * 3.6
            "km/h->m/s" -> v / 3.6
            // Angles
            "deg->rad" -> v * PI / 180.0
            "rad->deg" -> v * 180.0 / PI
            else -> null
        }

        val out = result ?: return null
        val unitLabel = formatUnitSuffix(to)
        return SpotlightComputation(
            value = "${numberFormat.format(out)} $unitLabel",
            subtitle = "${numberFormat.format(v)} ${formatUnitSuffix(from)}  •  Tap to copy",
            badge = "CONVERT",
        )
    }

    private fun normalizeUnit(u: String): String = when (u) {
        "celsius", "degc" -> "c"
        "fahrenheit", "degf" -> "f"
        "kelvin" -> "k"
        "kms", "kilometer", "kilometers" -> "km"
        "mile", "miles" -> "mi"
        "meter", "meters" -> "m"
        "feet", "foot" -> "ft"
        "inch", "inches" -> "in"
        "kgs", "kilogram", "kilograms" -> "kg"
        "lbs", "pound", "pounds" -> "lb"
        "gram", "grams" -> "g"
        "hr", "hrs", "hour", "hours" -> "h"
        "mins", "minute", "minutes" -> "min"
        "sec", "secs", "second", "seconds" -> "s"
        "kmh", "kph" -> "km/h"
        "ms" -> "m/s"
        "degree", "degrees" -> "deg"
        "radian", "radians" -> "rad"
        else -> u
    }

    private fun formatUnitSuffix(u: String): String = when (u) {
        "c" -> "°C"
        "f" -> "°F"
        "k" -> "K"
        "gb" -> "GB"
        "mb" -> "MB"
        "kb" -> "KB"
        "tb" -> "TB"
        else -> u
    }

    fun evaluateMath(raw: String): String? {
        val expr = raw.trim()
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "pi")
            .replace(" ", "")
            .lowercase(Locale.US)
        if (expr.length < 2) return null
        val hasOperatorOrFunc = expr.any { it in "+-*/%^!(" } || expr == "pi" || expr == "e"
        if (!hasOperatorOrFunc) return null
        if (!expr.all { it.isLetterOrDigit() || it in "+-*/%^!.()" }) return null
        return try {
            val result = Parser(expr).parse()
            if (result.isNaN() || result.isInfinite()) return null
            numberFormat.format(result)
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val v = parseExpression()
            if (pos != s.length) throw IllegalArgumentException("Unexpected char")
            return v
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                x = when (s[pos]) {
                    '+' -> { pos++; x + parseTerm() }
                    '-' -> { pos++; x - parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseUnary()
            while (pos < s.length) {
                x = when (s[pos]) {
                    '*' -> { pos++; x * parseUnary() }
                    '/' -> {
                        pos++
                        val d = parseUnary()
                        if (d == 0.0) throw ArithmeticException("div/0")
                        x / d
                    }
                    '%' -> {
                        pos++
                        val d = parseUnary()
                        if (d == 0.0) throw ArithmeticException("mod/0")
                        x % d
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseUnary(): Double {
            if (pos < s.length && s[pos] == '+') {
                pos++
                return parseUnary()
            }
            if (pos < s.length && s[pos] == '-') {
                pos++
                return -parseUnary()
            }
            return parsePower()
        }

        // Right-associative exponentiation (2^3^2 == 2^(3^2))
        private fun parsePower(): Double {
            val base = parsePostfix()
            if (pos < s.length && s[pos] == '^') {
                pos++
                return base.pow(parseUnary())
            }
            return base
        }

        private fun parsePostfix(): Double {
            var x = parsePrimary()
            while (pos < s.length && s[pos] == '!') {
                pos++
                if (x < 0.0 || x > 20.0 || x != x.toLong().toDouble()) {
                    throw IllegalArgumentException("Invalid factorial")
                }
                var f = 1.0
                for (i in 2..x.toInt()) f *= i
                x = f
            }
            return x
        }

        private fun parsePrimary(): Double {
            if (pos < s.length && s[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Unclosed (")
                pos++
                return x
            }
            if (pos < s.length && s[pos].isLetter()) {
                val start = pos
                while (pos < s.length && s[pos].isLetter()) pos++
                val name = s.substring(start, pos)
                if (name == "pi") return PI
                if (name == "e") return Math.E
                if (pos >= s.length || s[pos] != '(') throw IllegalArgumentException("Expected (")
                pos++
                val arg = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Unclosed (")
                pos++
                return when (name) {
                    "sqrt" -> if (arg < 0.0) throw ArithmeticException("sqrt<0") else sqrt(arg)
                    "sin" -> sin(arg)
                    "cos" -> cos(arg)
                    "tan" -> tan(arg)
                    "sind" -> sin(arg * PI / 180.0)
                    "cosd" -> cos(arg * PI / 180.0)
                    "tand" -> tan(arg * PI / 180.0)
                    "log" -> if (arg <= 0.0) throw ArithmeticException("log<=0") else log10(arg)
                    "ln" -> if (arg <= 0.0) throw ArithmeticException("ln<=0") else ln(arg)
                    "abs" -> abs(arg)
                    else -> throw IllegalArgumentException("Unknown fn")
                }
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Expected number")
            return s.substring(start, pos).toDouble()
        }
    }
}
