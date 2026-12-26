package com.phonetvos.launcher.core.apps

import android.graphics.drawable.Drawable

enum class AppCategory(val label: String) {
    FEATURED("Featured"),
    STREAMING("Streaming"),
    MEDIA("Media & Files"),
    WEB("Web & Store"),
    SYSTEM("System"),
    ALL("All Apps")
}

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val category: AppCategory,
    val isLeanbackTvApp: Boolean,
    val isKnownFeatured: Boolean,
    val drmWarning: String? = null,
    val isInternalTool: Boolean = false
)

/**
 * Curated metadata for well-known TV/media apps (only shown if actually installed,
 * or clearly flagged as "Not Installed" in the optional quick-status diagnostics).
 */
data class KnownAppSpec(
    val packages: List<String>,
    val displayName: String,
    val category: AppCategory,
    val drmWarning: String? = null
)

object KnownApps {
    val catalog = listOf(
        KnownAppSpec(
            packages = listOf("com.google.android.youtube.tv", "com.google.android.youtube"),
            displayName = "YouTube",
            category = AppCategory.STREAMING
        ),
        KnownAppSpec(
            packages = listOf("com.netflix.mediaclient"),
            displayName = "Netflix",
            category = AppCategory.STREAMING,
            drmWarning = "Netflix enforces HDCP/DRM checks. External HDMI playback may be blocked or limited depending on phone & adapter."
        ),
        KnownAppSpec(
            packages = listOf("com.spotify.music"),
            displayName = "Spotify",
            category = AppCategory.STREAMING
        ),
        KnownAppSpec(
            packages = listOf("org.videolan.vlc"),
            displayName = "VLC Media Player",
            category = AppCategory.MEDIA
        ),
        KnownAppSpec(
            packages = listOf("com.mxtech.videoplayer.pro", "com.mxtech.videoplayer.ad"),
            displayName = "MX Player",
            category = AppCategory.MEDIA
        ),
        KnownAppSpec(
            packages = listOf("com.android.chrome"),
            displayName = "Google Chrome",
            category = AppCategory.WEB
        ),
        KnownAppSpec(
            packages = listOf("com.android.vending"),
            displayName = "Google Play Store",
            category = AppCategory.WEB
        ),
        KnownAppSpec(
            packages = listOf(
                "com.google.android.apps.nbu.files",
                "com.android.documentsui",
                "com.sec.android.app.myfiles",
                "com.mi.android.globalFileexplorer",
                "com.coloros.filemanager"
            ),
            displayName = "File Manager",
            category = AppCategory.MEDIA
        )
    )

    val byPackage: Map<String, KnownAppSpec> = buildMap {
        for (spec in catalog) {
            for (pkg in spec.packages) {
                put(pkg, spec)
            }
        }
    }
}
