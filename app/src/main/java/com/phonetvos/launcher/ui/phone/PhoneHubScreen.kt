package com.phonetvos.launcher.ui.phone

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ConnectedTv
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.display.DisplayDiagnostics
import com.phonetvos.launcher.core.display.ExternalDisplayInfo
import com.phonetvos.launcher.ui.theme.TvPalette

@Composable
fun PhoneHubScreen(
    externalDisplay: ExternalDisplayInfo?,
    diagnostics: DisplayDiagnostics?,
    isPresentingOnTv: Boolean,
    onStartTvOnExternal: () -> Unit,
    onOpenRemote: () -> Unit,
    onLaunchPreviewTvMode: () -> Unit,
    onRefreshDisplays: () -> Unit,
    onOpenDisplaySettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071124), Color(0xFF0A1428), Color(0xFF050811))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(TvPalette.Accent.copy(alpha = 0.2f))
                            .border(1.dp, TvPalette.Accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ConnectedTv, null, tint = TvPalette.Accent, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Phone TV OS",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TvPalette.TextPrimary
                        )
                        Text(
                            text = "Turn any HDMI TV into a Smart TV",
                            fontSize = 13.sp,
                            color = TvPalette.TextMuted
                        )
                    }
                }
            }

            // Connection Status Card
            item {
                val connected = externalDisplay != null
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (connected) TvPalette.Success.copy(alpha = 0.14f)
                            else Color(0xCC111827)
                        )
                        .border(
                            1.dp,
                            if (connected) TvPalette.Success.copy(alpha = 0.45f)
                            else TvPalette.SurfaceBorder,
                            RoundedCornerShape(22.dp)
                        )
                        .padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (connected) TvPalette.Success else TvPalette.Warning)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (connected) "HDMI Display Connected" else "No External TV Detected",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TvPalette.TextPrimary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (externalDisplay != null) {
                        Text(
                            text = "${externalDisplay.name} • ${externalDisplay.width}×${externalDisplay.height} @ ${externalDisplay.refreshRate.toInt()}Hz",
                            fontSize = 13.sp,
                            color = TvPalette.TextSecondary
                        )
                        Text(
                            text = "4K Support: ${if (externalDisplay.supports4k) "Yes" else "No"} • HDR: ${if (externalDisplay.isHdrCapable) "Yes" else "No"}",
                            fontSize = 12.sp,
                            color = TvPalette.TextMuted
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = if (isPresentingOnTv) onOpenRemote else onStartTvOnExternal,
                                colors = ButtonDefaults.buttonColors(containerColor = TvPalette.Accent, contentColor = Color(0xFF04101D)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    if (isPresentingOnTv) Icons.Rounded.SettingsRemote else Icons.Rounded.Tv,
                                    null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (isPresentingOnTv) "Open Remote" else "Launch on TV", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        Text(
                            text = "Connect your phone to a TV using an HDMI / USB-C DisplayPort Alt Mode adapter. You can also preview the full TV interface right now on this screen.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = TvPalette.TextSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onLaunchPreviewTvMode,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF06101E)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Preview TV Mode (Landscape)", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRefreshDisplays,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Refresh, null, tint = TvPalette.TextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Re-scan HDMI", color = TvPalette.TextPrimary, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = onOpenDisplaySettings,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Display Settings", color = TvPalette.TextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Hardware Diagnostics
            if (diagnostics != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xB3111827))
                            .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, null, tint = TvPalette.Accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Device & Display Check", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TvPalette.TextPrimary)
                        }
                        HubDiagRow("Device", diagnostics.deviceModel)
                        HubDiagRow("Android", "Android ${diagnostics.androidVersion} (API ${diagnostics.apiLevel})")
                        HubDiagRow("Phone Display", diagnostics.defaultDisplaySummary)
                        HubDiagRow("External Displays", "${diagnostics.externalDisplays.size} detected")
                        HubDiagRow("Presentation API", if (diagnostics.presentationApiAvailable) "Available" else "Unavailable")
                        HubDiagRow("Multi-Display Launch", if (diagnostics.supportsMultiDisplayLaunch) "API Supported" else "Not Supported")
                    }
                }
            }

            // Limitations Notice
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(TvPalette.Warning.copy(alpha = 0.08f))
                        .border(1.dp, TvPalette.Warning.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WarningAmber, null, tint = TvPalette.Warning, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Hardware & DRM Limitations", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TvPalette.Warning)
                    }
                    Text(
                        "• USB-C video output requires DisplayPort Alt Mode hardware support on your phone and adapter.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = TvPalette.TextSecondary
                    )
                    Text(
                        "• DRM-protected apps (like Netflix) enforce HDCP checks and may block playback on external HDMI screens.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = TvPalette.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun HubDiagRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = TvPalette.TextMuted)
        Text(value, fontSize = 12.sp, color = TvPalette.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
