package com.phonetvos.launcher.ui.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.apps.InstalledApp
import com.phonetvos.launcher.core.media.MediaItem
import com.phonetvos.launcher.ui.theme.TvPalette

@Composable
fun TvSearchScreen(
    uiState: TvUiState,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onPlayMedia: (MediaItem, List<MediaItem>) -> Unit,
    onOpenPhoto: (List<MediaItem>, Int) -> Unit
) {
    val q = uiState.searchQuery.trim().lowercase()

    val matchingApps = remember(uiState.installedApps, q) {
        if (q.isEmpty()) uiState.featuredApps
        else uiState.installedApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    val matchingPlayable = remember(uiState.mediaLibrary, q) {
        if (q.isEmpty()) uiState.mediaLibrary.allPlayable.take(10)
        else uiState.mediaLibrary.allPlayable.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }
    }

    val matchingPhotos = remember(uiState.mediaLibrary.photos, q) {
        if (q.isEmpty()) emptyList()
        else uiState.mediaLibrary.photos.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 36.dp, vertical = 10.dp)) {
            Text(
                text = "Search",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = TvPalette.TextPrimary
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text("Search installed apps, videos, music, or photos…", color = TvPalette.TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = TvPalette.Accent) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xCC111827),
                    unfocusedContainerColor = Color(0x99111827),
                    focusedBorderColor = TvPalette.FocusRing,
                    unfocusedBorderColor = TvPalette.SurfaceBorder,
                    focusedTextColor = TvPalette.TextPrimary,
                    unfocusedTextColor = TvPalette.TextPrimary,
                    cursorColor = TvPalette.Accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                SectionHeader(if (q.isEmpty()) "Suggested Apps" else "Matching Apps (${matchingApps.size})")
                if (matchingApps.isEmpty()) {
                    Text(
                        text = "No apps match \"$q\".",
                        color = TvPalette.TextMuted,
                        modifier = Modifier.padding(horizontal = 36.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 36.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(matchingApps, key = { it.packageName }) { app ->
                            AppShortcutCard(app = app, onClick = { onLaunchApp(app) })
                        }
                    }
                }
            }

            if (matchingPlayable.isNotEmpty() || q.isNotEmpty()) {
                item {
                    SectionHeader(
                        if (q.isEmpty()) "Local Videos & Music" else "Matching Media (${matchingPlayable.size})"
                    )
                    if (matchingPlayable.isEmpty()) {
                        Text(
                            text = "No local videos or music match \"$q\".",
                            color = TvPalette.TextMuted,
                            modifier = Modifier.padding(horizontal = 36.dp)
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 36.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(matchingPlayable, key = { it.uriString }) { media ->
                                MediaThumbnailCard(
                                    item = media,
                                    onClick = { onPlayMedia(media, matchingPlayable) }
                                )
                            }
                        }
                    }
                }
            }

            if (matchingPhotos.isNotEmpty()) {
                item {
                    SectionHeader("Matching Photos (${matchingPhotos.size})")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 36.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(matchingPhotos, key = { _, it -> it.uriString }) { idx, photo ->
                            MediaThumbnailCard(
                                item = photo,
                                onClick = { onOpenPhoto(matchingPhotos, idx) }
                            )
                        }
                    }
                }
            }
        }
    }
}
