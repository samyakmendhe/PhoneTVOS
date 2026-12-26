package com.phonetvos.launcher.core.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Display
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors external HDMI / USB-C DisplayPort / Wi-Fi displays using [DisplayManager].
 * Gracefully handles hot-plugging (connect/disconnect/mode change) without restarting the app.
 */
class ExternalDisplayManager(context: Context) {

    private val appContext = context.applicationContext
    private val displayManager =
        appContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(RawDisplayState())
    val state: StateFlow<RawDisplayState> = _state.asStateFlow()

    private var listening = false

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refresh()
        override fun onDisplayRemoved(displayId: Int) = refresh()
        override fun onDisplayChanged(displayId: Int) = refresh()
    }

    fun startListening() {
        if (listening) return
        listening = true
        displayManager.registerDisplayListener(displayListener, mainHandler)
        refresh()
    }

    fun stopListening() {
        if (!listening) return
        listening = false
        displayManager.unregisterDisplayListener(displayListener)
    }

    fun refresh() {
        val allDisplays = displayManager.displays.orEmpty()
        val presentationIds = displayManager
            .getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            .map { it.displayId }
            .toSet()

        val defaultDisplay = displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val externalPairs = allDisplays
            .filter { it.displayId != Display.DEFAULT_DISPLAY }
            .filter { it.state != Display.STATE_OFF }
            .map { display -> display to inspectDisplay(display, display.displayId in presentationIds) }

        // Prefer presentation-capable displays, then highest pixel count.
        val preferred = externalPairs.maxByOrNull { (_, info) ->
            (if (info.isPresentation) 10_000_000L else 0L) + info.width.toLong() * info.height.toLong()
        }

        val defaultSummary = if (defaultDisplay != null) {
            val mode = defaultDisplay.mode
            "${mode.physicalWidth}×${mode.physicalHeight} @ ${mode.refreshRate.toInt()}Hz"
        } else {
            "Unknown"
        }

        val note = when {
            externalPairs.isNotEmpty() ->
                "External display detected. Ready for dedicated Smart TV Presentation mode."
            else ->
                "No external HDMI/USB-C display detected right now. Note: not all Android phones support " +
                    "DisplayPort Alt Mode over USB-C — some ports only support charging and data."
        }

        val diagnostics = DisplayDiagnostics(
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            apiLevel = Build.VERSION.SDK_INT,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            presentationApiAvailable = true,
            totalDisplays = allDisplays.size,
            externalDisplays = externalPairs.map { it.second },
            defaultDisplaySummary = defaultSummary,
            supportsMultiDisplayLaunch = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O,
            compatibilityNote = note
        )

        _state.value = RawDisplayState(
            activeExternalDisplay = preferred?.first,
            activeExternalInfo = preferred?.second,
            allExternalDisplays = externalPairs.map { it.second },
            diagnostics = diagnostics
        )
    }

    @Suppress("DEPRECATION")
    private fun inspectDisplay(display: Display, isPresentation: Boolean): ExternalDisplayInfo {
        val currentMode = display.mode
        val supportedModes = runCatching {
            display.supportedModes.map {
                DisplayModeInfo(
                    modeId = it.modeId,
                    width = it.physicalWidth,
                    height = it.physicalHeight,
                    refreshRate = it.refreshRate
                )
            }.sortedWith(compareByDescending<DisplayModeInfo> { it.width * it.height }
                .thenByDescending { it.refreshRate })
        }.getOrDefault(emptyList())

        val metrics = DisplayMetrics()
        runCatching { display.getRealMetrics(metrics) }

        val width = currentMode?.physicalWidth ?: metrics.widthPixels
        val height = currentMode?.physicalHeight ?: metrics.heightPixels
        val refreshRate = currentMode?.refreshRate ?: display.refreshRate

        val hdrCapable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching { display.hdrCapabilities?.supportedHdrTypes?.isNotEmpty() == true }
                .getOrDefault(false)
        } else {
            false
        }

        val supports4k = supportedModes.any { it.width >= 3840 || it.height >= 2160 } ||
            width >= 3840 || height >= 2160

        val stateLabel = when (display.state) {
            Display.STATE_ON -> "Active"
            Display.STATE_DOZE -> "Standby"
            Display.STATE_OFF -> "Off"
            else -> "Connected"
        }

        return ExternalDisplayInfo(
            displayId = display.displayId,
            name = display.name ?: "External TV Display",
            width = width,
            height = height,
            refreshRate = refreshRate,
            densityDpi = metrics.densityDpi,
            isPresentation = isPresentation,
            isHdrCapable = hdrCapable,
            supports4k = supports4k,
            supportedModes = supportedModes,
            stateLabel = stateLabel
        )
    }
}
