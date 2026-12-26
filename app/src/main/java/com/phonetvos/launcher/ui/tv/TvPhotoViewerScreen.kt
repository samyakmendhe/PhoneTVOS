package com.phonetvos.launcher.ui.tv

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phonetvos.launcher.core.media.MediaItem
import com.phonetvos.launcher.core.util.ThumbnailLoader
import com.phonetvos.launcher.ui.components.TvNavPill
import com.phonetvos.launcher.ui.theme.TvPalette
import kotlinx.coroutines.delay

@Composable
fun TvPhotoViewerScreen(
    items: List<MediaItem>,
    currentIndex: Int,
    onStep: (Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val item = items.getOrNull(currentIndex) ?: return
    var bitmap by remember(item.uriString) { mutableStateOf<Bitmap?>(null) }
    var slideshow by remember { mutableStateOf(false) }

    LaunchedEffect(item.uriString) {
        bitmap = ThumbnailLoader.load(context, item.uri, 1920, 1080)
    }

    LaunchedEffect(slideshow) {
        while (slideshow) {
            delay(4_500L)
            onStep(1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = item.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(
                color = TvPalette.Accent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                .padding(horizontal = 32.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TvNavPill(selected = false, onClick = onClose) { focused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ArrowBack, "Close", tint = if (focused) Color.Black else Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Back", color = if (focused) Color.Black else Color.White, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(item.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("${currentIndex + 1} / ${items.size} • ${item.subtitle}", color = TvPalette.TextSecondary, fontSize = 12.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvNavPill(selected = false, onClick = { onStep(-1) }) { focused ->
                    Icon(
                        Icons.Rounded.ChevronLeft,
                        "Previous",
                        tint = if (focused) Color.Black else Color.White,
                        modifier = Modifier.padding(10.dp).size(22.dp)
                    )
                }
                TvNavPill(selected = slideshow, onClick = { slideshow = !slideshow }) { focused ->
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (slideshow) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            "Slideshow",
                            tint = if (focused) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (slideshow) "Pause" else "Slideshow",
                            color = if (focused) Color.Black else Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
                TvNavPill(selected = false, onClick = { onStep(1) }) { focused ->
                    Icon(
                        Icons.Rounded.ChevronRight,
                        "Next",
                        tint = if (focused) Color.Black else Color.White,
                        modifier = Modifier.padding(10.dp).size(22.dp)
                    )
                }
            }
        }
    }
}
