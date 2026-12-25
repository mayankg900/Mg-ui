package com.example.aura.data

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class WeatherLocation(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
)

data class HourlyForecastItem(
    val hourLabel: String,
    val tempC: Int,
    val weatherCode: Int,
    val precipChance: Int,
)

data class WeatherSnapshot(
    val locationName: String = "Jodhpur",
    val region: String = "Rajasthan, IN",
    val latitude: Double = 26.2389,
    val longitude: Double = 73.0243,
    val tempC: Int = 0,
    val feelsLikeC: Int = 0,
    val highC: Int = 0,
    val lowC: Int = 0,
    val humidityPercent: Int = 0,
    val windKmh: Int = 0,
    val weatherCode: Int = 0,
    val isDay: Boolean = true,
    val hourly: List<HourlyForecastItem> = emptyList(),
    val updatedAtLabel: String = "",
    val isLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val conditionLabel: String
        get() = wmoConditionLabel(weatherCode, isDay)

    val shortCondition: String
        get() = wmoShortLabel(weatherCode, isDay)

    fun displayTemp(useFahrenheit: Boolean): String =
        "${convertTemp(tempC, useFahrenheit)}°"

    fun displayFeelsLike(useFahrenheit: Boolean): String =
        "${convertTemp(feelsLikeC, useFahrenheit)}°"

    fun displayHighLow(useFahrenheit: Boolean): String =
        "H ${convertTemp(highC, useFahrenheit)}°  •  L ${convertTemp(lowC, useFahrenheit)}°"

    fun toJsonString(): String {
        val hourlyArr = JSONArray()
        hourly.forEach { item ->
            hourlyArr.put(
                JSONObject()
                    .put("h", item.hourLabel)
                    .put("t", item.tempC)
                    .put("c", item.weatherCode)
                    .put("p", item.precipChance)
            )
        }
        return JSONObject()
            .put("name", locationName)
            .put("region", region)
            .put("lat", latitude)
            .put("lon", longitude)
            .put("tempC", tempC)
            .put("feelsC", feelsLikeC)
            .put("highC", highC)
            .put("lowC", lowC)
            .put("humidity", humidityPercent)
            .put("wind", windKmh)
            .put("code", weatherCode)
            .put("isDay", isDay)
            .put("updated", updatedAtLabel)
            .put("hourly", hourlyArr)
            .toString()
    }

    companion object {
        fun fromJsonString(raw: String?): WeatherSnapshot? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                val hourlyArr = obj.optJSONArray("hourly")
                val hourlyList = buildList {
                    if (hourlyArr != null) {
                        for (i in 0 until hourlyArr.length()) {
                            val hObj = hourlyArr.optJSONObject(i) ?: continue
                            add(
                                HourlyForecastItem(
                                    hourLabel = hObj.optString("h", ""),
                                    tempC = hObj.optInt("t", 0),
                                    weatherCode = hObj.optInt("c", 0),
                                    precipChance = hObj.optInt("p", 0),
                                )
                            )
                        }
                    }
                }
                WeatherSnapshot(
                    locationName = obj.optString("name", "Jodhpur"),
                    region = obj.optString("region", "Rajasthan, IN"),
                    latitude = obj.optDouble("lat", 26.2389),
                    longitude = obj.optDouble("lon", 73.0243),
                    tempC = obj.optInt("tempC", 0),
                    feelsLikeC = obj.optInt("feelsC", 0),
                    highC = obj.optInt("highC", 0),
                    lowC = obj.optInt("lowC", 0),
                    humidityPercent = obj.optInt("humidity", 0),
                    windKmh = obj.optInt("wind", 0),
                    weatherCode = obj.optInt("code", 0),
                    isDay = obj.optBoolean("isDay", true),
                    hourly = hourlyList,
                    updatedAtLabel = obj.optString("updated", ""),
                    isLoaded = true,
                    isLoading = false,
                    errorMessage = null,
                )
            }.getOrNull()
        }
    }
}

fun convertTemp(tempC: Int, useFahrenheit: Boolean): Int =
    if (useFahrenheit) ((tempC * 9.0 / 5.0) + 32.0).roundToInt() else tempC

fun wmoConditionLabel(code: Int, isDay: Boolean): String = when (code) {
    0 -> if (isDay) "Clear Sky" else "Clear Night"
    1 -> if (isDay) "Mostly Clear" else "Mainly Clear"
    2 -> "Partly Cloudy"
    3 -> "Overcast"
    45, 48 -> "Misty Fog"
    51, 53, 55 -> "Light Drizzle"
    56, 57 -> "Freezing Drizzle"
    61, 63 -> "Rain Showers"
    65 -> "Heavy Rain"
    66, 67 -> "Freezing Rain"
    71, 73 -> "Light Snow"
    75 -> "Heavy Snow"
    77 -> "Snow Grains"
    80, 81 -> "Passing Showers"
    82 -> "Heavy Showers"
    85, 86 -> "Snow Showers"
    95 -> "Thunderstorm"
    96, 99 -> "Severe Storm"
    else -> "Atmospheric"
}

