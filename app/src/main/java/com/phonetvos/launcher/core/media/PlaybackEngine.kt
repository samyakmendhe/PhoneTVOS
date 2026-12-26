package com.phonetvos.launcher.core.media

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackState(
    val currentItem: MediaItem? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isBuffering: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Shared Media3 (ExoPlayer) engine for local video and music playback with resume position support.
 */
class PlaybackEngine(context: Context) {

    private val appContext = context.applicationContext

    val player: ExoPlayer = ExoPlayer.Builder(appContext)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build(),
            true
        )
        .build()

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var currentQueue: List<MediaItem> = emptyList()
    private var currentIndex: Int = -1

    init {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                syncState()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                syncState(isBuffering = playbackState == Player.STATE_BUFFERING)
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.localizedMessage ?: "Playback failed for this file."
                )
            }
        })
    }

    fun play(item: MediaItem, queue: List<MediaItem> = listOf(item), resumeFromMs: Long = 0L) {
        currentQueue = if (queue.isNotEmpty()) queue else listOf(item)
        currentIndex = currentQueue.indexOfFirst { it.uriString == item.uriString }.coerceAtLeast(0)

        val media3Item = Media3Item.fromUri(item.uri)
        player.setMediaItem(media3Item)
        player.prepare()
        if (resumeFromMs > 2_000L && (item.durationMs == 0L || resumeFromMs < item.durationMs - 5_000L)) {
            player.seekTo(resumeFromMs)
        }
        player.playWhenReady = true
        _state.value = PlaybackState(
            currentItem = item,
            isPlaying = true,
            positionMs = resumeFromMs,
            durationMs = item.durationMs,
            errorMessage = null
        )
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
        syncState()
    }

    fun seekBy(deltaMs: Long) {
        val target = (player.currentPosition + deltaMs).coerceIn(0L, player.duration.coerceAtLeast(0L))
        player.seekTo(target)
        syncState()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs.coerceIn(0L, player.duration.coerceAtLeast(0L)))
        syncState()
    }

    fun next(): MediaItem? {
        if (currentQueue.isEmpty()) return null
        currentIndex = (currentIndex + 1) % currentQueue.size
        val nextItem = currentQueue[currentIndex]
        play(nextItem, currentQueue, 0L)
        return nextItem
    }

    fun previous(): MediaItem? {
        if (currentQueue.isEmpty()) return null
        if (player.currentPosition > 5_000L) {
            seekTo(0L)
            return currentQueue.getOrNull(currentIndex)
        }
        currentIndex = if (currentIndex - 1 < 0) currentQueue.lastIndex else currentIndex - 1
        val prevItem = currentQueue[currentIndex]
        play(prevItem, currentQueue, 0L)
        return prevItem
    }

    fun syncState(isBuffering: Boolean = player.playbackState == Player.STATE_BUFFERING) {
        val current = _state.value
        _state.value = current.copy(
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = player.duration.coerceAtLeast(current.currentItem?.durationMs ?: 0L),
            isBuffering = isBuffering
        )
    }

    fun pause() {
        player.pause()
        syncState()
    }

    fun stopAndClear() {
        player.stop()
        player.clearMediaItems()
        _state.value = PlaybackState()
    }

    fun release() {
        player.release()
    }
}
