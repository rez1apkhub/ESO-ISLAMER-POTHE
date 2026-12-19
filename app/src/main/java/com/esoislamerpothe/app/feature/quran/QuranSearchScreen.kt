package com.esoislamerpothe.app.feature.quran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.quran.QuranRepository
import com.esoislamerpothe.app.core.quran.QuranSearch
import com.esoislamerpothe.app.core.quran.ReaderFont
import com.esoislamerpothe.app.ui.components.GlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import org.json.JSONObject

private data class VerseHit(val surah: Int, val ayah: Int, val arabic: String, val bengali: String)

@Composable
fun QuranSearchScreen(onOpen: (Int, Int) -> Unit) {
    val context = LocalContext.current
    val index = remember { QuranRepository.index(context) }
    val font = remember { ReaderFont.family(context) }
    var query by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<VerseHit>>(emptyList()) }
    var total by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val needle = remember(query) { QuranSearch.normalize(query) }
    LaunchedEffect(needle) {
        hits = emptyList(); total = 0; busy = false; error = false
        if (needle.length < 2) return@LaunchedEffect
        busy = true
        try {
            delay(250)
            val result = withContext(Dispatchers.IO) {
                val out = ArrayList<VerseHit>()
                var count = 0
                context.assets.open("quran/quran.txt").bufferedReader(Charsets.UTF_8).useLines { lines ->
                    for ((i, line) in lines.withIndex()) {
                        coroutineContext.ensureActive()
                        val json = JSONObject(line)
                        val ar = json.getJSONArray("a")
                        val bn = json.getJSONArray("b")
                        for (j in 0 until ar.length()) {
                            val a = ar.getString(j); val b = bn.optString(j, "")
                            if (QuranSearch.normalize(a).contains(needle) || QuranSearch.normalize(b).contains(needle)) {
                                count++
                                if (out.size < 150) out.add(VerseHit(i + 1, j + 1, a, b))
                            }
                        }
                    }
                }
                count to out.toList()
            }
            total = result.first; hits = result.second
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { error = true }
        finally { busy = false }
    }
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("কোরআনের আয়াত খুঁজুন", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(query, { query = it.take(100) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("আরবি বা বাংলা শব্দ") })
        Text("স্থানীয় পূর্ণ কোরআন ও বাংলা অনুবাদে শব্দ খোঁজা হয়; এটি তাফসির বা অর্থভিত্তিক অনুসন্ধান নয়।", style = MaterialTheme.typography.bodySmall)
        when {
            needle.length < 2 -> Text("কমপক্ষে ২টি অক্ষর লিখুন।")
            busy -> LinearProgressIndicator(Modifier.fillMaxWidth())
            error -> Text("অনুসন্ধান করা যায়নি।")
            else -> Text("${BnFormat.number(total)}টি মিল" + if (total > hits.size) " — প্রথম ১৫০টি দেখানো হচ্ছে" else "")
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(hits, key = { "${it.surah}:${it.ayah}" }) { h ->
                GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFF68DDEB), reading = true, onClick = { onOpen(h.surah, h.ayah) }) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(index[h.surah - 1].name + " • " + BnFormat.number(h.surah) + ":" + BnFormat.number(h.ayah), color = MaterialTheme.colorScheme.primary)
                        Text(h.arabic, fontFamily = font, style = MaterialTheme.typography.titleLarge, maxLines = 4)
                        Text(h.bengali, style = MaterialTheme.typography.bodyMedium, maxLines = 4)
                        Text("পূর্ণ আয়াত খুলুন", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
