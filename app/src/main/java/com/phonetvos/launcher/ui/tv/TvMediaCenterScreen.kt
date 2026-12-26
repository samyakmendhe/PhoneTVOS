package com.phonetvos.launcher.ui.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.media.MediaItem
import com.phonetvos.launcher.core.media.MediaType
import com.phonetvos.launcher.ui.components.TvFocusableCard
import com.phonetvos.launcher.ui.components.TvNavPill
import com.phonetvos.launcher.ui.theme.TvPalette

@Composable
fun TvMediaCenterScreen(
    uiState: TvUiState,
    onPlayMedia: (MediaItem, List<MediaItem>) -> Unit,
    onOpenPhoto: (List<MediaItem>, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onStopMedia: () -> Unit,
    onRefreshMedia: () -> Unit,
    onRequestMediaPermission: () -> Unit
) {
    var selectedType by remember { mutableStateOf(MediaType.VIDEO) }
    val lib = uiState.mediaLibrary

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Media Center",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TvPalette.TextPrimary
                )
                Text(
                    text = "Local playback powered by Media3 (ExoPlayer)",
                    fontSize = 13.sp,
                    color = TvPalette.TextMuted
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MediaTypePill("Videos (${lib.videos.size})", Icons.Rounded.VideoLibrary, selectedType == MediaType.VIDEO) {
                    selectedType = MediaType.VIDEO
                }
                MediaTypePill("Music (${lib.audio.size})", Icons.Rounded.MusicNote, selectedType == MediaType.AUDIO) {
                    selectedType = MediaType.AUDIO
                }
                MediaTypePill("Photos (${lib.photos.size})", Icons.Rounded.PhotoLibrary, selectedType == MediaType.IMAGE) {
                    selectedType = MediaType.IMAGE
                }
                TvNavPill(selected = false, onClick = onRefreshMedia) { focused ->
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh media",
                        tint = if (focused) Color.Black else TvPalette.TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp).size(18.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                !lib.permissionGranted -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 48.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = TvPalette.Accent,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Media permission needed",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TvPalette.TextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Grant access to read local videos, music, and photos from your phone storage.",
                            fontSize = 14.sp,
                            color = TvPalette.TextSecondary
                        )
                        Spacer(Modifier.height(20.dp))
                        TvFocusableCard(
                            onClick = onRequestMediaPermission,
                            containerColor = TvPalette.Accent,
                            focusedContainerColor = Color.White,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Grant Media Access",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF04101D),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
                uiState.mediaLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = TvPalette.Accent)
                    }
                }
                else -> {
                    val items = when (selectedType) {
                        MediaType.VIDEO -> lib.videos
                        MediaType.AUDIO -> lib.audio
                        MediaType.IMAGE -> lib.photos
                    }
                    if (items.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No ${selectedType.label.lowercase()} files found on this device.",
                                color = TvPalette.TextMuted,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 220.dp),
                            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (selectedType == MediaType.IMAGE) {
                                itemsIndexed(items, key = { _, it -> it.uriString }) { index, item ->
                                    MediaThumbnailCard(
                                        item = item,
                                        onClick = { onOpenPhoto(items, index) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                items(items, key = { it.uriString }) { item ->
                                    MediaThumbnailCard(
                                        item = item,
                                        onClick = { onPlayMedia(item, items) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Now-Playing Bar for Music / Background Playback
        val current = uiState.playbackState.currentItem
        if (current != null && uiState.activeVideoPlayer == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE6111827))
                    .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.MusicNote, null, tint = TvPalette.Accent, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = current.title,
                        color = TvPalette.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = current.subtitle,
                        color = TvPalette.TextMuted,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TvNavPill(selected = false, onClick = onPreviousTrack) { focused ->
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            "Previous",
                            tint = if (focused) Color.Black else TvPalette.TextPrimary,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    TvNavPill(selected = true, onClick = onTogglePlayPause) { focused ->
                        Icon(
                            if (uiState.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            "Play/Pause",
                            tint = if (focused) Color.Black else TvPalette.TextPrimary,
                            modifier = Modifier.padding(8.dp).size(22.dp)
                        )
                    }
                    TvNavPill(selected = false, onClick = onNextTrack) { focused ->
                        Icon(
                            Icons.Rounded.SkipNext,
                            "Next",
                            tint = if (focused) Color.Black else TvPalette.TextPrimary,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    TvNavPill(selected = false, onClick = onStopMedia) { focused ->
                        Icon(
                            Icons.Rounded.Close,
                            "Stop",
                            tint = if (focused) Color.Black else TvPalette.TextMuted,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaTypePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    TvNavPill(selected = selected, onClick = onClick) { focused ->
        val fg = if (focused) Color.Black else if (selected) TvPalette.TextPrimary else TvPalette.TextSecondary
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 13.sp, color = fg, fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Medium)
        }
    }
}
