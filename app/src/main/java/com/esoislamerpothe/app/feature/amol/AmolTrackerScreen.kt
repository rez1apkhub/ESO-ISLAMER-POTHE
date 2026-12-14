package com.esoislamerpothe.app.feature.amol

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.amol.AmolStore
import com.esoislamerpothe.app.core.amol.ItemKind
import com.esoislamerpothe.app.core.amol.UserProfile
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens
import kotlinx.coroutines.delay

private enum class AmolTab(val label: String) {
    Prayer("নামাজ"), Roza("রোজা"), Good("ভালো আমল"), Sin("ভুল/গুনাহ"), Dashboard("ড্যাশবোর্ড")
}

@Composable
fun AmolTrackerScreen(profile: UserProfile, onOpenNotify: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val model = remember(profile) {
        AmolModel(AmolStore(context), PrayerSettingsStore(context).load(), profile)
    }
    var tab by remember { mutableStateOf(AmolTab.Prayer) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(20_000)
        }
    }
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            "আমল ট্র্যাকার",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = GlassTokens.Gold,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AmolTab.entries.forEach { t -> GlassChip(t.label, tab == t) { tab = t } }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
        ) {
            when (tab) {
                AmolTab.Prayer -> PrayerSection(model, now, onOpenNotify)
                AmolTab.Roza -> RozaSection(model, now)
                AmolTab.Good -> DeedsSection(model, now, ItemKind.GOOD)
                AmolTab.Sin -> DeedsSection(model, now, ItemKind.SIN)
                AmolTab.Dashboard -> DashboardSection(model, now)
            }
        }
    }
}
