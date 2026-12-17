package com.esoislamerpothe.app.feature.quran

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.R
import com.esoislamerpothe.app.core.quran.QuranRepository
import com.esoislamerpothe.app.ui.components.GlassCard

@Composable
fun QuranCollectionsScreen() {
    val context = LocalContext.current
    val groups = remember { listOf("আল-ফাতিহা" to (1 to 1..7), "আয়াতুল কুরসি" to (2 to 255..255), "আল-বাকারার শেষ দুই আয়াত" to (2 to 285..286), "আল-ইখলাস" to (112 to 1..4), "আল-ফালাক" to (113 to 1..5), "আন-নাস" to (114 to 1..6)) }
    var selected by remember { mutableIntStateOf(0) }
    val group = groups[selected]
    val verses = remember(selected) { QuranRepository.surah(context, group.second.first).filter { it.number in group.second.second } }
    val font = remember { FontFamily(Font(R.font.amiri_quran)) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("নির্বাচিত কোরআনের আয়াত", style = MaterialTheme.typography.headlineSmall); Text("রুকইয়াহ ও আজকারের পূর্ণ নির্দেশিকা নয়। পাঠসংখ্যা ও ধর্মীয় পর্যালোচনা বাকি। চিকিৎসার বিকল্প নয়।") }
        items(groups.indices.toList()) { i -> TextButton(onClick = { selected = i }) { Text((if (selected == i) "✓ " else "") + groups[i].first) } }
        items(verses) { a -> GlassCard(Modifier.fillMaxWidth(), reading = true) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text("কোরআন ${group.second.first}:${a.number}"); Text(a.arabic, fontFamily = font, fontSize = 28.sp, lineHeight = 48.sp); Text(a.bengali); Text("অনুবাদ: শাইখ মুহিউদ্দীন খান", style = MaterialTheme.typography.labelSmall) } } }
    }
}
