package com.phonetvos.launcher.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.phonetvos.launcher.core.settings.WallpaperPreset
import com.phonetvos.launcher.core.util.ThumbnailLoader

/**
 * Renders the selected ambient Smart TV wallpaper gradient, or a user-chosen custom image
 * with a dark cinematic scrim so 10-foot typography remains crisp and legible.
 */
@Composable
fun AmbientWallpaper(
    preset: WallpaperPreset,
    customWallpaperUri: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var customBitmap by remember(customWallpaperUri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(customWallpaperUri) {
        customBitmap = if (!customWallpaperUri.isNullOrBlank()) {
            ThumbnailLoader.load(
                context = context,
                uri = Uri.parse(customWallpaperUri),
                maxWidth = 1920,
                maxHeight = 1080
            )
        } else {
            null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val top = Color(preset.topColor)
        val middle = Color(preset.middleColor)
        val bottom = Color(preset.bottomColor)
        val glow = Color(preset.accentGlow)

        if (customBitmap != null) {
            Image(
                bitmap = customBitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x99050811),
                                Color(0xAA050811),
                                Color(0xE6050811)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(colors = listOf(top, middle, bottom))
                    )
            )
            // Soft ambient spotlight in the top-right corner like modern Google TV home screens.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(glow.copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(1400f, 180f),
                            radius = 950f
                        )
                    )
            )
            // Subtle bottom-left vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF1E293B).copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(220f, 920f),
                            radius = 850f
                        )
                    )
            )
        }
    }
}
