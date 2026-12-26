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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ConnectedTv
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.settings.WallpaperPreset
import com.phonetvos.launcher.ui.components.TvFocusableCard
import com.phonetvos.launcher.ui.components.TvNavPill
import com.phonetvos.launcher.ui.theme.TvPalette

@Composable
fun TvSettingsScreen(
    uiState: TvUiState,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onClearCustomWallpaper: () -> Unit,
    onToggleAutoLaunch: (Boolean) -> Unit,
    onToggleWeather: (Boolean) -> Unit,
    onUpdateWeatherCity: (String) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onRefreshDiagnostics: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    val settings = uiState.settings
    val diag = uiState.diagnostics
    var cityInput by remember(settings.weatherCity) { mutableStateOf(settings.weatherCity) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "TV Settings & Diagnostics",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = TvPalette.TextPrimary
            )
            Text(
                text = "Customize wallpapers, external HDMI display behavior, weather, and preferences.",
                fontSize = 13.sp,
                color = TvPalette.TextMuted
            )
        }

        // Wallpaper Picker
        item {
            SettingsCard(title = "Wallpapers & Ambient Themes") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(WallpaperPreset.entries) { preset ->
                        val selected = settings.customWallpaperUri == null && settings.wallpaperPreset == preset
                        TvFocusableCard(
                            onClick = { onSelectWallpaper(preset) },
                            modifier = Modifier.width(156.dp).height(88.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(preset.topColor), Color(preset.middleColor), Color(preset.accentGlow).copy(alpha = 0.5f))
                                        )
                                    )
                                    .padding(10.dp)
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.align(Alignment.TopEnd).size(18.dp)
                                    )
                                }
                                Text(
                                    text = preset.label,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvNavPill(selected = settings.customWallpaperUri != null, onClick = onPickCustomWallpaper) { focused ->
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Image, null, tint = if (focused) Color.Black else TvPalette.TextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Choose Custom Image",
                                fontSize = 13.sp,
                                color = if (focused) Color.Black else TvPalette.TextPrimary
                            )
                        }
                    }
                    if (settings.customWallpaperUri != null) {
                        TvNavPill(selected = false, onClick = onClearCustomWallpaper) { focused ->
                            Text(
                                "Clear Custom Image",
                                fontSize = 13.sp,
                                color = if (focused) Color.Black else TvPalette.TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // General Preferences
        item {
            SettingsCard(title = "Preferences") {
                SettingToggleRow(
                    title = "Auto-launch TV Mode on HDMI connect",
                    subtitle = "Automatically present the Smart TV launcher when an external display is detected.",
                    checked = settings.autoLaunchOnHdmi,
                    onCheckedChange = onToggleAutoLaunch
                )
                Spacer(Modifier.height(10.dp))
                SettingToggleRow(
                    title = "24-hour clock format",
                    subtitle = "Display time in 24-hour format on the TV top bar.",
                    checked = settings.use24HourClock,
                    onCheckedChange = onToggle24HourClock
                )
                Spacer(Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Phone remote haptic feedback",
                    subtitle = "Subtle vibration when tapping virtual remote buttons.",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = onToggleHaptics
                )
            }
        }

        // Optional Weather
        item {
            SettingsCard(title = "Weather Widget (Optional)") {
                SettingToggleRow(
                    title = "Enable live weather chip",
                    subtitle = "Fetches current temperature via Open-Meteo (no API key required). Stays hidden when offline.",
                    checked = settings.weatherEnabled,
                    onCheckedChange = onToggleWeather
                )
                if (settings.weatherEnabled) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = cityInput,
                            onValueChange = { cityInput = it },
                            singleLine = true,
                            label = { Text("City", color = TvPalette.TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TvPalette.Accent,
                                unfocusedBorderColor = TvPalette.SurfaceBorder,
                                focusedTextColor = TvPalette.TextPrimary,
                                unfocusedTextColor = TvPalette.TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        TvNavPill(selected = true, onClick = { onUpdateWeatherCity(cityInput) }) { focused ->
                            Text(
                                "Update",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (focused) Color.Black else Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // External Display Diagnostics
        item {
            SettingsCard(title = "External Display Diagnostics") {
                if (diag != null) {
                    DiagRow("Device", diag.deviceModel)
                    DiagRow("Android Version", "Android ${diag.androidVersion} (API ${diag.apiLevel})")
                    DiagRow("Phone Screen", diag.defaultDisplaySummary)
                    DiagRow("Displays Detected", "${diag.totalDisplays} total • ${diag.externalDisplays.size} external")
                    DiagRow("Multi-Display App Launch", if (diag.supportsMultiDisplayLaunch) "Supported by API (OS/app may restrict)" else "Not supported")
                    diag.externalDisplays.forEach { ext ->
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(TvPalette.Success.copy(alpha = 0.12f))
                                .border(1.dp, TvPalette.Success.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ConnectedTv, null, tint = TvPalette.Success, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(ext.name, color = TvPalette.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "${ext.width}×${ext.height} @ ${ext.refreshRate.toInt()}Hz • 4K: ${if (ext.supports4k) "Yes" else "No"} • HDR: ${if (ext.isHdrCapable) "Yes" else "No"}",
                                    color = TvPalette.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(diag.compatibilityNote, color = TvPalette.TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvNavPill(selected = false, onClick = onRefreshDiagnostics) { focused ->
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Refresh, null, tint = if (focused) Color.Black else TvPalette.TextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Re-scan Displays", fontSize = 13.sp, color = if (focused) Color.Black else TvPalette.TextPrimary)
                        }
                    }
                    TvNavPill(selected = false, onClick = onOpenDisplaySettings) { focused ->
                        Text("Android Display Settings", fontSize = 13.sp, color = if (focused) Color.Black else TvPalette.TextPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                    TvNavPill(selected = false, onClick = onOpenSystemSettings) { focused ->
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Settings, null, tint = if (focused) Color.Black else TvPalette.TextPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("System Settings", fontSize = 13.sp, color = if (focused) Color.Black else TvPalette.TextPrimary)
                        }
                    }
                }
            }
        }

        // Important Limitations & DRM Notice
        item {
            SettingsCard(title = "Hardware & DRM Compatibility Notes") {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Info, null, tint = TvPalette.Warning, modifier = Modifier.size(20.dp).padding(top = 2.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "• Not every Android phone supports HDMI/DisplayPort Alt Mode over USB-C. Many budget ports support charging and data only.",
                            color = TvPalette.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Text(
                            "• DRM-protected apps (such as Netflix, Prime Video, Disney+) enforce HDCP and may show a black screen or refuse external display playback depending on phone and adapter.",
                            color = TvPalette.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Text(
                            "• Phone TV OS launches real installed apps via Android Intents and respects all Android security and permission boundaries.",
                            color = TvPalette.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xB3111827))
            .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TvPalette.TextPrimary
        )
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TvPalette.TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TvPalette.TextMuted, lineHeight = 17.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = TvPalette.Accent,
                uncheckedThumbColor = TvPalette.TextMuted,
                uncheckedTrackColor = Color(0x33FFFFFF)
            )
        )
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = TvPalette.TextMuted)
        Text(value, fontSize = 13.sp, color = TvPalette.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
