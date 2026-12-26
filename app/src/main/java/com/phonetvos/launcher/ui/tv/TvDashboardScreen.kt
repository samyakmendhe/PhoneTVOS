package com.phonetvos.launcher.ui.tv

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.apps.InstalledApp
import com.phonetvos.launcher.core.media.MediaItem
import com.phonetvos.launcher.core.media.MediaType
import com.phonetvos.launcher.core.util.ThumbnailLoader
import com.phonetvos.launcher.ui.components.AppIconImage
import com.phonetvos.launcher.ui.components.TvFocusableCard
import com.phonetvos.launcher.ui.theme.TvPalette

@Composable
fun TvDashboardScreen(
    uiState: TvUiState,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenMedia: (MediaItem, List<MediaItem>) -> Unit,
    onOpenPhoto: (List<MediaItem>, Int) -> Unit,
    onOpenTab: (TvTab) -> Unit,
    onOpenFileManager: () -> Unit,
    onRequestMediaPermission: () -> Unit
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { firstFocus.requestFocus() }
    }

    val heroMedia = uiState.continueWatchingMedia.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Hero Showcase Card
        item {
            HeroBanner(
                displayTitle = uiState.activeDisplayInfo?.let { "Connected: ${it.name}" }
                    ?: "Smart TV Mode Ready",
                subtitle = if (heroMedia != null) {
                    "Resume or jump back into your local media library, streaming apps, and files."
                } else {
                    "Navigate with Bluetooth remote, USB keyboard, air mouse, or your phone's virtual touchpad."
                },
                primaryButtonLabel = if (heroMedia != null) "Resume ${heroMedia.title.take(18)}" else "Open Media Center",
                onPrimaryClick = {
                    if (heroMedia != null) {
                        onOpenMedia(heroMedia, uiState.mediaLibrary.allPlayable)
                    } else {
                        onOpenTab(TvTab.MEDIA)
                    }
                },
                onSecondaryClick = { onOpenTab(TvTab.APPS) },
                firstFocus = firstFocus,
                appCount = uiState.installedApps.size,
                videoCount = uiState.mediaLibrary.videos.size,
                audioCount = uiState.mediaLibrary.audio.size,
                photoCount = uiState.mediaLibrary.photos.size,
                weatherLabel = if (uiState.settings.weatherEnabled) {
                    uiState.weather?.let { "${it.temperatureC.toInt()}°C • ${it.condition} in ${it.city}" }
                        ?: "Weather enabled — tap Settings to refresh"
                } else null
            )
        }

        // Quick Shortcut Dock
        item {
            SectionHeader("Quick Shortcuts")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    QuickActionTile("All Apps", "${uiState.installedApps.size} installed", Icons.Rounded.Apps, Color(0xFF38BDF8)) {
                        onOpenTab(TvTab.APPS)
                    }
                }
                item {
                    QuickActionTile("Videos", "${uiState.mediaLibrary.videos.size} files", Icons.Rounded.VideoLibrary, Color(0xFFA78BFA)) {
                        onOpenTab(TvTab.MEDIA)
                    }
                }
                item {
                    QuickActionTile("Music", "${uiState.mediaLibrary.audio.size} tracks", Icons.Rounded.MusicNote, Color(0xFF34D399)) {
                        onOpenTab(TvTab.MEDIA)
                    }
                }
                item {
                    QuickActionTile("Photos", "${uiState.mediaLibrary.photos.size} items", Icons.Rounded.PhotoLibrary, Color(0xFFFBBF24)) {
                        onOpenTab(TvTab.MEDIA)
                    }
                }
                item {
                    QuickActionTile("File Manager", "Browse storage", Icons.Rounded.FolderOpen, Color(0xFFFB923C)) {
                        onOpenFileManager()
                    }
                }
                item {
                    QuickActionTile("Search", "Apps & media", Icons.Rounded.Search, Color(0xFF60A5FA)) {
                        onOpenTab(TvTab.SEARCH)
                    }
                }
                item {
                    QuickActionTile("Settings", "Display & themes", Icons.Rounded.Settings, Color(0xFF94A3B8)) {
                        onOpenTab(TvTab.SETTINGS)
                    }
                }
            }
        }

        // Featured / Pinned Installed Apps
        if (uiState.featuredApps.isNotEmpty()) {
            item {
                SectionHeader("Your Apps")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.featuredApps, key = { it.packageName }) { app ->
                        AppShortcutCard(app = app, onClick = { onLaunchApp(app) })
                    }
                }
            }
        }

        // Recently Used Apps
        if (uiState.recentApps.isNotEmpty()) {
            item {
                SectionHeader("Recently Used")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.recentApps, key = { "recent_${it.packageName}" }) { app ->
                        AppShortcutCard(app = app, onClick = { onLaunchApp(app) })
                    }
                }
            }
        }

        // Continue Watching / Local Media Library
        item {
            SectionHeader(
                if (uiState.continueWatchingMedia.isNotEmpty()) "Continue & Local Media"
                else "Local Media Center"
            )
            if (!uiState.mediaLibrary.permissionGranted) {
                Box(modifier = Modifier.padding(horizontal = 36.dp)) {
                    TvFocusableCard(
                        onClick = onRequestMediaPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = TvPalette.Accent,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.width(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Grant Media Access",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TvPalette.TextPrimary
                                )
                                Text(
                                    text = "Allow reading local videos, music, and photos to build your TV media center.",
                                    fontSize = 13.sp,
                                    color = TvPalette.TextSecondary
                                )
                            }
                            Text(
                                text = "Allow",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TvPalette.Accent
                            )
                        }
                    }
                }
            } else if (uiState.continueWatchingMedia.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.continueWatchingMedia, key = { it.uriString }) { media ->
                        MediaThumbnailCard(
                            item = media,
                            onClick = { onOpenMedia(media, uiState.mediaLibrary.allPlayable) }
                        )
                    }
                }
            } else if (uiState.mediaLibrary.photos.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(uiState.mediaLibrary.photos.take(10), key = { _, it -> it.uriString }) { idx, photo ->
                        MediaThumbnailCard(
                            item = photo,
                            onClick = { onOpenPhoto(uiState.mediaLibrary.photos, idx) }
                        )
                    }
                }
            } else {
                Text(
                    text = "No local videos or music found yet. Add files to your phone or browse via File Manager.",
                    color = TvPalette.TextMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 36.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroBanner(
    displayTitle: String,
    subtitle: String,
    primaryButtonLabel: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    firstFocus: FocusRequester,
    appCount: Int,
    videoCount: Int,
    audioCount: Int,
    photoCount: Int,
    weatherLabel: String?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xD9101C36),
                        Color(0xCC0A1224),
                        Color(0xB3152A4F)
                    )
                )
            )
            .padding(horizontal = 30.dp, vertical = 26.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 24.dp)) {
                Text(
                    text = weatherLabel ?: "ANDROID TV-STYLE LAUNCHER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    color = TvPalette.Accent
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = displayTitle,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TvPalette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TvPalette.TextSecondary,
                    maxLines = 2
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TvFocusableCard(
                        onClick = onPrimaryClick,
                        focusRequester = firstFocus,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = Color.White,
                        focusedContainerColor = Color(0xFFE0F2FE)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF06101E),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = primaryButtonLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF06101E),
                                maxLines = 1
                            )
                        }
                    }

                    TvFocusableCard(
                        onClick = onSecondaryClick,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = Color(0x33FFFFFF),
                        focusedContainerColor = Color(0x55FFFFFF)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = TvPalette.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Browse Apps",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TvPalette.TextPrimary
                            )
                        }
                    }
                }
            }

            // Right compact stats column
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.End
            ) {
                HeroStatChip("Installed Apps", "$appCount")
                HeroStatChip("Local Media", "${videoCount + audioCount + photoCount}")
            }
        }
    }
}

