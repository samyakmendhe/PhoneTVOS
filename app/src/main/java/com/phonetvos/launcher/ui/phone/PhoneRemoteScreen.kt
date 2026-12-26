package com.phonetvos.launcher.ui.phone

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConnectedTv
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.display.ExternalDisplayInfo
import com.phonetvos.launcher.core.remote.RemoteCommand
import com.phonetvos.launcher.ui.theme.TvPalette

/**
 * Virtual TV remote and swipe touchpad displayed on the phone while Phone TV OS runs
 * on the connected HDMI television.
 */
@Composable
fun PhoneRemoteScreen(
    externalDisplay: ExternalDisplayInfo?,
    hapticsEnabled: Boolean,
    onCommand: (RemoteCommand) -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeMute: () -> Unit,
    onStopTvSession: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var touchpadMode by remember { mutableStateOf(false) }

    fun fire(command: RemoteCommand) {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onCommand(command)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1120), Color(0xFF060A13), Color(0xFF04060C))
                )
            )
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Status Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xCC111827))
                .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(TvPalette.Success)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = externalDisplay?.name ?: "TV Remote Active",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TvPalette.TextPrimary
                    )
                    Text(
                        text = externalDisplay?.resolutionBadge ?: "Ready",
                        fontSize = 11.sp,
                        color = TvPalette.Success
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x28FFFFFF))
                    .clickable(onClick = onStopTvSession)
                    .padding(8.dp)
            ) {
                Icon(Icons.Rounded.Close, "Stop TV Mode", tint = TvPalette.TextPrimary, modifier = Modifier.size(18.dp))
            }
        }

        // Toggle D-Pad / Touchpad
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF111827))
                .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(999.dp))
                .padding(4.dp)
        ) {
            ModeChip("D-Pad", !touchpadMode, Icons.Rounded.ConnectedTv) { touchpadMode = false }
            ModeChip("Touchpad", touchpadMode, Icons.Rounded.TouchApp) { touchpadMode = true }
        }

        // Center Control Pad
        if (touchpadMode) {
            VirtualTouchpad(
                onSwipe = { cmd -> fire(cmd) },
                onTap = { fire(RemoteCommand.Center) }
            )
        } else {
            CircularDpad(onCommand = ::fire)
        }

        // Core Navigation Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RemoteCircleButton(Icons.Rounded.ArrowBack, "Back") { fire(RemoteCommand.Back) }
            RemoteCircleButton(Icons.Rounded.Home, "Home", highlight = true) { fire(RemoteCommand.Home) }
            RemoteCircleButton(Icons.Rounded.Search, "Search") { fire(RemoteCommand.Search) }
            RemoteCircleButton(Icons.Rounded.Menu, "Settings") { fire(RemoteCommand.Menu) }
        }

        // Media Playback Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xB3111827))
                .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(20.dp))
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RemoteIconButton(Icons.Rounded.SkipPrevious, "Previous") { fire(RemoteCommand.Previous) }
            RemoteIconButton(Icons.Rounded.FastRewind, "Rewind") { fire(RemoteCommand.Rewind) }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(TvPalette.Accent)
                    .clickable { fire(RemoteCommand.PlayPause) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, "Play/Pause", tint = Color(0xFF04101D), modifier = Modifier.size(28.dp))
            }
            RemoteIconButton(Icons.Rounded.FastForward, "Forward") { fire(RemoteCommand.FastForward) }
            RemoteIconButton(Icons.Rounded.SkipNext, "Next") { fire(RemoteCommand.Next) }
        }

        // Volume Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xB3111827))
                .border(1.dp, TvPalette.SurfaceBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RemoteTextIconButton(Icons.Rounded.VolumeDown, "Vol −", onVolumeDown)
            RemoteTextIconButton(Icons.Rounded.VolumeOff, "Mute", onVolumeMute)
            RemoteTextIconButton(Icons.Rounded.VolumeUp, "Vol +", onVolumeUp)
        }
    }
}

@Composable
private fun CircularDpad(onCommand: (RemoteCommand) -> Unit) {
    Box(
        modifier = Modifier
            .size(248.dp)
            .clip(CircleShape)
            .background(Color(0xFF111827))
            .border(1.5.dp, TvPalette.SurfaceBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowUp,
            contentDescription = "Up",
            tint = TvPalette.TextPrimary,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
                .clip(CircleShape)
                .clickable { onCommand(RemoteCommand.Up) }
                .padding(12.dp)
                .size(34.dp)
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Down",
            tint = TvPalette.TextPrimary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .clip(CircleShape)
                .clickable { onCommand(RemoteCommand.Down) }
                .padding(12.dp)
                .size(34.dp)
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowLeft,
            contentDescription = "Left",
            tint = TvPalette.TextPrimary,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
                .clip(CircleShape)
                .clickable { onCommand(RemoteCommand.Left) }
                .padding(12.dp)
                .size(34.dp)
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowRight,
            contentDescription = "Right",
            tint = TvPalette.TextPrimary,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 18.dp)
                .clip(CircleShape)
                .clickable { onCommand(RemoteCommand.Right) }
                .padding(12.dp)
                .size(34.dp)
        )

        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF28354E), Color(0xFF1A2336))))
                .border(1.5.dp, TvPalette.FocusGlow.copy(alpha = 0.6f), CircleShape)
                .clickable { onCommand(RemoteCommand.Center) },
            contentAlignment = Alignment.Center
        ) {
            Text("OK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun VirtualTouchpad(
    onSwipe: (RemoteCommand) -> Unit,
    onTap: () -> Unit
) {
    var accumX by remember { mutableFloatStateOf(0f) }
    var accumY by remember { mutableFloatStateOf(0f) }
    val threshold = 75f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF111827))
            .border(1.5.dp, TvPalette.FocusGlow.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            .pointerInput(Unit) {
                detectTapGestures { onTap() }
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        accumX = 0f
                        accumY = 0f
                    }
                ) { change, dragAmount ->
                    change.consume()
                    accumX += dragAmount.x
                    accumY += dragAmount.y
                    if (kotlin.math.abs(accumX) >= threshold) {
                        onSwipe(if (accumX > 0) RemoteCommand.Right else RemoteCommand.Left)
                        accumX = 0f
                    }
                    if (kotlin.math.abs(accumY) >= threshold) {
                        onSwipe(if (accumY > 0) RemoteCommand.Down else RemoteCommand.Up)
                        accumY = 0f
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.TouchApp, null, tint = TvPalette.Accent.copy(alpha = 0.7f), modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(8.dp))
            Text("Swipe to navigate • Tap for OK", fontSize = 13.sp, color = TvPalette.TextMuted)
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) TvPalette.Accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) Color(0xFF04101D) else TvPalette.TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color(0xFF04101D) else TvPalette.TextSecondary
        )
    }
}

@Composable
private fun RemoteCircleButton(
    icon: ImageVector,
    label: String,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(if (highlight) Color(0xFF22304C) else Color(0xFF131B2C))
                .border(1.dp, if (highlight) TvPalette.Accent.copy(alpha = 0.5f) else TvPalette.SurfaceBorder, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = TvPalette.TextPrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = TvPalette.TextMuted)
    }
}

@Composable
private fun RemoteIconButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, tint = TvPalette.TextPrimary, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun RemoteTextIconButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, label, tint = TvPalette.TextPrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 13.sp, color = TvPalette.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
