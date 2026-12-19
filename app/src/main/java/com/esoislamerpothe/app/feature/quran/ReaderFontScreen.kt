package com.esoislamerpothe.app.feature.quran

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.quran.ReaderFont
import com.esoislamerpothe.app.core.quran.QuranRepository
import com.esoislamerpothe.app.ui.components.GlassCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@Composable
fun ReaderFontScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var generation by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val family = remember(generation) { ReaderFont.family(context) }
    val custom = remember(generation) { ReaderFont.isCustom(context) }
    val samples = remember { QuranRepository.surah(context, 1).take(3) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { ReaderFont.install(context, uri) }
                    generation++
                    message = "ফন্ট যোগ হয়েছে। নিচের আরবি নমুনা যাচাই করুন।"
                } catch (e: CancellationException) { throw e }
                catch (_: Exception) { message = "ফন্টটি ব্যবহার করা যায়নি। বৈধ TTF/OTF (১২ MiB-এর মধ্যে) নির্বাচন করুন। পূর্বের ফন্ট অপরিবর্তিত।" }
                finally { busy = false }
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("কোরআন ফন্ট", style = MaterialTheme.typography.headlineSmall)
        Text(if (custom) "বর্তমান: আপনার আমদানি করা ফন্ট" else "বর্তমান: Amiri Quran (ডিফল্ট)", color = MaterialTheme.colorScheme.primary)
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFF68DDEB), reading = true) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                samples.forEach { ayah ->
                    Text(ayah.arabic, fontFamily = family, fontSize = 32.sp, lineHeight = 59.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Button(onClick = { picker.launch(arrayOf("*/*")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("নিজস্ব TTF / OTF ফন্ট নির্বাচন") }
        OutlinedButton(onClick = {
            if (ReaderFont.reset(context)) { generation++; message = "ডিফল্ট ফন্ট ফিরে এসেছে।" }
            else message = "ফন্ট রিসেট হয়নি।"
        }, enabled = custom && !busy, modifier = Modifier.fillMaxWidth()) { Text("Amiri Quran ফিরে আনুন") }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message.isNotBlank()) Text(message)
        Text("আপনার অনুমোদিত Indo-Pak ফন্ট থাকলে নির্বাচন করুন। ফন্টটি শুধু আরবি অক্ষরের প্রদর্শন বদলায়; উসমানী আরবি পাঠ ও মাদানি পৃষ্ঠা বিভাজন বদলায় না। সব হরকত ও যুক্তাক্ষর নির্ভুলভাবে দেখা যাচ্ছে কি না যাচাই করুন; সমস্যা হলে ডিফল্ট ফন্ট ব্যবহার করুন।")
        Text("নতুন ফন্ট ডিভাইসের ব্যক্তিগত স্টোরেজে রাখা হয়। ফন্ট ফাইলটি বর্তমান আমল ব্যাকআপের অন্তর্ভুক্ত নয়।", style = MaterialTheme.typography.bodySmall)
    }
}
