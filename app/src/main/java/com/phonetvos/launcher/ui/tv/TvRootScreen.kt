package com.phonetvos.launcher.ui.tv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ConnectedTv
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.media.PlaybackEngine
import com.phonetvos.launcher.core.remote.RemoteCommand
import com.phonetvos.launcher.core.remote.RemoteCommandBus
import com.phonetvos.launcher.ui.components.AmbientWallpaper
import com.phonetvos.launcher.ui.components.TvClockWidget
import com.phonetvos.launcher.ui.components.TvNavPill
import com.phonetvos.launcher.ui.theme.TvPalette
import kotlinx.coroutines.delay

@Composable
fun TvRootScreen(
    controller: TvController,
    playbackEngine: PlaybackEngine,
    remoteCommandBus: RemoteCommandBus,
    onRequestMediaPermission: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onExitPreview: (() -> Unit)? = null
) {
    val uiState by controller.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    // Collect commands dispatched from the phone virtual remote / touchpad.
    LaunchedEffect(remoteCommandBus) {
        remoteCommandBus.commands.collect { command ->
            when (command) {
                RemoteCommand.Up -> focusManager.moveFocus(FocusDirection.Up)
                RemoteCommand.Down -> focusManager.moveFocus(FocusDirection.Down)
                RemoteCommand.Left -> {
                    if (uiState.activePhotoIndex >= 0) controller.stepPhoto(-1)
                    else focusManager.moveFocus(FocusDirection.Left)
                }
                RemoteCommand.Right -> {
                    if (uiState.activePhotoIndex >= 0) controller.stepPhoto(1)
                    else focusManager.moveFocus(FocusDirection.Right)
                }
                RemoteCommand.Center -> {
                    if (uiState.activeVideoPlayer != null) controller.togglePlayPause()
                }
                RemoteCommand.Back -> {
                    if (!controller.handleBack()) onExitPreview?.invoke()
                }
                RemoteCommand.Home -> {
                    controller.closePhotoViewer()
                    if (uiState.activeVideoPlayer != null) controller.closeVideoPlayer()
                    controller.selectTab(TvTab.HOME)
                }
                RemoteCommand.Search -> {
                    controller.closePhotoViewer()
                    if (uiState.activeVideoPlayer != null) controller.closeVideoPlayer()
                    controller.selectTab(TvTab.SEARCH)
                }
                RemoteCommand.Menu -> controller.selectTab(TvTab.SETTINGS)
                RemoteCommand.PlayPause -> controller.togglePlayPause()
                RemoteCommand.Next -> {
                    if (uiState.activePhotoIndex >= 0) controller.stepPhoto(1)
                    else controller.nextTrack()
                }
                RemoteCommand.Previous -> {
                    if (uiState.activePhotoIndex >= 0) controller.stepPhoto(-1)
                    else controller.previousTrack()
                }
                RemoteCommand.Rewind -> controller.seekBy(-10_000L)
                RemoteCommand.FastForward -> controller.seekBy(10_000L)
            }
        }
    }

    // Auto-dismiss status toast banners after 4 seconds.
    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(4_000L)
            controller.dismissBanner()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    when (event.key) {
                        Key.Back, Key.Escape -> {
                            controller.handleBack()
                        }
                        Key.Search -> {
                            controller.selectTab(TvTab.SEARCH)
                            true
                        }
                        Key.MediaPlayPause -> {
                            controller.togglePlayPause()
                            true
                        }
                        Key.MediaRewind -> {
                            controller.seekBy(-10_000L)
                            true
                        }
                        Key.MediaFastForward -> {
                            controller.seekBy(10_000L)
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        AmbientWallpaper(
            preset = uiState.settings.wallpaperPreset,
            customWallpaperUri = uiState.settings.customWallpaperUri
        )

        Column(modifier = Modifier.fillMaxSize()) {
            TvTopNavigationBar(
                activeTab = uiState.activeTab,
                displayBadge = uiState.activeDisplayInfo?.resolutionBadge ?: "TV Preview",
                isExternalConnected = uiState.activeDisplayInfo != null,
                weatherEnabled = uiState.settings.weatherEnabled,
                weatherText = uiState.weather?.let { "${it.temperatureC.toInt()}° ${it.city}" },
                use24HourClock = uiState.settings.use24HourClock,
                onSelectTab = controller::selectTab,
                onExitPreview = onExitPreview
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Crossfade(
                    targetState = uiState.activeTab,
                    label = "tvTabCrossfade"
                ) { tab ->
                    when (tab) {
                        TvTab.HOME -> TvDashboardScreen(
                            uiState = uiState,
                            onLaunchApp = controller::launchApp,
                            onOpenMedia = { item, queue -> controller.playMedia(item, queue) },
                            onOpenPhoto = controller::openPhoto,
                            onOpenTab = controller::selectTab,
                            onOpenFileManager = controller::openFileManager,
                            onRequestMediaPermission = onRequestMediaPermission
                        )
                        TvTab.APPS -> TvAppsScreen(
                            uiState = uiState,
                            onLaunchApp = controller::launchApp,
                            onRefreshApps = controller::refreshApps,
                            onOpenFileManager = controller::openFileManager,
                            onOpenSystemSettings = controller::openSystemSettings
                        )
                        TvTab.MEDIA -> TvMediaCenterScreen(
                            uiState = uiState,
                            onPlayMedia = { item, queue -> controller.playMedia(item, queue) },
                            onOpenPhoto = controller::openPhoto,
                            onTogglePlayPause = controller::togglePlayPause,
                            onNextTrack = controller::nextTrack,
                            onPreviousTrack = controller::previousTrack,
                            onStopMedia = controller::stopMedia,
                            onRefreshMedia = controller::refreshMedia,
                            onRequestMediaPermission = onRequestMediaPermission
                        )
                        TvTab.SEARCH -> TvSearchScreen(
                            uiState = uiState,
                            onQueryChange = controller::updateSearchQuery,
                            onLaunchApp = controller::launchApp,
                            onPlayMedia = { item, queue -> controller.playMedia(item, queue) },
                            onOpenPhoto = controller::openPhoto
                        )
                        TvTab.SETTINGS -> TvSettingsScreen(
                            uiState = uiState,
                            onSelectWallpaper = controller::setWallpaperPreset,
                            onPickCustomWallpaper = onPickCustomWallpaper,
                            onClearCustomWallpaper = { controller.setCustomWallpaperUri(null) },
                            onToggleAutoLaunch = controller::setAutoLaunchOnHdmi,
                            onToggleWeather = controller::setWeatherEnabled,
                            onUpdateWeatherCity = controller::setWeatherCity,
                            onToggle24HourClock = controller::setUse24HourClock,
                            onToggleHaptics = controller::setHapticsEnabled,
                            onRefreshDiagnostics = controller::refreshDiagnostics,
                            onOpenDisplaySettings = controller::openDisplaySettings,
                            onOpenSystemSettings = controller::openSystemSettings
                        )
                    }
                }
            }
        }

        // Fullscreen Video Player Overlay
        if (uiState.activeVideoPlayer != null) {
            TvVideoPlayerScreen(
                playbackEngine = playbackEngine,
                playbackState = uiState.playbackState,
                onTogglePlayPause = controller::togglePlayPause,
                onSeekBy = controller::seekBy,
                onSeekTo = controller::seekTo,
                onNext = controller::nextTrack,
                onPrevious = controller::previousTrack,
                onClose = controller::closeVideoPlayer
            )
        }

        // Fullscreen Photo Viewer Overlay
        if (uiState.activePhotoIndex >= 0 && uiState.activePhotoItems.isNotEmpty()) {
            TvPhotoViewerScreen(
                items = uiState.activePhotoItems,
                currentIndex = uiState.activePhotoIndex,
                onStep = controller::stepPhoto,
                onClose = controller::closePhotoViewer
            )
        }

        // Status Banner Toast
        AnimatedVisibility(
            visible = uiState.statusBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp, start = 40.dp, end = 40.dp)
        ) {
            uiState.statusBanner?.let { banner ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xE6111827))
                        .border(1.dp, TvPalette.FocusGlow.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = banner,
                        color = TvPalette.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun TvTopNavigationBar(
    activeTab: TvTab,
    displayBadge: String,
    isExternalConnected: Boolean,
    weatherEnabled: Boolean,
    weatherText: String?,
    use24HourClock: Boolean,
    onSelectTab: (TvTab) -> Unit,
    onExitPreview: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TvPalette.Accent.copy(alpha = 0.2f))
                    .border(1.dp, TvPalette.Accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ConnectedTv,
                    contentDescription = null,
                    tint = TvPalette.Accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Phone TV OS",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TvPalette.TextPrimary
            )
        }

        // Primary Tabs
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopNavItem(TvTab.HOME, Icons.Rounded.Home, activeTab == TvTab.HOME) {
                onSelectTab(TvTab.HOME)
            }
            TopNavItem(TvTab.APPS, Icons.Rounded.Apps, activeTab == TvTab.APPS) {
                onSelectTab(TvTab.APPS)
            }
            TopNavItem(TvTab.MEDIA, Icons.Rounded.PermMedia, activeTab == TvTab.MEDIA) {
                onSelectTab(TvTab.MEDIA)
            }
            TopNavItem(TvTab.SEARCH, Icons.Rounded.Search, activeTab == TvTab.SEARCH) {
                onSelectTab(TvTab.SEARCH)
            }
            TopNavItem(TvTab.SETTINGS, Icons.Rounded.Settings, activeTab == TvTab.SETTINGS) {
                onSelectTab(TvTab.SETTINGS)
            }
        }

        Spacer(Modifier.weight(1f))

        // Optional Weather Chip
        if (weatherEnabled && weatherText != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(end = 14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x28FFFFFF))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = null,
                    tint = TvPalette.Accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = weatherText,
                    fontSize = 13.sp,
                    color = TvPalette.TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // HDMI Resolution Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(end = 16.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (isExternalConnected) TvPalette.Success.copy(alpha = 0.18f) else Color(0x22FFFFFF))
                .border(
                    1.dp,
                    if (isExternalConnected) TvPalette.Success.copy(alpha = 0.45f) else TvPalette.SurfaceBorder,
                    RoundedCornerShape(999.dp)
                )
                .padding(horizontal = 11.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isExternalConnected) TvPalette.Success else TvPalette.Warning)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = displayBadge,
                fontSize = 12.sp,
                color = TvPalette.TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }

        if (onExitPreview != null) {
            TvNavPill(
                selected = false,
                onClick = onExitPreview,
                modifier = Modifier.padding(end = 14.dp)
            ) { focused ->
                Text(
                    text = "Exit",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (focused) Color.Black else TvPalette.TextSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        TvClockWidget(use24Hour = use24HourClock)
    }
}

@Composable
private fun TopNavItem(
    tab: TvTab,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    TvNavPill(selected = selected, onClick = onClick) { focused ->
        val fg = if (focused) Color(0xFF06101E) else if (selected) TvPalette.TextPrimary else TvPalette.TextSecondary
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tab.label,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = tab.label,
                fontSize = 14.sp,
                fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Medium,
                color = fg
            )
        }
    }
}
