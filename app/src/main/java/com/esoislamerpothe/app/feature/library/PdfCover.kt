package com.esoislamerpothe.app.feature.library

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException

/** Small, memory-bounded first-page thumbnails; never pre-renders the entire shelf. */
private object PdfCoverCache {
    private val mutex = Mutex()
    private val cache = object : LruCache<String, Bitmap>(8 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }
    suspend fun load(context: Context, uri: String): Bitmap? = withContext(Dispatchers.IO) {
        mutex.withLock {
            cache.get(uri)?.let { return@withLock it }
            val bitmap = try {
                val fd = context.contentResolver.openFileDescriptor(Uri.parse(uri), "r") ?: return@withLock null
                val renderer = try { PdfRenderer(fd) } catch (e: Exception) { fd.close(); throw e }
                renderer.use { r ->
                    if (r.pageCount == 0) return@use null
                    r.openPage(0).use { p ->
                        val scale = minOf(240f / p.width, 340f / p.height, 1f)
                        val image = Bitmap.createBitmap((p.width * scale).toInt().coerceAtLeast(1), (p.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                        image.eraseColor(android.graphics.Color.WHITE)
                        p.render(image, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        image
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { null }
            if (bitmap != null) cache.put(uri, bitmap)
            bitmap
        }
    }
}

@Composable
internal fun PdfCover(uri: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, uri) {
        value = null
        value = PdfCoverCache.load(context, uri)
    }
    bitmap?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = modifier, contentScale = ContentScale.Fit) }
}
