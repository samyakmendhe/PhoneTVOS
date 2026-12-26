package com.phonetvos.launcher

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.phonetvos.launcher.core.display.TvPresentation
import com.phonetvos.launcher.ui.phone.PhoneHubScreen
import com.phonetvos.launcher.ui.phone.PhoneRemoteScreen
import com.phonetvos.launcher.ui.theme.PhoneTvTheme
import com.phonetvos.launcher.ui.tv.TvController
import com.phonetvos.launcher.ui.tv.TvRootScreen

/**
 * Main host activity coordinating:
 * - External HDMI display detection via [com.phonetvos.launcher.core.display.ExternalDisplayManager]
 * - Dedicated [TvPresentation] running the 10-foot TV launcher on the TV
 * - Phone virtual remote + touchpad UI while presenting
 * - Fullscreen landscape TV preview mode when no HDMI display is attached
 */
class MainActivity : ComponentActivity() {

    private lateinit var app: PhoneTvApp
    private lateinit var previewController: TvController
    private var presentationController: TvController? = null
    private var tvPresentation: TvPresentation? = null

    private var previewModeActive by mutableStateOf(false)
    private var presentingOnTv by mutableStateOf(false)
    private var remoteViewRequested by mutableStateOf(false)

    private val mediaPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        previewController.refreshMedia()
        presentationController?.refreshMedia()
    }

    private val wallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            app.preferences.setCustomWallpaperUri(uri.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        app = application as PhoneTvApp
        previewController = TvController(app = app, isExternalPresentation = false)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        app.displayManager.startListening()

        setContent {
            PhoneTvTheme {
                val displayState by app.displayManager.state.collectAsState()
                val settings by app.preferences.state.collectAsState()
                val externalDisplay = displayState.activeExternalDisplay
                val externalInfo = displayState.activeExternalInfo

                // Automatically launch or dismiss TvPresentation on HDMI connect/disconnect.
                LaunchedEffect(externalDisplay?.displayId, settings.autoLaunchOnHdmi) {
                    if (externalDisplay != null && settings.autoLaunchOnHdmi) {
                        startTvPresentation()
                    } else if (externalDisplay == null && tvPresentation != null) {
                        stopTvPresentation()
                    }
                }

                // Switch orientation and system bars depending on mode.
                LaunchedEffect(previewModeActive) {
                    applyWindowMode(fullscreenLandscape = previewModeActive)
                }

                when {
                    previewModeActive -> {
                        TvRootScreen(
                            controller = previewController,
                            playbackEngine = app.playbackEngine,
                            remoteCommandBus = app.remoteCommandBus,
                            onRequestMediaPermission = ::requestMediaPermissions,
                            onPickCustomWallpaper = ::pickCustomWallpaper,
                            onExitPreview = { previewModeActive = false }
                        )
                    }

                    presentingOnTv && remoteViewRequested -> {
                        PhoneRemoteScreen(
                            externalDisplay = externalInfo,
                            hapticsEnabled = settings.hapticsEnabled,
                            onCommand = { cmd -> app.remoteCommandBus.send(cmd) },
                            onVolumeUp = { app.volumeController.volumeUp() },
                            onVolumeDown = { app.volumeController.volumeDown() },
                            onVolumeMute = { app.volumeController.toggleMute() },
                            onStopTvSession = {
                                stopTvPresentation()
                                remoteViewRequested = false
                            }
                        )
                    }

                    else -> {
                        PhoneHubScreen(
                            externalDisplay = externalInfo,
                            diagnostics = displayState.diagnostics,
                            isPresentingOnTv = presentingOnTv,
                            onStartTvOnExternal = {
                                startTvPresentation()
                                remoteViewRequested = true
                            },
                            onOpenRemote = { remoteViewRequested = true },
                            onLaunchPreviewTvMode = { previewModeActive = true },
                            onRefreshDisplays = { app.displayManager.refresh() },
                            onOpenDisplaySettings = { app.appRepository.openDisplaySettings() }
                        )
                    }
                }
            }
        }
    }

    private fun startTvPresentation() {
        val display = app.displayManager.state.value.activeExternalDisplay ?: return
        if (tvPresentation?.display?.displayId == display.displayId && tvPresentation?.isShowing == true) {
            presentingOnTv = true
            return
        }

        stopTvPresentation()

        val controller = TvController(app = app, isExternalPresentation = true)
        presentationController = controller

        runCatching {
            val presentation = TvPresentation(
                outerContext = this,
                display = display,
                app = app,
                controller = controller,
                onRequestMediaPermission = ::requestMediaPermissions,
                onPickCustomWallpaper = ::pickCustomWallpaper
            )
            presentation.setOnDismissListener {
                presentingOnTv = false
            }
            presentation.show()
            tvPresentation = presentation
            presentingOnTv = true
            remoteViewRequested = true
        }.onFailure {
            controller.dispose()
            presentationController = null
            tvPresentation = null
            presentingOnTv = false
        }
    }

    private fun stopTvPresentation() {
        runCatching { tvPresentation?.dismiss() }
        tvPresentation = null
        presentationController?.dispose()
        presentationController = null
        presentingOnTv = false
    }

    private fun requestMediaPermissions() {
        mediaPermissionLauncher.launch(app.mediaRepository.requiredPermissions())
    }

    private fun pickCustomWallpaper() {
        wallpaperPickerLauncher.launch(arrayOf("image/*"))
    }

    private fun applyWindowMode(fullscreenLandscape: Boolean) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (fullscreenLandscape) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onResume() {
        super.onResume()
        app.displayManager.refresh()
        previewController.refreshMedia()
        presentationController?.refreshMedia()
    }

    override fun onPause() {
        previewController.persistCurrentPlaybackPosition()
        presentationController?.persistCurrentPlaybackPosition()
        super.onPause()
    }

    override fun onDestroy() {
        stopTvPresentation()
        previewController.dispose()
        super.onDestroy()
    }
}
