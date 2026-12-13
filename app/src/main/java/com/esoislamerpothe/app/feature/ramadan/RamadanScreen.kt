package com.esoislamerpothe.app.feature.ramadan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.content.DailyContent
import com.esoislamerpothe.app.core.content.DailyKind
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.core.ramadan.RamadanCalc
import com.esoislamerpothe.app.core.ramadan.RamadanTrackerStore
import com.esoislamerpothe.app.ui.components.ContentEntry
import com.esoislamerpothe.app.ui.components.GlassColors
import com.esoislamerpothe.app.ui.components.HoloBox
import com.esoislamerpothe.app.ui.components.rememberDeviceTilt
import kotlinx.coroutines.delay

private val amolGuide = listOf(
    "ফরজ রোজা" to "সুবহে সাদিক (ফজরের ওয়াক্ত শুরু) থেকে সূর্যাস্ত পর্যন্ত পানাহার ও রোজা ভঙ্গকারী বিষয় থেকে বিরত থাকা।",
    "সাহরি ও ইফতার" to "সাহরি খাওয়া (ওপরের সহীহ বুখারীর হাদিসে সাহরিতে বরকতের কথা এসেছে) এবং সূর্যাস্তের পর দেরি না করে ইফতার করা।",
    "তারাবি ও রাত জেগে ইবাদত" to "রমজানের রাতে ঈমান ও সওয়াবের আশায় নামাজ ও ইবাদতের ফজিলত ওপরের হাদিসে এসেছে।",
    "কুরআন তিলাওয়াত" to "রমজানে কুরআন নাযিল হয়েছে (সূরা বাকারা ২:১৮৫)। বেশি করে তিলাওয়াত, অর্থ বোঝা ও খতমের চেষ্টা করুন।",
    "দান-সদকা ও যাকাত" to "অভাবীদের সাহায্য করা, নিসাব পূর্ণ হলে যাকাত আদায় এবং ঈদের আগে সদকাতুল ফিতর আদায় করা।",
    "শেষ দশকে ই‘তিকাফ ও লাইলাতুল কদর" to "শেষ দশকে ই‘তিকাফ এবং এই দশকে লাইলাতুল কদর অনুসন্ধানের কথা ওপরের সহীহ বুখারীর হাদিসে এসেছে। সূরা কদর ওপরে দেখুন।",
    "দোয়া, ইস্তিগফার ও জিকির" to "বেশি করে দোয়া, তওবা-ইস্তিগফার ও আল্লাহর জিকির করা। সূরা বাকারা ২:১৮৬ আয়াতটিও দেখতে পারেন।",
    "গুনাহ থেকে বেঁচে থাকা" to "মিথ্যা, গিবত, ঝগড়া ও অশ্লীলতা থেকে বিরত থাকা — রোজা ঢাল, এ সম্পর্কিত সহীহ বুখারীর হাদিস ওপরে দেখুন।"
)

private val trackerLabels = listOf("রোজা", "তারাবি", "তিলাওয়াত", "দান")

