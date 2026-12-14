package com.esoislamerpothe.app.feature.ramadan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.core.ramadan.RamadanCalc
import com.esoislamerpothe.app.core.ramadan.RamadanDuas
import com.esoislamerpothe.app.core.ramadan.RamadanTrackerStore
import com.esoislamerpothe.app.ui.components.ContentEntry
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.GlowColors
import com.esoislamerpothe.app.ui.components.glowStyle
import kotlinx.coroutines.delay

private val Gold = GlassTokens.Gold
private val Ivory = GlassTokens.Ivory

private val amolGuide = listOf(
    "ফরজ রোজা" to "সুবহে সাদিক (ফজরের ওয়াক্ত শুরু) থেকে সূর্যাস্ত পর্যন্ত পানাহার ও রোজা ভঙ্গকারী বিষয় থেকে বিরত থাকা।",
    "সাহরি ও ইফতার" to "সাহরি খাওয়া এবং সূর্যাস্তের পর দেরি না করে ইফতার করা।",
    "তারাবি ও রাত জেগে ইবাদত" to "রমজানের রাতে ঈমান ও সওয়াবের আশায় নামাজ ও ইবাদতের ফজিলত হাদিসে এসেছে।",
    "কুরআন তিলাওয়াত" to "রমজানে কুরআন নাযিল হয়েছে (সূরা বাকারা ২:১৮৫)। বেশি করে তিলাওয়াত ও অর্থ বোঝার চেষ্টা করুন।",
    "দান-সদকা ও যাকাত" to "অভাবীদের সাহায্য, নিসাব পূর্ণ হলে যাকাত এবং ঈদের আগে সদকাতুল ফিতর আদায় করা।",
    "শেষ দশকে ই‘তিকাফ ও লাইলাতুল কদর" to "শেষ দশকে ই‘তিকাফ ও লাইলাতুল কদর অনুসন্ধানের কথা সহীহ হাদিসে এসেছে।",
    "দোয়া, ইস্তিগফার ও জিকির" to "বেশি করে দোয়া, তওবা-ইস্তিগফার ও জিকির। সূরা বাকারা ২:১৮৬ দেখুন।",
    "গুনাহ থেকে বেঁচে থাকা" to "মিথ্যা, গিবত, ঝগড়া ও অশ্লীলতা থেকে বিরত থাকা — রোজা ঢাল।"
)

private val trackerLabels = listOf("রোজা", "তারাবি", "তিলাওয়াত", "দান")

@Composable
private fun Collapsible(title: String, startOpen: Boolean = false, content: @Composable () -> Unit) {
    var open by remember { mutableStateOf(startOpen) }
    GlassCard(modifier = Modifier.fillMaxWidth(), reading = true, onClick = { open = !open }) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Gold)
                Text(if (open) "▲" else "▼", color = Gold, fontSize = 12.sp)
            }
            if (open) content()
        }
    }
}

