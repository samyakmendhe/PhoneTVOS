package com.phonetvos.launcher.core.display

import android.view.Display

/**
 * Snapshot of an external or internal display's capabilities reported by [android.hardware.display.DisplayManager].
 */
data class DisplayModeInfo(
    val modeId: Int,
    val width: Int,
    val height: Int,
    val refreshRate: Float
) {
    val label: String
        get() = when {
            width >= 3840 || height >= 2160 -> "4K UHD (${width}×${height} @ ${refreshRate.toInt()}Hz)"
            width >= 2560 || height >= 1440 -> "QHD (${width}×${height} @ ${refreshRate.toInt()}Hz)"
            width >= 1920 || height >= 1080 -> "1080p Full HD (${width}×${height} @ ${refreshRate.toInt()}Hz)"
            width >= 1280 || height >= 720 -> "720p HD (${width}×${height} @ ${refreshRate.toInt()}Hz)"
            else -> "${width}×${height} @ ${refreshRate.toInt()}Hz"
        }
}

data class ExternalDisplayInfo(
    val displayId: Int,
    val name: String,
    val width: Int,
    val height: Int,
    val refreshRate: Float,
    val densityDpi: Int,
    val isPresentation: Boolean,
    val isHdrCapable: Boolean,
    val supports4k: Boolean,
    val supportedModes: List<DisplayModeInfo>,
    val stateLabel: String
) {
    val resolutionBadge: String
        get() = when {
            width >= 3840 || height >= 2160 -> "4K ${refreshRate.toInt()}Hz"
            width >= 2560 || height >= 1440 -> "1440p ${refreshRate.toInt()}Hz"
            width >= 1920 || height >= 1080 -> "1080p ${refreshRate.toInt()}Hz"
            width >= 1280 || height >= 720 -> "720p ${refreshRate.toInt()}Hz"
            else -> "${width}×${height}"
        }
}

data class DisplayDiagnostics(
    val androidVersion: String,
    val apiLevel: Int,
    val deviceModel: String,
    val presentationApiAvailable: Boolean,
    val totalDisplays: Int,
    val externalDisplays: List<ExternalDisplayInfo>,
    val defaultDisplaySummary: String,
    val supportsMultiDisplayLaunch: Boolean,
    val compatibilityNote: String
) {
    val hasExternalDisplay: Boolean
        get() = externalDisplays.isNotEmpty()
}

data class RawDisplayState(
    val activeExternalDisplay: Display? = null,
    val activeExternalInfo: ExternalDisplayInfo? = null,
    val allExternalDisplays: List<ExternalDisplayInfo> = emptyList(),
    val diagnostics: DisplayDiagnostics? = null
)
