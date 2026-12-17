package com.esoislamerpothe.app.feature.prayer

import android.Manifest
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.ui.components.GlassBox
import com.esoislamerpothe.app.core.location.Cities
import com.esoislamerpothe.app.core.location.LocationProvider
import com.esoislamerpothe.app.core.prayer.AsrMethod
import com.esoislamerpothe.app.core.prayer.CalculationMethod
import com.esoislamerpothe.app.core.prayer.ForbiddenTimes
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettings
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.core.prayer.TimeRuling
import kotlinx.coroutines.delay
import java.util.TimeZone

@Composable
fun PrayerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { PrayerSettingsStore(context) }
    var settings by remember { mutableStateOf(store.load()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var gpsMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    fun update(s: PrayerSettings) {
        settings = s
        store.save(s)
    }

    val fetchGps: () -> Unit = {
        gpsMessage = "অবস্থান খোঁজা হচ্ছে…"
        LocationProvider.requestCurrent(context) { loc ->
            if (loc == null) {
                gpsMessage = "অবস্থান পাওয়া যায়নি। ফোনের লোকেশন চালু আছে কি না দেখুন, অথবা তালিকা থেকে শহর নির্বাচন করুন।"
            } else {
                update(
                    settings.copy(
                        locationName = "জিপিএস (" + BnFormat.decimal(loc.latitude, 3) + ", " +
                            BnFormat.decimal(loc.longitude, 3) + ")",
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        timeZoneId = TimeZone.getDefault().id,
                        usesGps = true
                    )
                )
                gpsMessage = null
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) {
            fetchGps()
        } else {
            gpsMessage = "লোকেশনের অনুমতি দেওয়া হয়নি। তালিকা থেকে শহর নির্বাচন করতে পারেন।"
        }
    }

    val minuteKey = now / 60_000
    val times = remember(settings, minuteKey) { PrayerSchedule.timesFor(settings, now) }
    val restricted = remember(times) { ForbiddenTimes.forDay(times) }
    val next = PrayerSchedule.next(settings, now)
    val tz = settings.timeZone

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "নামাজের সময়সূচি",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            SectionCard {
                Text(settings.locationName, style = MaterialTheme.typography.titleMedium)
                Text(
                    BnFormat.date(now, tz),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (next != null) {
                    Text(
                        "পরবর্তী নামাজ: " + next.name + " — " + BnFormat.time(next.time, tz),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "আর বাকি: " + BnFormat.countdown(next.time - now),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else {
                    Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।")
                }
            }
        }

        item {
            SectionCard {
                TimeRow("ফজর", times.fajr, tz, next?.time == times.fajr && times.fajr != null)
                TimeRow("সূর্যোদয়", times.sunrise, tz, next?.time == times.sunrise && times.sunrise != null)
                TimeRow("যোহর", times.dhuhr, tz, next?.time == times.dhuhr && times.dhuhr != null)
                TimeRow("আসর", times.asr, tz, next?.time == times.asr && times.asr != null)
                TimeRow("মাগরিব (সূর্যাস্ত)", times.maghrib, tz, next?.time == times.maghrib && times.maghrib != null)
                TimeRow("এশা", times.isha, tz, next?.time == times.isha && times.isha != null)
                Text(
                    "সময়গুলো অবস্থান ও নির্বাচিত গণনা পদ্ধতি অনুযায়ী জ্যোতির্বিজ্ঞানের হিসাবে নির্ণীত। " +
                        "স্থানীয় মসজিদ বা ইসলামিক ফাউন্ডেশনের সময়সূচির সাথে সামান্য পার্থক্য থাকতে পারে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text("নিষিদ্ধ ও মাকরুহ সময়", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Text(
                "খসড়া — আলেমের পর্যালোচনা বাকি। মিনিটের সীমা প্রতিষ্ঠানভেদে ভিন্ন হতে পারে; আনুমানিক হিসাব।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (restricted.isEmpty()) {
            item { Text("এই অবস্থানের জন্য সময় নির্ণয় করা যায়নি।") }
        }
        items(restricted.size) { i ->
            val p = restricted[i]
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(p.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (p.ruling == TimeRuling.FORBIDDEN) "নিষিদ্ধ" else "মাকরুহ",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (p.ruling == TimeRuling.FORBIDDEN) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                }
                Text(
                    BnFormat.time(p.start, tz) + " – " + BnFormat.time(p.end, tz),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    p.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text("অবস্থান ও গণনা পদ্ধতি", style = MaterialTheme.typography.titleLarge)
        }
        item {
            SectionCard {
                Text("অবস্থান", style = MaterialTheme.typography.labelLarge)
                OptionDropdown(
                    current = settings.locationName,
                    options = Cities.all,
                    optionLabel = { it.name },
                    onSelect = { city ->
                        gpsMessage = null
                        update(settings.withCity(city))
                    }
                )
                Button(
                    onClick = {
                        if (LocationProvider.hasPermission(context)) {
                            fetchGps()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("জিপিএস দিয়ে আমার অবস্থান নির্ধারণ") }
                val msg = gpsMessage
                if (msg != null) {
                    Text(msg, style = MaterialTheme.typography.bodySmall)
                }

                Text("ফজর ও এশার গণনা পদ্ধতি", style = MaterialTheme.typography.labelLarge)
                OptionDropdown(
                    current = settings.method.label,
                    options = CalculationMethod.entries.toList(),
                    optionLabel = { it.label },
                    onSelect = { update(settings.copy(method = it)) }
                )

                Text("আসরের হিসাব", style = MaterialTheme.typography.labelLarge)
                OptionDropdown(
                    current = settings.asrMethod.label,
                    options = AsrMethod.entries.toList(),
                    optionLabel = { it.label },
                    onSelect = { update(settings.copy(asrMethod = it)) }
                )
                Text("হিজরি তারিখ সমন্বয় (চাঁদ দেখা অনুযায়ী)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { update(settings.copy(hijriOffset = (settings.hijriOffset - 1).coerceAtLeast(-2))) }
                    ) { Text("−১ দিন") }
                    Text(
                        (if (settings.hijriOffset > 0) "+" else "") + BnFormat.number(settings.hijriOffset) + " দিন",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(
                        onClick = { update(settings.copy(hijriOffset = (settings.hijriOffset + 1).coerceAtMost(2))) }
                    ) { Text("+১ দিন") }
                }
                Text(
                    "ডিফল্ট: বাংলাদেশের জন্য কারাচি পদ্ধতি ও হানাফি আসর। আপনার অনুসৃত মত বা স্থানীয় নিয়ম অনুযায়ী পরিবর্তন করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    GlassBox(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    }
}

@Composable
private fun TimeRow(name: String, millis: Long?, tz: TimeZone, upcoming: Boolean) {
    GlassBox(tint = if (upcoming) Color(0xFF64D9A2) else Color(0xFF367C91), shape = RoundedCornerShape(14.dp)) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(if (upcoming) "$name • পরবর্তী" else name, style = MaterialTheme.typography.titleMedium)
        Text(
            if (millis == null) "—" else BnFormat.time(millis, tz),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
    }
}

@Composable
private fun <T> OptionDropdown(
    current: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(current)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}
