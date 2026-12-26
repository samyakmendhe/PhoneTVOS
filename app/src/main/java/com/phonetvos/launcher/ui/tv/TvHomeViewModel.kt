package com.phonetvos.launcher.ui.tv

import com.phonetvos.launcher.PhoneTvApp
import com.phonetvos.launcher.core.apps.InstalledApp
import com.phonetvos.launcher.core.apps.LaunchResult
import com.phonetvos.launcher.core.display.DisplayDiagnostics
import com.phonetvos.launcher.core.display.ExternalDisplayInfo
import com.phonetvos.launcher.core.media.MediaItem
import com.phonetvos.launcher.core.media.MediaLibrary
import com.phonetvos.launcher.core.media.MediaType
import com.phonetvos.launcher.core.media.PlaybackState
import com.phonetvos.launcher.core.settings.TvSettingsState
import com.phonetvos.launcher.core.settings.WallpaperPreset
import com.phonetvos.launcher.core.settings.WeatherService
import com.phonetvos.launcher.core.settings.WeatherSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class TvTab(val label: String) {
    HOME("Home"),
    APPS("Apps"),
    MEDIA("Media"),
    SEARCH("Search"),
    SETTINGS("Settings")
}

data class TvUiState(
    val activeTab: TvTab = TvTab.HOME,
    val installedApps: List<InstalledApp> = emptyList(),
    val appsLoading: Boolean = true,
    val mediaLibrary: MediaLibrary = MediaLibrary(),
    val mediaLoading: Boolean = false,
    val settings: TvSettingsState = TvSettingsState(),
    val weather: WeatherSnapshot? = null,
    val weatherLoading: Boolean = false,
    val searchQuery: String = "",
    val activeDisplayInfo: ExternalDisplayInfo? = null,
    val diagnostics: DisplayDiagnostics? = null,
    val playbackState: PlaybackState = PlaybackState(),
    val activeVideoPlayer: MediaItem? = null,
    val activePhotoItems: List<MediaItem> = emptyList(),
    val activePhotoIndex: Int = -1,
    val statusBanner: String? = null
) {
    val featuredApps: List<InstalledApp>
        get() = installedApps.filter { it.isKnownFeatured || it.isLeanbackTvApp }.take(10)
            .ifEmpty { installedApps.take(10) }

    val recentApps: List<InstalledApp>
        get() {
            val byPkg = installedApps.associateBy { it.packageName }
            return settings.recentPackages.mapNotNull { byPkg[it] }
        }

    val continueWatchingMedia: List<MediaItem>
        get() {
            val byUri = (mediaLibrary.videos + mediaLibrary.audio).associateBy { it.uriString }
            val recent = settings.recentMediaUris.mapNotNull { uri ->
                byUri[uri]?.copy(lastPositionMs = settings.mediaPositions[uri] ?: 0L)
            }
            return recent.ifEmpty { mediaLibrary.videos.take(8) }
        }
}

/**
 * Controller shared by both the external HDMI [com.phonetvos.launcher.core.display.TvPresentation]
 * and the phone fullscreen TV preview mode.
 */
