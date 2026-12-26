package com.phonetvos.launcher.core.media

import android.net.Uri

enum class MediaType(val label: String) {
    VIDEO("Video"),
    AUDIO("Music"),
    IMAGE("Photo")
}

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val title: String,
    val subtitle: String,
    val type: MediaType,
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val dateModifiedSec: Long = 0L,
    val lastPositionMs: Long = 0L
) {
    val uriString: String get() = uri.toString()

    val formattedDuration: String
        get() {
            if (durationMs <= 0L) return ""
            val totalSeconds = durationMs / 1000L
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            val seconds = totalSeconds % 60L
            return if (hours > 0) {
                "%d:%02d:%02d".format(hours, minutes, seconds)
            } else {
                "%d:%02d".format(minutes, seconds)
            }
        }

    val progressFraction: Float
        get() = if (durationMs > 0L && lastPositionMs > 0L) {
            (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

data class MediaLibrary(
    val videos: List<MediaItem> = emptyList(),
    val audio: List<MediaItem> = emptyList(),
    val photos: List<MediaItem> = emptyList(),
    val permissionGranted: Boolean = false
) {
    val allPlayable: List<MediaItem> get() = videos + audio
    val isEmpty: Boolean get() = videos.isEmpty() && audio.isEmpty() && photos.isEmpty()
}
