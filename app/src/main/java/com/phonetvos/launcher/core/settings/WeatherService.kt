package com.phonetvos.launcher.core.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WeatherSnapshot(
    val city: String,
    val temperatureC: Double,
    val condition: String,
    val isAvailable: Boolean = true
)

/**
 * Optional live weather fetcher backed by Open-Meteo (free, no API key required).
 * Returns null gracefully when offline or when city lookup fails.
 */
object WeatherService {

    suspend fun fetchWeather(city: String): WeatherSnapshot? = withContext(Dispatchers.IO) {
        val trimmed = city.trim()
        if (trimmed.isEmpty()) return@withContext null

        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val geoUrl =
                "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json"
            val geoJson = JSONObject(httpGet(geoUrl))
            val results = geoJson.optJSONArray("results") ?: return@withContext null
            if (results.length() == 0) return@withContext null

            val first = results.getJSONObject(0)
            val lat = first.getDouble("latitude")
            val lon = first.getDouble("longitude")
            val resolvedName = first.optString("name", trimmed)

            val forecastUrl =
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code"
            val forecastJson = JSONObject(httpGet(forecastUrl))
            val current = forecastJson.getJSONObject("current")
            val temp = current.getDouble("temperature_2m")
            val code = current.optInt("weather_code", -1)

            WeatherSnapshot(
                city = resolvedName,
                temperatureC = temp,
                condition = weatherCodeToText(code)
            )
        }.getOrNull()
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            requestMethod = "GET"
        }
        try {
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun weatherCodeToText(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67 -> "Rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Showers"
        85, 86 -> "Snow Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Current"
    }
}