fun wmoShortLabel(code: Int, isDay: Boolean): String = when (code) {
    0, 1 -> if (isDay) "Clear" else "Night"
    2 -> "Cloudy"
    3 -> "Overcast"
    45, 48 -> "Fog"
    in 51..57 -> "Drizzle"
    in 61..67, in 80..82 -> "Rain"
    in 71..77, 85, 86 -> "Snow"
    in 95..99 -> "Storm"
    else -> "Clear"
}

val PRESET_CITIES: List<WeatherLocation> = listOf(
    WeatherLocation("Jodhpur", "Rajasthan, IN", 26.2389, 73.0243),
    WeatherLocation("Jaipur", "Rajasthan, IN", 26.9124, 75.7873),
    WeatherLocation("New Delhi", "Delhi, IN", 28.6139, 77.2090),
    WeatherLocation("Mumbai", "Maharashtra, IN", 19.0760, 72.8777),
    WeatherLocation("Bengaluru", "Karnataka, IN", 12.9716, 77.5946),
    WeatherLocation("London", "United Kingdom", 51.5074, -0.1278),
    WeatherLocation("Tokyo", "Japan", 35.6762, 139.6503),
)

/**
 * Production-ready Open-Meteo HTTPS Weather & Geocoding client.
 * Zero API keys required, lightweight OkHttp connection pool, strict timeouts for older tablets.
 */
object AuraWeatherRepository {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    fun fetchWeather(location: WeatherLocation): Result<WeatherSnapshot> = runCatching {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${location.latitude}&longitude=${location.longitude}" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,precipitation_probability,weather_code" +
            "&daily=temperature_2m_max,temperature_2m_min" +
            "&timezone=auto&forecast_days=2"

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Weather service HTTP ${response.code}")
            }
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) error("Empty weather response")

            val root = JSONObject(body)
            val current = root.getJSONObject("current")
            val currentTimeStr = current.optString("time", "") // e.g. "2026-12-24T12:00"
            val currentHourPrefix = currentTimeStr.take(13)

            val tempC = current.getDouble("temperature_2m").roundToInt()
            val feelsC = current.optDouble("apparent_temperature", tempC.toDouble()).roundToInt()
            val humidity = current.optInt("relative_humidity_2m", 0)
            val wind = current.optDouble("wind_speed_10m", 0.0).roundToInt()
            val code = current.optInt("weather_code", 0)
            val isDay = current.optInt("is_day", 1) == 1

            val daily = root.optJSONObject("daily")
            val highC = daily?.optJSONArray("temperature_2m_max")?.optDouble(0, tempC.toDouble())?.roundToInt() ?: tempC
            val lowC = daily?.optJSONArray("temperature_2m_min")?.optDouble(0, tempC.toDouble())?.roundToInt() ?: tempC

            val hourlyObj = root.optJSONObject("hourly")
            val hourlyItems = mutableListOf<HourlyForecastItem>()
            if (hourlyObj != null) {
                val times = hourlyObj.optJSONArray("time")
                val temps = hourlyObj.optJSONArray("temperature_2m")
                val precips = hourlyObj.optJSONArray("precipitation_probability")
                val codes = hourlyObj.optJSONArray("weather_code")
                if (times != null && temps != null) {
                    var startIndex = 0
                    for (i in 0 until times.length()) {
                        if (times.optString(i).startsWith(currentHourPrefix)) {
                            startIndex = i
                            break
                        }
                    }
                    val end = (startIndex + 6).coerceAtMost(times.length())
                    for (i in startIndex until end) {
                        val rawTime = times.optString(i)
                        val hh = rawTime.substringAfter("T", "00:00").take(5)
                        val label = if (i == startIndex) "Now" else hh
                        hourlyItems += HourlyForecastItem(
                            hourLabel = label,
                            tempC = temps.optDouble(i, tempC.toDouble()).roundToInt(),
                            weatherCode = codes?.optInt(i, code) ?: code,
                            precipChance = precips?.optInt(i, 0) ?: 0,
                        )
                    }
                }
            }

            val updated = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            WeatherSnapshot(
                locationName = location.name,
                region = location.region,
                latitude = location.latitude,
                longitude = location.longitude,
                tempC = tempC,
                feelsLikeC = feelsC,
                highC = highC,
                lowC = lowC,
                humidityPercent = humidity,
                windKmh = wind,
                weatherCode = code,
                isDay = isDay,
                hourly = hourlyItems,
                updatedAtLabel = updated,
                isLoaded = true,
                isLoading = false,
                errorMessage = null,
            )
        }
    }

    fun searchCities(query: String): Result<List<WeatherLocation>> = runCatching {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@runCatching emptyList()
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=en&format=json"

        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Search HTTP ${response.code}")
            val body = response.body?.string().orEmpty()
            val root = JSONObject(body)
            val results = root.optJSONArray("results") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val name = item.optString("name", "").ifBlank { continue }
                    val admin = item.optString("admin1", "")
                    val cc = item.optString("country_code", "")
                    val region = listOf(admin, cc).filter { it.isNotBlank() }.joinToString(", ")
                    add(
                        WeatherLocation(
                            name = name,
                            region = region,
                            latitude = item.optDouble("latitude", 0.0),
                            longitude = item.optDouble("longitude", 0.0),
                        )
                    )
                }
            }
        }
    }
}