@Composable
fun RamadanScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    val content = remember { DailyContent.load(context) }
    val store = remember { RamadanTrackerStore(context) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val tz = settings.timeZone
    val hourKey = now / 3_600_000
    val minuteKey = now / 60_000
    val status = remember(hourKey, settings) { RamadanCalc.status(now, settings.timeZoneId, settings.hijriOffset) }
    val times = remember(settings, minuteKey) { PrayerSchedule.timesFor(settings, now) }
    val tomorrowFajr = remember(settings, hourKey) { PrayerSchedule.timesFor(settings, now + 86_400_000L).fajr }
    val bits = remember(status.hijriYear) {
        mutableStateListOf<Boolean>().apply { addAll(store.load(status.hijriYear)) }
    }
    var group by remember { mutableIntStateOf(if (status.inRamadan) ((status.dayOfRamadan - 1) / 10).coerceIn(0, 2) else 0) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ---------- Hero + Sehri/Iftar in one compact box ----------
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "রমজান " + BnFormat.number(status.hijriYear),
                            Modifier.weight(1f),
                            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                            color = GlowColors.Amber, style = glowStyle(GlowColors.Amber)
                        )
                        Text(
                            if (status.inRamadan) "রমজানের " + BnFormat.number(status.dayOfRamadan) + " তারিখ"
                            else "শুরু হতে প্রায় " + BnFormat.number(status.daysUntil) + " দিন",
                            fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ivory
                        )
                    }
                    HorizontalDivider(color = Gold.copy(alpha = 0.25f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TimeChip("সাহরি শেষ", times.fajr?.let { BnFormat.time(it, tz) } ?: "—")
                        TimeChip("ইফতার", times.maghrib?.let { BnFormat.time(it, tz) } ?: "—")
                    }
                    val iftar = times.maghrib
                    val fajr = times.fajr
                    val line = when {
                        iftar != null && now < iftar && fajr != null && now >= fajr -> "ইফতারে বাকি " + BnFormat.clock(iftar - now)
                        fajr != null && now < fajr -> "সাহরি শেষ হতে বাকি " + BnFormat.clock(fajr - now)
                        tomorrowFajr != null -> "সাহরি শেষ হতে বাকি " + BnFormat.clock(tomorrowFajr - now)
                        else -> null
                    }
                    if (line != null) {
                        Text(
                            line, Modifier.fillMaxWidth(), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                            color = GlowColors.Green, style = glowStyle(GlowColors.Green, 12f), textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        "গণনাভিত্তিক হিজরি ক্যালেন্ডার; চাঁদ দেখার ওপর নির্ভর করে ±২ দিন সমন্বয় করা যায়। " + settings.locationName,
                        fontSize = 10.sp, color = Ivory.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // ---------- Tracker (compact, one 10-day group at a time) ----------
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), reading = true) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val roza = (0 until RamadanTrackerStore.DAYS).count { bits[it * RamadanTrackerStore.KINDS] }
                    Text(
                        "রমজান ট্র্যাকার · রোজা " + BnFormat.number(roza) + "/" + BnFormat.number(RamadanTrackerStore.DAYS),
                        fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Gold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("১–১০", "১১–২০", "২১–৩০").forEachIndexed { i, t ->
                            GlassChip(t, group == i) { group = i }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("দিন", Modifier.weight(1f), fontSize = 10.sp, color = Ivory.copy(alpha = 0.8f))
                        trackerLabels.forEach { label ->
                            Text(label, Modifier.weight(1f), fontSize = 10.sp, textAlign = TextAlign.Center, color = Ivory.copy(alpha = 0.8f))
                        }
                    }
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        for (day in (group * 10 + 1)..(group * 10 + 10)) {
                            val isToday = status.inRamadan && status.dayOfRamadan == day
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    BnFormat.number(day) + (if (isToday) " ●" else ""),
                                    Modifier.weight(1f), fontSize = 13.sp,
                                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isToday) Gold else Ivory
                                )
                                for (k in 0 until RamadanTrackerStore.KINDS) {
                                    val idx = (day - 1) * RamadanTrackerStore.KINDS + k
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Checkbox(
                                            checked = bits[idx],
                                            modifier = Modifier.size(30.dp),
                                            onCheckedChange = { checked ->
                                                bits[idx] = checked
                                                store.save(status.hijriYear, bits.toList())
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---------- Duas ----------
        item {
            Collapsible("নিয়ত, ইফতার ও তারাবির দোয়া", startOpen = true) {
                RamadanDuas.items.forEachIndexed { i, d ->
                    if (i > 0) HorizontalDivider(color = Gold.copy(alpha = 0.2f))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(d.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlowColors.Cyan)
                        if (d.arabic.isNotBlank()) {
                            Text(
                                d.arabic, Modifier.fillMaxWidth(), fontSize = 20.sp, lineHeight = 34.sp,
                                textAlign = TextAlign.End, color = Ivory
                            )
                        }
                        Text(d.bangla, fontSize = 13.sp, lineHeight = 19.sp, color = Ivory.copy(alpha = 0.92f))
                        Text(
                            d.source, fontSize = 10.sp,
                            color = if (d.sourceVerified) GlowColors.Green else GlowColors.Amber
                        )
                    }
                }
            }
        }

        // ---------- Ayat / Hadith / Guide (collapsed to save scrolling) ----------
        item {
            Collapsible("রমজানের আয়াত") {
                val ayat = content[DailyKind.RAMADAN_AYAH] ?: emptyList()
                if (ayat.isEmpty()) Text("কনটেন্ট লোড করা যায়নি।", color = Ivory)
                ayat.forEachIndexed { i, a ->
                    if (i > 0) HorizontalDivider(color = Gold.copy(alpha = 0.2f))
                    ContentEntry(a)
                }
            }
        }
        item {
            Collapsible("রমজানের হাদিস") {
                val hadith = content[DailyKind.RAMADAN_HADITH] ?: emptyList()
                if (hadith.isEmpty()) Text("কনটেন্ট লোড করা যায়নি।", color = Ivory)
                hadith.forEachIndexed { i, h ->
                    if (i > 0) HorizontalDivider(color = Gold.copy(alpha = 0.2f))
                    ContentEntry(h)
                }
            }
        }
        item {
            Collapsible("রমজানের আমল") {
                amolGuide.forEach { (title, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("• " + title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ivory)
                        Text(body, fontSize = 12.sp, color = Ivory.copy(alpha = 0.85f))
                    }
                }
                Text(
                    "সাধারণ নির্দেশনা (আলেমের পর্যালোচনা বাকি)। সফর, অসুস্থতা, কাজা-কাফফারার মাসআলায় স্থানীয় আলেমের পরামর্শ নিন।",
                    fontSize = 10.sp, color = GlowColors.Amber
                )
            }
        }
    }
}

@Composable
private fun TimeChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Ivory.copy(alpha = 0.8f))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Gold)
    }
}