@Composable
fun RamadanScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    val content = remember { DailyContent.load(context) }
    val store = remember { RamadanTrackerStore(context) }
    val tilt = rememberDeviceTilt()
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

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ---------- Hero ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Gold, depth = 1.3f) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "রমজান " + BnFormat.number(status.hijriYear) + " হিজরি",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (status.inRamadan) {
                        Text(
                            "রমজানের " + BnFormat.number(status.dayOfRamadan) + " তারিখ চলছে",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Text(
                            "রমজান শুরু হতে আর প্রায় " + BnFormat.number(status.daysUntil) + " দিন",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        "গণনাভিত্তিক হিজরি ক্যালেন্ডার (উম্মুল কুরা)। রমজানের প্রকৃত শুরু চাঁদ দেখার ওপর নির্ভর করে; " +
                            "প্রয়োজনে নামাজের সময়সূচি পাতায় হিজরি তারিখ ±২ দিন সমন্বয় করুন।",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- Sehri / Iftar ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Mint) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "আজকের সাহরি ও ইফতার",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TimeChip("সাহরি শেষ (ফজর শুরু)", times.fajr?.let { BnFormat.time(it, tz) } ?: "—")
                        TimeChip("ইফতার (মাগরিব)", times.maghrib?.let { BnFormat.time(it, tz) } ?: "—")
                    }
                    val iftar = times.maghrib
                    val fajr = times.fajr
                    if (iftar != null && now < iftar && fajr != null && now >= fajr) {
                        Text(
                            "ইফতারে বাকি " + BnFormat.clock(iftar - now),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (fajr != null && now < fajr) {
                        Text(
                            "সাহরি শেষ হতে বাকি " + BnFormat.clock(fajr - now),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (tomorrowFajr != null) {
                        Text(
                            "সাহরি শেষ হতে বাকি " + BnFormat.clock(tomorrowFajr - now),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        settings.locationName + " • সময় নামাজের সময়সূচির গণনা পদ্ধতি অনুযায়ী। সতর্কতার জন্য স্থানীয় সময়সূচির সাথে মিলিয়ে নিন।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------- Ayat ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Aqua, depth = 0.8f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        DailyKind.RAMADAN_AYAH.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val ayat = content[DailyKind.RAMADAN_AYAH] ?: emptyList()
                    if (ayat.isEmpty()) Text("কনটেন্ট লোড করা যায়নি।")
                    ayat.forEachIndexed { i, a ->
                        if (i > 0) HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
                        ContentEntry(a)
                    }
                }
            }
        }

        // ---------- Hadith ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Lilac, depth = 0.8f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        DailyKind.RAMADAN_HADITH.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val hadith = content[DailyKind.RAMADAN_HADITH] ?: emptyList()
                    if (hadith.isEmpty()) Text("কনটেন্ট লোড করা যায়নি।")
                    hadith.forEachIndexed { i, h ->
                        if (i > 0) HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
                        ContentEntry(h)
                    }
                }
            }
        }

        // ---------- Amol guide ----------
        item {
            HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Rose, depth = 0.8f) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "রমজানের আমল",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    amolGuide.forEach { (title, body) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("• " + title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(body, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        "সাধারণ নির্দেশনা (খসড়া — আলেমের পর্যালোচনা বাকি)। সফর, অসুস্থতা, কাজা-কাফফারা ইত্যাদি মাসআলার জন্য স্থানীয় আলেমের পরামর্শ নিন।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // ---------- Tracker ----------
        item {
            Text(
                "আমল ট্র্যাকার (ফোনেই সংরক্ষিত)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        val chunks = listOf(1..10, 11..20, 21..30)
        chunks.forEachIndexed { ci, range ->
            item {
                HoloBox(tilt = tilt, modifier = Modifier.fillMaxWidth(), tint = GlassColors.Mint, depth = 0.6f) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when (ci) {
                                    0 -> "প্রথম ১০ দিন"
                                    1 -> "দ্বিতীয় ১০ দিন"
                                    else -> "শেষ ১০ দিন"
                                },
                                Modifier.weight(1.2f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            trackerLabels.forEach { label ->
                                Text(label, Modifier.weight(1f), fontSize = 10.sp, textAlign = TextAlign.Center)
                            }
                        }
                        range.forEach { day ->
                            val isToday = status.inRamadan && status.dayOfRamadan == day
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    BnFormat.number(day) + (if (isToday) " ●" else ""),
                                    Modifier.weight(1.2f),
                                    fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                for (k in 0 until RamadanTrackerStore.KINDS) {
                                    val idx = (day - 1) * RamadanTrackerStore.KINDS + k
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Checkbox(
                                            checked = bits[idx],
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
        item {
            val roza = (0 until RamadanTrackerStore.DAYS).count { bits[it * RamadanTrackerStore.KINDS] }
            Text(
                "এ পর্যন্ত রোজা: " + BnFormat.number(roza) + " / " + BnFormat.number(RamadanTrackerStore.DAYS),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun TimeChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
    }
}