class TvController(
    private val app: PhoneTvApp,
    private val isExternalPresentation: Boolean
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow(
        TvUiState(
            settings = app.preferences.state.value,
            activeDisplayInfo = app.displayManager.state.value.activeExternalInfo,
            diagnostics = app.displayManager.state.value.diagnostics,
            playbackState = app.playbackEngine.state.value
        )
    )
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    init {
        scope.launch {
            app.preferences.state.collect { prefs ->
                _uiState.value = _uiState.value.copy(settings = prefs)
            }
        }
        scope.launch {
            app.displayManager.state.collect { displayState ->
                _uiState.value = _uiState.value.copy(
                    activeDisplayInfo = displayState.activeExternalInfo,
                    diagnostics = displayState.diagnostics
                )
            }
        }
        scope.launch {
            app.playbackEngine.state.collect { playback ->
                _uiState.value = _uiState.value.copy(playbackState = playback)
            }
        }
        refreshApps()
        refreshMedia()
        if (app.preferences.state.value.weatherEnabled) {
            refreshWeather()
        }
    }

    fun selectTab(tab: TvTab) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun refreshApps() {
        scope.launch {
            _uiState.value = _uiState.value.copy(appsLoading = true)
            val apps = app.appRepository.loadInstalledApps()
            _uiState.value = _uiState.value.copy(installedApps = apps, appsLoading = false)
        }
    }

    fun refreshMedia() {
        scope.launch {
            _uiState.value = _uiState.value.copy(mediaLoading = true)
            val library = app.mediaRepository.loadLibrary(app.preferences.state.value.mediaPositions)
            _uiState.value = _uiState.value.copy(mediaLibrary = library, mediaLoading = false)
        }
    }

    fun refreshWeather() {
        val city = app.preferences.state.value.weatherCity
        if (!app.preferences.state.value.weatherEnabled) {
            _uiState.value = _uiState.value.copy(weather = null, weatherLoading = false)
            return
        }
        scope.launch {
            _uiState.value = _uiState.value.copy(weatherLoading = true)
            val snapshot = WeatherService.fetchWeather(city)
            _uiState.value = _uiState.value.copy(weather = snapshot, weatherLoading = false)
        }
    }

    fun launchApp(installedApp: InstalledApp) {
        val targetDisplayId = if (isExternalPresentation) {
            app.displayManager.state.value.activeExternalDisplay?.displayId
        } else null

        val result = app.appRepository.launchApp(installedApp.packageName, targetDisplayId)
        app.preferences.recordAppLaunch(installedApp.packageName)

        val message = when (result) {
            LaunchResult.LaunchedOnTv ->
                installedApp.drmWarning ?: "Opened ${installedApp.label} on TV display"
            LaunchResult.LaunchedOnPhone ->
                installedApp.drmWarning
                    ?: if (isExternalPresentation) "Opened ${installedApp.label} on phone screen (OS/app restricted TV launch)"
                    else "Launching ${installedApp.label}"
            LaunchResult.NotFound -> "Could not launch ${installedApp.label}"
            is LaunchResult.Failed -> "Launch failed: ${result.reason}"
        }
        showBanner(message)
    }

    fun openFileManager() {
        val targetDisplayId = if (isExternalPresentation) {
            app.displayManager.state.value.activeExternalDisplay?.displayId
        } else null
        when (val result = app.appRepository.openFileManager(targetDisplayId)) {
            LaunchResult.LaunchedOnTv -> showBanner("Opened File Manager on TV display")
            LaunchResult.LaunchedOnPhone -> showBanner("Opened File Manager")
            LaunchResult.NotFound -> showBanner("No File Manager app found on this device")
            is LaunchResult.Failed -> showBanner("Unable to open File Manager: ${result.reason}")
        }
    }

    fun openSystemSettings() {
        val targetDisplayId = if (isExternalPresentation) {
            app.displayManager.state.value.activeExternalDisplay?.displayId
        } else null
        app.appRepository.openSystemSettings(targetDisplayId)
    }

    fun openDisplaySettings() {
        app.appRepository.openDisplaySettings()
    }

    fun playMedia(item: MediaItem, queue: List<MediaItem> = listOf(item)) {
        val resumePos = app.preferences.state.value.mediaPositions[item.uriString] ?: item.lastPositionMs
        app.playbackEngine.play(item, queue, resumePos)
        app.preferences.recordMediaPlayed(item.uriString, resumePos)
        if (item.type == MediaType.VIDEO) {
            _uiState.value = _uiState.value.copy(activeVideoPlayer = item)
        } else {
            showBanner("Now playing: ${item.title}")
        }
    }

    fun openPhoto(items: List<MediaItem>, index: Int) {
        if (items.isEmpty() || index !in items.indices) return
        _uiState.value = _uiState.value.copy(activePhotoItems = items, activePhotoIndex = index)
    }

    fun stepPhoto(delta: Int) {
        val items = _uiState.value.activePhotoItems
        if (items.isEmpty()) return
        val next = (_uiState.value.activePhotoIndex + delta + items.size) % items.size
        _uiState.value = _uiState.value.copy(activePhotoIndex = next)
    }

    fun closePhotoViewer() {
        _uiState.value = _uiState.value.copy(activePhotoItems = emptyList(), activePhotoIndex = -1)
    }

    fun closeVideoPlayer() {
        persistCurrentPlaybackPosition()
        app.playbackEngine.pause()
        _uiState.value = _uiState.value.copy(activeVideoPlayer = null)
        refreshMedia()
    }

    fun persistCurrentPlaybackPosition() {
        val state = app.playbackEngine.state.value
        val item = state.currentItem ?: return
        app.preferences.recordMediaPlayed(item.uriString, app.playbackEngine.player.currentPosition)
    }

    fun togglePlayPause() = app.playbackEngine.togglePlayPause()
    fun seekBy(deltaMs: Long) = app.playbackEngine.seekBy(deltaMs)
    fun seekTo(posMs: Long) = app.playbackEngine.seekTo(posMs)
    fun nextTrack() = app.playbackEngine.next()
    fun previousTrack() = app.playbackEngine.previous()
    fun stopMedia() {
        persistCurrentPlaybackPosition()
        app.playbackEngine.stopAndClear()
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        app.preferences.setWallpaperPreset(preset)
        showBanner("Wallpaper set to ${preset.label}")
    }

    fun setCustomWallpaperUri(uri: String?) {
        app.preferences.setCustomWallpaperUri(uri)
        showBanner(if (uri != null) "Custom wallpaper applied" else "Custom wallpaper cleared")
    }

    fun setAutoLaunchOnHdmi(enabled: Boolean) = app.preferences.setAutoLaunchOnHdmi(enabled)
    fun setUse24HourClock(enabled: Boolean) = app.preferences.setUse24HourClock(enabled)
    fun setHapticsEnabled(enabled: Boolean) = app.preferences.setHapticsEnabled(enabled)

    fun setWeatherEnabled(enabled: Boolean) {
        app.preferences.setWeatherEnabled(enabled)
        refreshWeather()
    }

    fun setWeatherCity(city: String) {
        app.preferences.setWeatherCity(city)
        refreshWeather()
    }

    fun refreshDiagnostics() = app.displayManager.refresh()

    fun showBanner(message: String) {
        _uiState.value = _uiState.value.copy(statusBanner = message)
    }

    fun dismissBanner() {
        _uiState.value = _uiState.value.copy(statusBanner = null)
    }

    fun handleBack(): Boolean {
        return when {
            _uiState.value.activeVideoPlayer != null -> {
                closeVideoPlayer()
                true
            }
            _uiState.value.activePhotoIndex >= 0 -> {
                closePhotoViewer()
                true
            }
            _uiState.value.activeTab != TvTab.HOME -> {
                selectTab(TvTab.HOME)
                true
            }
            else -> false
        }
    }

    fun dispose() {
        scope.cancel()
    }
}
