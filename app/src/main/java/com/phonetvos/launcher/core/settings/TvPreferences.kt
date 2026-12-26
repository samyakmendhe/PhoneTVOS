package com.phonetvos.launcher.core.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

enum class WallpaperPreset(
    val id: String,
    val label: String,
    val topColor: Long,
    val middleColor: Long,
    val bottomColor: Long,
    val accentGlow: Long
) {
    MIDNIGHT_AURORA(
        id = "midnight_aurora",
        label = "Midnight Aurora",
        topColor = 0xFF071124,
        middleColor = 0xFF0B1C3D,
        bottomColor = 0xFF050811,
        accentGlow = 0xFF38BDF8
    ),
    COSMIC_INDIGO(
        id = "cosmic_indigo",
        label = "Cosmic Indigo",
        topColor = 0xFF0F0B29,
        middleColor = 0xFF1F164D,
        bottomColor = 0xFF06050F,
        accentGlow = 0xFFA78BFA
    ),
    EMERALD_HORIZON(
        id = "emerald_horizon",
        label = "Emerald Horizon",
        topColor = 0xFF061B1D,
        middleColor = 0xFF0A2E2E,
        bottomColor = 0xFF04090B,
        accentGlow = 0xFF34D399
    ),
    OBSIDIAN_EMBER(
        id = "obsidian_ember",
        label = "Obsidian Ember",
        topColor = 0xFF1B0E12,
        middleColor = 0xFF2E161E,
        bottomColor = 0xFF080507,
        accentGlow = 0xFFFB923C
    ),
    GRAPHITE_STUDIO(
        id = "graphite_studio",
        label = "Graphite Studio",
        topColor = 0xFF111318,
        middleColor = 0xFF1A1F29,
        bottomColor = 0xFF07080B,
        accentGlow = 0xFF94A3B8
    );

    companion object {
        fun fromId(id: String?): WallpaperPreset =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_AURORA
    }
}

data class TvSettingsState(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.MIDNIGHT_AURORA,
    val customWallpaperUri: String? = null,
    val autoLaunchOnHdmi: Boolean = true,
    val weatherEnabled: Boolean = false,
    val weatherCity: String = "Mumbai",
    val use24HourClock: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val recentPackages: List<String> = emptyList(),
    val recentMediaUris: List<String> = emptyList(),
    val mediaPositions: Map<String, Long> = emptyMap()
)

/**
 * Persists Phone TV OS preferences, recently used apps, and media resume positions.
 */
class TvPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<TvSettingsState> = _state.asStateFlow()

    private fun load(): TvSettingsState {
        return TvSettingsState(
            wallpaperPreset = WallpaperPreset.fromId(prefs.getString(KEY_WALLPAPER, null)),
            customWallpaperUri = prefs.getString(KEY_CUSTOM_WALLPAPER_URI, null),
            autoLaunchOnHdmi = prefs.getBoolean(KEY_AUTO_LAUNCH_HDMI, true),
            weatherEnabled = prefs.getBoolean(KEY_WEATHER_ENABLED, false),
            weatherCity = prefs.getString(KEY_WEATHER_CITY, "Mumbai") ?: "Mumbai",
            use24HourClock = prefs.getBoolean(KEY_24H_CLOCK, false),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            recentPackages = readStringList(KEY_RECENT_PACKAGES),
            recentMediaUris = readStringList(KEY_RECENT_MEDIA),
            mediaPositions = readLongMap(KEY_MEDIA_POSITIONS)
        )
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        prefs.edit()
            .putString(KEY_WALLPAPER, preset.id)
            .remove(KEY_CUSTOM_WALLPAPER_URI)
            .apply()
        _state.value = _state.value.copy(wallpaperPreset = preset, customWallpaperUri = null)
    }

    fun setCustomWallpaperUri(uri: String?) {
        prefs.edit().apply {
            if (uri == null) remove(KEY_CUSTOM_WALLPAPER_URI)
            else putString(KEY_CUSTOM_WALLPAPER_URI, uri)
        }.apply()
        _state.value = _state.value.copy(customWallpaperUri = uri)
    }

    fun setAutoLaunchOnHdmi(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_LAUNCH_HDMI, enabled).apply()
        _state.value = _state.value.copy(autoLaunchOnHdmi = enabled)
    }

    fun setWeatherEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WEATHER_ENABLED, enabled).apply()
        _state.value = _state.value.copy(weatherEnabled = enabled)
    }

    fun setWeatherCity(city: String) {
        val cleaned = city.trim().ifBlank { "Mumbai" }
        prefs.edit().putString(KEY_WEATHER_CITY, cleaned).apply()
        _state.value = _state.value.copy(weatherCity = cleaned)
    }

    fun setUse24HourClock(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_24H_CLOCK, enabled).apply()
        _state.value = _state.value.copy(use24HourClock = enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _state.value = _state.value.copy(hapticsEnabled = enabled)
    }

    fun recordAppLaunch(packageName: String) {
        val updated = (listOf(packageName) + _state.value.recentPackages.filter { it != packageName })
            .take(MAX_RECENT_APPS)
        writeStringList(KEY_RECENT_PACKAGES, updated)
        _state.value = _state.value.copy(recentPackages = updated)
    }

    fun recordMediaPlayed(uriString: String, positionMs: Long) {
        val updatedRecent = (listOf(uriString) + _state.value.recentMediaUris.filter { it != uriString })
            .take(MAX_RECENT_MEDIA)
        val updatedPositions = _state.value.mediaPositions.toMutableMap().apply {
            if (positionMs > 1_000L) put(uriString, positionMs) else remove(uriString)
        }
        writeStringList(KEY_RECENT_MEDIA, updatedRecent)
        writeLongMap(KEY_MEDIA_POSITIONS, updatedPositions)
        _state.value = _state.value.copy(
            recentMediaUris = updatedRecent,
            mediaPositions = updatedPositions
        )
    }

    private fun readStringList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeStringList(key: String, values: List<String>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun readLongMap(key: String): Map<String, Long> {
        val raw = prefs.getString(key, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.optLong(k, 0L)) }
            }
        }.getOrDefault(emptyMap())
    }

    private fun writeLongMap(key: String, map: Map<String, Long>) {
        val obj = JSONObject()
        map.entries.take(50).forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(key, obj.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "phone_tv_os_prefs"
        private const val KEY_WALLPAPER = "wallpaper_preset"
        private const val KEY_CUSTOM_WALLPAPER_URI = "custom_wallpaper_uri"
        private const val KEY_AUTO_LAUNCH_HDMI = "auto_launch_hdmi"
        private const val KEY_WEATHER_ENABLED = "weather_enabled"
        private const val KEY_WEATHER_CITY = "weather_city"
        private const val KEY_24H_CLOCK = "use_24h_clock"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_RECENT_PACKAGES = "recent_packages"
        private const val KEY_RECENT_MEDIA = "recent_media"
        private const val KEY_MEDIA_POSITIONS = "media_positions"
        private const val MAX_RECENT_APPS = 12
        private const val MAX_RECENT_MEDIA = 15
    }
}
