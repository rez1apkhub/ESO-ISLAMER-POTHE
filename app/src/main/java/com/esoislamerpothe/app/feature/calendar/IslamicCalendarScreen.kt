package com.esoislamerpothe.app.feature.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.calendar.HijriCalendar
import com.esoislamerpothe.app.core.calendar.MonthGrid
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.ui.components.GlassCard
import java.util.Calendar

@Composable
fun IslamicCalendarScreen() {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    val zone = settings.timeZone
    val today = remember {
        Calendar.getInstance(zone).let { MonthGrid.day(zone, it.get(Calendar.YEAR), it.get(Calendar.MONTH), it.get(Calendar.DAY_OF_MONTH)) }
    }
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableLongStateOf(today.timeInMillis) }
    val month = remember(monthOffset) {
        (today.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, monthOffset) }
    }
    val year = month.get(Calendar.YEAR)
    val monthIndex = month.get(Calendar.MONTH)
    val cells = remember(year, monthIndex) { MonthGrid.cells(zone, year, monthIndex) }
    val hijriDays = remember(cells, settings) {
        cells.map { if (it == 0L) null else HijriCalendar.fromMillis(it, settings.timeZoneId, settings.hijriOffset) }
    }
    val monthNames = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন", "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
    val selectedHijri = remember(selected, settings) { HijriCalendar.fromMillis(selected, settings.timeZoneId, settings.hijriOffset) }
    val prayer = remember(selected, settings) { PrayerSchedule.timesFor(settings, selected) }
    fun move(delta: Int) {
        monthOffset = (monthOffset + delta).coerceIn(-120, 120)
        selected = (today.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, monthOffset) }.timeInMillis
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ইসলামী ক্যালেন্ডার", style = MaterialTheme.typography.headlineSmall)
        Text(settings.locationName + " • গণনাভিত্তিক হিজরি তারিখ", style = MaterialTheme.typography.bodyMedium)
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFF68DDEB)) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { move(-1) }, enabled = monthOffset > -120, contentPadding = PaddingValues(4.dp)) { Text("‹ আগে") }
                    Text(monthNames[monthIndex] + " " + BnFormat.number(year), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { move(1) }, enabled = monthOffset < 120, contentPadding = PaddingValues(4.dp)) { Text("পরে ›") }
                }
                val months = hijriDays.filterNotNull().map { it.monthName + " " + BnFormat.number(it.year) }.distinct()
                Text(months.joinToString(" – "), modifier = Modifier.align(Alignment.CenterHorizontally), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth()) {
                    listOf("শনি", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র").forEachIndexed { i, name ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(name, fontSize = 11.sp, color = if (i == 6) Color(0xFFFFD17D) else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                cells.toList().chunked(7).filter { row -> row.any { it != 0L } }.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        row.forEachIndexed { column, millis ->
                            if (millis == 0L) Spacer(Modifier.weight(1f).height(50.dp))
                            else {
                                val day = Calendar.getInstance(zone).apply { timeInMillis = millis }.get(Calendar.DAY_OF_MONTH)
                                val hijri = hijriDays[cells.indexOf(millis)]!!
                                val isSelected = millis == selected
                                val isToday = millis == today.timeInMillis
                                val accent = when {
                                    isSelected -> Color(0xFF7EE0B0)
                                    isToday -> Color(0xFFEAB15C)
                                    column == 6 -> Color(0xFFEAB15C)
                                    else -> Color(0xFF5B84D8)
                                }
                                GlassCard(Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(9.dp), accent = accent, onClick = { selected = millis }) {
                                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(BnFormat.number(day), fontSize = 15.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected || isToday) accent else MaterialTheme.colorScheme.onSurface)
                                        Text(BnFormat.number(hijri.day), fontSize = 11.sp, color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
                TextButton(onClick = { monthOffset = 0; selected = today.timeInMillis }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("আজকের তারিখ") }
            }
        }
        GlassCard(Modifier.fillMaxWidth(), accent = Color(0xFFEAB15C)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(BnFormat.date(selected, zone), style = MaterialTheme.typography.titleMedium)
                Text(selectedHijri.format(), color = MaterialTheme.colorScheme.primary)
                HorizontalDivider()
                Text("নির্বাচিত দিনের নামাজের সময়", style = MaterialTheme.typography.titleSmall)
                listOf("ফজর" to prayer.fajr, "সূর্যোদয়" to prayer.sunrise, "যোহর" to prayer.dhuhr, "আসর" to prayer.asr, "মাগরিব" to prayer.maghrib, "এশা" to prayer.isha).forEach { (name, time) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name)
                        Text(time?.let { BnFormat.time(it, zone) } ?: "—", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        Text("নিচের ছোট সংখ্যা হিজরি দিনের সংখ্যা। স্থানীয় চাঁদ দেখার সঙ্গে তারিখের পার্থক্য হতে পারে। নামাজের সময় ও হিজরি সমন্বয় আপনার বর্তমান সেটিংস অনুযায়ী গণনা করা হয়েছে।", style = MaterialTheme.typography.bodySmall)
    }
}