@Composable
private fun HeroStatChip(label: String, value: String) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x28FFFFFF))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TvPalette.TextPrimary)
        Text(text = label, fontSize = 11.sp, color = TvPalette.TextMuted)
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = TvPalette.TextPrimary,
        modifier = modifier.padding(horizontal = 36.dp, vertical = 8.dp)
    )
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    TvFocusableCard(
        onClick = onClick,
        modifier = Modifier.width(178.dp).height(94.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TvPalette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TvPalette.TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AppShortcutCard(
    app: InstalledApp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TvFocusableCard(
        onClick = onClick,
        modifier = modifier.width(142.dp).height(132.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = app.label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TvPalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (app.drmWarning != null) {
                Text(
                    text = "DRM note",
                    fontSize = 10.sp,
                    color = TvPalette.Warning
                )
            }
        }
    }
}

@Composable
fun MediaThumbnailCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var thumb by remember(item.uriString) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.uriString) {
        if (item.type != MediaType.AUDIO) {
            thumb = ThumbnailLoader.load(context, item.uri, 440, 248)
        }
    }

    TvFocusableCard(
        onClick = onClick,
        modifier = modifier.width(230.dp).height(166.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb!!.asImageBitmap(),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = when (item.type) {
                            MediaType.VIDEO -> Icons.Rounded.VideoLibrary
                            MediaType.AUDIO -> Icons.Rounded.MusicNote
                            MediaType.IMAGE -> Icons.Rounded.PhotoLibrary
                        },
                        contentDescription = null,
                        tint = TvPalette.Accent,
                        modifier = Modifier.size(38.dp)
                    )
                }
                if (item.formattedDuration.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xB8000000))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = item.formattedDuration, fontSize = 10.sp, color = Color.White)
                    }
                }
            }
            if (item.progressFraction > 0.01f) {
                LinearProgressIndicator(
                    progress = { item.progressFraction },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = TvPalette.Accent,
                    trackColor = Color(0x33FFFFFF)
                )
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                Text(
                    text = item.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TvPalette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    fontSize = 11.sp,
                    color = TvPalette.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
