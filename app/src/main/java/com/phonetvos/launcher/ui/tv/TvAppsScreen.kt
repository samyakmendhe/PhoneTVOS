package com.phonetvos.launcher.ui.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.apps.AppCategory
import com.phonetvos.launcher.core.apps.InstalledApp
import com.phonetvos.launcher.ui.components.TvNavPill
import com.phonetvos.launcher.ui.theme.TvPalette

@Composable
fun TvAppsScreen(
    uiState: TvUiState,
    onLaunchApp: (InstalledApp) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenFileManager: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }

    val filtered = remember(uiState.installedApps, selectedCategory) {
        when (selectedCategory) {
            AppCategory.ALL -> uiState.installedApps
            AppCategory.FEATURED -> uiState.installedApps.filter { it.isKnownFeatured || it.isLeanbackTvApp }
            else -> uiState.installedApps.filter { it.category == selectedCategory }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Installed Applications",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TvPalette.TextPrimary
                )
                Text(
                    text = "${filtered.size} launchable Android apps via PackageManager",
                    fontSize = 13.sp,
                    color = TvPalette.TextMuted
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvNavPill(selected = false, onClick = onOpenFileManager) { focused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.FolderOpen,
                            null,
                            tint = if (focused) Color.Black else TvPalette.TextPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Files",
                            color = if (focused) Color.Black else TvPalette.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
                TvNavPill(selected = false, onClick = onOpenSystemSettings) { focused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            null,
                            tint = if (focused) Color.Black else TvPalette.TextPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "System",
                            color = if (focused) Color.Black else TvPalette.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
                TvNavPill(selected = false, onClick = onRefreshApps) { focused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            null,
                            tint = if (focused) Color.Black else TvPalette.TextPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Refresh",
                            color = if (focused) Color.Black else TvPalette.TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Category Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf(
                AppCategory.ALL,
                AppCategory.FEATURED,
                AppCategory.STREAMING,
                AppCategory.MEDIA,
                AppCategory.WEB,
                AppCategory.SYSTEM
            )
            items(categories) { category ->
                val isSelected = selectedCategory == category
                TvNavPill(selected = isSelected, onClick = { selectedCategory = category }) { focused ->
                    Text(
                        text = category.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected || focused) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (focused) Color.Black else if (isSelected) TvPalette.TextPrimary else TvPalette.TextSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (uiState.appsLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = TvPalette.Accent)
                Spacer(Modifier.height(12.dp))
                Text("Scanning installed apps…", color = TvPalette.TextSecondary)
            }
        } else if (filtered.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No apps found in ${selectedCategory.label}.",
                    color = TvPalette.TextMuted,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppShortcutCard(app = app, onClick = { onLaunchApp(app) })
                }
            }
        }
    }
}
