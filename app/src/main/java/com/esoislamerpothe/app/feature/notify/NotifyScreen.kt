package com.esoislamerpothe.app.feature.notify

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.notify.NotifyPlanner
import com.esoislamerpothe.app.core.notify.NotifySettings
import com.esoislamerpothe.app.core.notify.NotifySettingsStore
import com.esoislamerpothe.app.core.notify.PrayerAlarms
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettings
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.ui.components.GlassBox

@Composable
fun NotifyScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val notifyStore = remember { NotifySettingsStore(context) }
    val prayerStore = remember { PrayerSettingsStore(context) }
    var ns by remember { mutableStateOf(notifyStore.load()) }
    var ps by remember { mutableStateOf(prayerStore.load()) }
    var permissionDenied by remember { mutableStateOf(false) }

    fun applyNotify(s: NotifySettings) {
        ns = s
        notifyStore.save(s)
        PrayerAlarms.ensureChannel(context)
        PrayerAlarms.reschedule(context)
    }

    fun applyPrayer(s: PrayerSettings) {
        ps = s
        prayerStore.save(s)
        PrayerAlarms.reschedule(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) applyNotify(ns.copy(enabled = true))
    }

    val todayTimes = PrayerSchedule.timesFor(ps, System.currentTimeMillis())
    val timesList = listOf(todayTimes.fajr, todayTimes.dhuhr, todayTimes.asr, todayTimes.maghrib, todayTimes.isha)

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "নামাজের বিজ্ঞপ্তি",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ওয়াক্তের বিজ্ঞপ্তি", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                "প্রতিটি ওয়াক্ত শুরুর সময় ফোনে বিজ্ঞপ্তি আসবে।",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = ns.enabled,
                            onCheckedChange = { on ->
                                if (!on) {
                                    applyNotify(ns.copy(enabled = false))
                                } else if (!PrayerAlarms.hasNotificationPermission(context)) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    permissionDenied = false
                                    applyNotify(ns.copy(enabled = true))
                                }
                            }
                        )
                    }
                    if (permissionDenied) {
                        Text(
                            "বিজ্ঞপ্তির অনুমতি দেওয়া হয়নি। ফোনের সেটিংস > অ্যাপ > হিদায়াহ > বিজ্ঞপ্তি থেকে চালু করুন।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (ns.enabled && !PrayerAlarms.canScheduleExact(context)) {
                        Text(
                            "সঠিক সময়ে বিজ্ঞপ্তির জন্য \"অ্যালার্ম ও রিমাইন্ডার\" অনুমতি দিন। না দিলে বিজ্ঞপ্তি কয়েক মিনিট দেরিতে আসতে পারে।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        OutlinedButton(onClick = {
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                            .setData(Uri.parse("package:" + context.packageName))
                                    )
                                }
                            } catch (e: Exception) {
                                // Settings screen not available on this device; nothing else to do.
                            }
                        }) { Text("অনুমতির পাতা খুলুন") }
                    }
                }
            }
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("কাজা ও অনিশ্চিত নামাজের স্মরণ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "আমল ট্র্যাকারে কাজা বা নিশ্চিত-না-করা নামাজ থাকলে প্রতি ওয়াক্তের শুরুতে মনে করানো হবে।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = ns.kazaReminders, onCheckedChange = { applyNotify(ns.copy(kazaReminders = it)) })
                }
            }
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("আগাম স্মরণ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "ওয়াক্ত শুরুর কত মিনিট আগে একটি অতিরিক্ত স্মরণ চান?",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 5, 10, 15, 30).forEach { m ->
                            val label = if (m == 0) "নেই" else BnFormat.number(m) + " মি."
                            if (ns.remindBefore == m) {
                                Button(onClick = { applyNotify(ns.copy(remindBefore = m)) }) { Text(label, fontSize = 12.sp) }
                            } else {
                                OutlinedButton(onClick = { applyNotify(ns.copy(remindBefore = m)) }) { Text(label, fontSize = 12.sp) }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("প্রতি ওয়াক্তের সেটিং ও সময় সমন্বয়", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "স্থানীয় মসজিদের সময়ের সাথে মেলাতে প্রতি ওয়াক্তে −৩০ থেকে +৩০ মিনিট পর্যন্ত যোগ-বিয়োগ করতে পারবেন। এটি হোম ও সময়সূচির পাতাতেও কার্যকর হবে।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NotifyPlanner.NAMES.forEachIndexed { i, name ->
                        val adj = ps.adjustMinutes.getOrElse(i) { 0 }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = ns.perPrayer.getOrElse(i) { true },
                                onCheckedChange = { on ->
                                    applyNotify(ns.copy(perPrayer = ns.perPrayer.mapIndexed { j, v -> if (j == i) on else v }))
                                }
                            )
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(name, fontWeight = FontWeight.Bold)
                                Text(
                                    timesList[i]?.let { BnFormat.time(it, ps.timeZone) } ?: "—",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (adj > -30) applyPrayer(ps.copy(adjustMinutes = ps.adjustMinutes.mapIndexed { j, v -> if (j == i) v - 1 else v }))
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) { Text("−") }
                            Text(
                                (if (adj > 0) "+" else "") + BnFormat.number(adj),
                                modifier = Modifier.padding(horizontal = 8.dp),
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(
                                onClick = {
                                    if (adj < 30) applyPrayer(ps.copy(adjustMinutes = ps.adjustMinutes.mapIndexed { j, v -> if (j == i) v + 1 else v }))
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) { Text("+") }
                        }
                    }
                }
            }
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("পরীক্ষা", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    OutlinedButton(onClick = {
                        PrayerAlarms.ensureChannel(context)
                        PrayerAlarms.show(context, "পরীক্ষামূলক", System.currentTimeMillis(), 0)
                    }) { Text("একটি পরীক্ষামূলক বিজ্ঞপ্তি পাঠান") }
                    Text(
                        "এই সংস্করণে আজানের অডিও নেই; ফোনের ডিফল্ট বিজ্ঞপ্তি শব্দ বাজবে। যাচাইকৃত ও লাইসেন্সযুক্ত আজান রেকর্ডিং পেলে পরে যুক্ত হবে।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
