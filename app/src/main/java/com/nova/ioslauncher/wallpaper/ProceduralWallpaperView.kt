package com.nova.ioslauncher.wallpaper

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val wallpaperPreviewCache = object : android.util.LruCache<String, Bitmap>(16) {}

@Composable
fun ProceduralWallpaperView(
    design: WallpaperDesign,
    modifier: Modifier = Modifier,
    widthPx: Int = 540,
    heightPx: Int = 1170
) {
    val cacheKey = "${design.id}_${widthPx}x${heightPx}"
    var bitmap by remember(cacheKey) { mutableStateOf(wallpaperPreviewCache.get(cacheKey)) }

    LaunchedEffect(cacheKey) {
        if (bitmap == null) {
            val rendered = withContext(Dispatchers.Default) {
                WallpaperRenderer.renderBitmap(design, widthPx, heightPx)
            }
            wallpaperPreviewCache.put(cacheKey, rendered)
            bitmap = rendered
        }
    }

    bitmap?.let { bmp ->
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = design.title,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    }
}
