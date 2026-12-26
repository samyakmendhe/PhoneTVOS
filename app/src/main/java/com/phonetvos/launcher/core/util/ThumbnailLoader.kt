package com.phonetvos.launcher.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Memory-cached thumbnail loader for local photos and videos using [ContentResolver.loadThumbnail]
 * on API 29+ with stream-decoding fallback.
 */
object ThumbnailLoader {

    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    suspend fun load(
        context: Context,
        uri: Uri,
        maxWidth: Int = 480,
        maxHeight: Int = 270
    ): Bitmap? = withContext(Dispatchers.IO) {
        val key = "${uri}_${maxWidth}x${maxHeight}"
        cache.get(key)?.let { return@withContext it }

        val bitmap = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                context.contentResolver.loadThumbnail(uri, Size(maxWidth, maxHeight), null)
            } else {
                decodeSampled(context, uri, maxWidth, maxHeight)
            }
        }.getOrNull() ?: runCatching {
            decodeSampled(context, uri, maxWidth, maxHeight)
        }.getOrNull()

        if (bitmap != null) {
            cache.put(key, bitmap)
        }
        bitmap
    }

    private fun decodeSampled(context: Context, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var inSampleSize = 1
        while (bounds.outHeight / inSampleSize > reqH * 2 || bounds.outWidth / inSampleSize > reqW * 2) {
            inSampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }
}
