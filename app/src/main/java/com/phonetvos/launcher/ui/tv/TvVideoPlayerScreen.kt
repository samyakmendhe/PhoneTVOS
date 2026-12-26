package com.phonetvos.launcher.ui.tv

import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.PlayerView
import com.phonetvos.launcher.core.media.PlaybackEngine
import com.phonetvos.launcher.core.media.PlaybackState
import com.phonetvos.launcher.ui.components.TvNavPill
import com.phonetvos.launcher.ui.theme.TvPalette
import kotlinx.coroutines.delay

@Composable
fun TvVideoPlayerScreen(
    playbackEngine: PlaybackEngine,
    playbackState: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onSeekBy: (Long) -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onClose: () -> Unit
) {
    var controlsVisible by remember { mutableStateOf(true) }

    // Poll playback progress while visible.
    LaunchedEffect(Unit) {
        while (true) {
            playbackEngine.syncState()
            delay(500L)
        }
    }

    // Auto-hide controls after 5 seconds when playing.
    LaunchedEffect(controlsVisible, playbackState.isPlaying) {
        if (controlsVisible && playbackState.isPlaying) {
            delay(5_000L)
            controlsVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = playbackEngine.player
                    useController = false
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                if (view.player != playbackEngine.player) {
                    view.player = playbackEngine.player
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (playbackState.isBuffering) {
            CircularProgressIndicator(
                color = TvPalette.Accent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        playbackState.errorMessage?.let { err ->
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color(0xCC000000), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Playback Error", color = TvPalette.Danger, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(err, color = TvPalette.TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                TvNavPill(selected = true, onClick = onClose) { focused ->
                    Text(
                        "Back",
                        color = if (focused) Color.Black else Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent))
                        )
                        .padding(horizontal = 32.dp, vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TvNavPill(selected = false, onClick = onClose) { focused ->
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.ArrowBack,
                                "Back",
                                tint = if (focused) Color.Black else Color.White
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Back",
                                color = if (focused) Color.Black else Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text(
                            text = playbackState.currentItem?.title ?: "Video Player",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = playbackState.currentItem?.subtitle ?: "",
                            color = TvPalette.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                // Bottom Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6000000)))
                        )
                        .padding(horizontal = 36.dp, vertical = 26.dp)
                ) {
                    val duration = playbackState.durationMs.coerceAtLeast(1L)
                    val progress = (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

                    Slider(
                        value = progress,
                        onValueChange = { frac -> onSeekTo((frac * duration).toLong()) },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = TvPalette.Accent,
                            inactiveTrackColor = Color(0x44FFFFFF)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatTime(playbackState.positionMs), color = TvPalette.TextSecondary, fontSize = 12.sp)
                        Text(formatTime(playbackState.durationMs), color = TvPalette.TextSecondary, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerButton(Icons.Rounded.SkipPrevious, "Previous", onPrevious)
                        Spacer(Modifier.width(12.dp))
                        PlayerButton(Icons.Rounded.Replay10, "-10s") { onSeekBy(-10_000L) }
                        Spacer(Modifier.width(16.dp))
                        TvNavPill(selected = true, onClick = onTogglePlayPause) { focused ->
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = if (focused) Color.Black else Color.White,
                                modifier = Modifier.padding(14.dp).size(30.dp)
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        PlayerButton(Icons.Rounded.Forward10, "+10s") { onSeekBy(10_000L) }
                        Spacer(Modifier.width(12.dp))
                        PlayerButton(Icons.Rounded.SkipNext, "Next", onNext)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    TvNavPill(selected = false, onClick = onClick) { focused ->
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (focused) Color.Black else Color.White,
            modifier = Modifier.padding(12.dp).size(24.dp)
        )
    }
}

private fun formatTime(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    val hours = total / 3600L
    val mins = (total % 3600L) / 60L
    val secs = total % 60L
    return if (hours > 0) "%d:%02d:%02d".format(hours, mins, secs)
    else "%d:%02d".format(mins, secs)
}
