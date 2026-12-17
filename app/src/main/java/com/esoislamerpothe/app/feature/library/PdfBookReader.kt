package com.esoislamerpothe.app.feature.library

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

private data class RenderedPage(val bitmap: Bitmap, val count: Int, val index: Int)

@Composable
internal fun PdfBookReader(uri: String, title: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("library_pages_v1", 0) }
    var index by rememberSaveable(uri) { mutableIntStateOf(prefs.getInt(uri, 0).coerceAtLeast(0)) }
    var page by remember(uri) { mutableStateOf<RenderedPage?>(null) }
    var error by remember(uri) { mutableStateOf(false) }
    var loading by remember(uri) { mutableStateOf(true) }
    var retry by remember { mutableIntStateOf(0) }
    var jump by remember { mutableStateOf("") }
    BackHandler { onBack() }
    LaunchedEffect(uri, index, retry) {
        loading = true; error = false; page = null
        try {
            val rendered = withContext(Dispatchers.IO) {
                val fd = context.contentResolver.openFileDescriptor(Uri.parse(uri), "r") ?: throw IllegalStateException("PDF unavailable")
                val renderer = try { PdfRenderer(fd) } catch (e: Exception) { fd.close(); throw e }
                renderer.use { r ->
                    require(r.pageCount > 0)
                    val actual = index.coerceIn(0, r.pageCount - 1)
                    r.openPage(actual).use { p ->
                        val scale = minOf(1600f / p.width, 2200f / p.height)
                        val bitmap = Bitmap.createBitmap((p.width * scale).toInt().coerceAtLeast(1), (p.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(android.graphics.Color.WHITE)
                        p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        RenderedPage(bitmap, r.pageCount, actual)
                    }
                }
            }
            page = rendered
            prefs.edit().putInt(uri, rendered.index).apply()
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = true }
        finally { loading = false }
    }
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ শেলফ") }
            Text(title, Modifier.weight(1f), maxLines = 2, style = MaterialTheme.typography.titleMedium)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (loading) CircularProgressIndicator()
            else if (error) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PDF পড়া যাচ্ছে না। ফাইলের অনুমতি, অবস্থান বা পাসওয়ার্ড পরীক্ষা করুন।")
                TextButton(onClick = { retry++ }) { Text("আবার চেষ্টা করুন") }
            } else page?.let { p ->
                key(p.index) { Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) { Image(p.bitmap.asImageBitmap(), "পৃষ্ঠা ${p.index + 1}", Modifier.fillMaxWidth()) } }
            }
        }
        page?.let { p ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { index = p.index - 1 }, enabled = !loading && p.index > 0) { Text("আগের") }
                Text("${p.index + 1} / ${p.count}")
                OutlinedButton(onClick = { index = p.index + 1 }, enabled = !loading && p.index + 1 < p.count) { Text("পরের") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(jump, { jump = it }, Modifier.weight(1f), singleLine = true, label = { Text("পৃষ্ঠা নম্বর") })
                TextButton(onClick = { jump.toIntOrNull()?.let { index = it - 1 }; jump = "" }, enabled = jump.toIntOrNull()?.let { it in 1..p.count } == true) { Text("যান") }
            }
        }
    }
}
