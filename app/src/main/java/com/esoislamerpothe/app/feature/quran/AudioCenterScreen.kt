package com.esoislamerpothe.app.feature.quran

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private data class Track(val uri: String, val name: String, val category: Int)
private val categories = listOf("তিলাওয়াত", "রুকইয়াহ", "নাশিদ", "আজকার")

@Composable
fun AudioCenterScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("audio_collection", 0) }
    var tracks by remember { mutableStateOf(runCatching {
        val a = JSONArray(prefs.getString("tracks", "[]") ?: "[]")
        (0 until a.length()).map { val o = a.getJSONObject(it); Track(o.getString("uri"), o.getString("name"), o.getInt("category")) }
    }.getOrDefault(emptyList())) }
    fun save(next: List<Track>) {
        tracks = next
        val a = JSONArray(); next.forEach { a.put(JSONObject().put("uri", it.uri).put("name", it.name).put("category", it.category)) }
        prefs.edit().putString("tracks", a.toString()).apply()
    }
    var category by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Track?>(null) }
    var message by remember { mutableStateOf("") }
    var timer by remember { mutableIntStateOf(0) }
    val audio = rememberRecitationPlayer()
    LaunchedEffect(timer) { if (timer > 0) { kotlinx.coroutines.delay(timer * 60_000L); audio.pause(); timer = 0 } }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val added = uris.mapNotNull { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "অডিও"
                Track(uri.toString(), name, category)
            }.getOrNull()
        }
        save((tracks + added).distinctBy { it.uri to it.category })
        message = if (added.size == uris.size) "${added.size}টি ফাইল নির্বাচন করা হয়েছে" else "কিছু ফাইলের স্থায়ী অনুমতি পাওয়া যায়নি"
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("ইসলামিক অডিও", style = MaterialTheme.typography.headlineSmall); Text("নিজের অনুমোদিত অডিও ফাইল যোগ করুন। কারি বা রেকর্ডিং যাচাই করা হয়নি।") }
        item { Row { categories.forEachIndexed { i, name -> TextButton(onClick = { category = i }, modifier = Modifier.weight(1f)) { Text(if (category == i) "• $name" else name) } } } }
        item { Button(onClick = { picker.launch(arrayOf("audio/*")) }) { Text("অডিও যোগ করুন") }; Text(message) }
        item {
            com.esoislamerpothe.app.ui.components.GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(selected?.name ?: "অডিও নির্বাচন করুন")
                    Text(audio.status)
                    Slider(value = audio.position.toFloat().coerceIn(0f, audio.duration.coerceAtLeast(1).toFloat()), onValueChange = { audio.seek(it.toInt()) }, valueRange = 0f..audio.duration.coerceAtLeast(1).toFloat(), enabled = audio.ready)
                    Text("${audio.position / 1000} / ${audio.duration / 1000} সেকেন্ড")
                    Row { TextButton(onClick = { audio.toggle() }, enabled = audio.ready) { Text(if (audio.playing) "বিরতি" else "চালান") }; TextButton(onClick = { audio.toggleRepeat() }) { Text(if (audio.repeat) "রিপিট চালু" else "রিপিট বন্ধ") } }
                    Row { listOf(0, 15, 30, 60).forEach { m -> TextButton(onClick = { timer = m }) { Text(if (m == 0) "বন্ধ" else "$m মি.") } } }
                    Text(if (timer == 0) "স্লিপ টাইমার বন্ধ" else "$timer মিনিটের স্লিপ টাইমার চালু")
                }
            }
        }
        items(tracks.filter { it.category == category }, key = { it.uri }) { t ->
            com.esoislamerpothe.app.ui.components.GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) { Text(t.name); Row { TextButton(onClick = { selected = t; audio.load(Uri.parse(t.uri)) }) { Text("নির্বাচন") }; TextButton(onClick = { if (selected == t) { audio.close(); selected = null }; save(tracks - t) }) { Text("তালিকা থেকে সরান") } } }
            }
        }
    }
}
