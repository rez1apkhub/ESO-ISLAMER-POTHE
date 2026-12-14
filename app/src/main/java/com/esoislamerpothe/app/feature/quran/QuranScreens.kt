package com.esoislamerpothe.app.feature.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.quran.Ayah
import com.esoislamerpothe.app.core.quran.QuranRepository
import com.esoislamerpothe.app.core.quran.QuranStore
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.entrance

private val Gold = GlassTokens.Gold
private val Ivory = GlassTokens.Ivory

@Composable
fun QuranListScreen(onOpenSurah: (surah: Int, ayah: Int) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.index(context) }
    val store = remember { QuranStore(context) }
    val last = remember { store.lastRead() }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(GlassTokens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("পবিত্র কোরআন", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Gold)
        }
        if (last != null) {
            item {
                val info = surahs[last.surah - 1]
                GlassCard(
                    modifier = Modifier.fillMaxWidth().entrance(0),
                    onClick = { onOpenSurah(last.surah, last.ayah) },
                    reading = true
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("সর্বশেষ পাঠ — পড়া চালিয়ে যান", fontSize = 12.sp, color = Ivory.copy(alpha = 0.85f))
                        Text(
                            info.name + " · আয়াত " + BnFormat.digits(last.ayah.toString()),
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Gold
                        )
                    }
                }
            }
        }
        items(surahs, key = { it.number }) { s ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenSurah(s.number, 1) },
                reading = true
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        BnFormat.digits(s.number.toString()),
                        fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Gold,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(s.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ivory)
                        Text(
                            s.meaning + " · " + (if (s.isMeccan) "মক্কী" else "মাদানী") + " · " +
                                BnFormat.digits(s.ayahCount.toString()) + " আয়াত",
                            fontSize = 12.sp, color = Ivory.copy(alpha = 0.8f)
                        )
                    }
                    Text(s.arabic, fontSize = 20.sp, color = Gold)
                }
            }
        }
    }
}

@Composable
fun QuranReaderScreen(surah: Int, startAyah: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { QuranStore(context) }
    val info = remember(surah) { QuranRepository.index(context)[surah - 1] }
    val ayahs: List<Ayah> = remember(surah) { QuranRepository.surah(context, surah) }
    var size by remember { mutableIntStateOf(store.arabicSize) }
    var showTr by remember { mutableStateOf(store.showTranslation) }
    val listState = rememberLazyListState()

    // header item is index 0, ayah n is at index n
    LaunchedEffect(surah) {
        if (startAyah > 1) listState.scrollToItem(startAyah.coerceAtMost(ayahs.size))
    }
    LaunchedEffect(surah) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { idx ->
            val a = idx.coerceIn(1, ayahs.size)
            store.saveLastRead(surah, a)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(GlassTokens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(Modifier.fillMaxWidth(), reading = true) {
                Column(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(info.arabic, fontSize = 30.sp, color = Gold, textAlign = TextAlign.Center)
                    Text(info.name + " — " + info.meaning, fontSize = 14.sp, color = Ivory)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassChip("আ−", false) { size = (size - 2).coerceAtLeast(20); store.arabicSize = size }
                        GlassChip("আ+", false) { size = (size + 2).coerceAtMost(44); store.arabicSize = size }
                        GlassChip("অনুবাদ", showTr) { showTr = !showTr; store.showTranslation = showTr }
                    }
                    Text(
                        "আরবি: উসমানী হাফস · বাংলা অনুবাদ: শাইখ মুহিউদ্দীন খান (ওপেন ডেটাসেট, আলেমদের পর্যালোচনা বাকি)",
                        fontSize = 10.sp, color = Ivory.copy(alpha = 0.65f), textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(ayahs, key = { it.number }) { a ->
            GlassCard(
                Modifier.fillMaxWidth(),
                reading = true,
                onClick = { store.saveLastRead(surah, a.number) }
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        BnFormat.digits(a.number.toString()),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Gold
                    )
                    Text(
                        a.arabic,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = size.sp,
                        lineHeight = (size * 1.9f).sp,
                        textAlign = TextAlign.End,
                        color = Ivory
                    )
                    if (showTr && a.bengali.isNotBlank()) {
                        Text(a.bengali, fontSize = 15.sp, lineHeight = 22.sp, color = Ivory.copy(alpha = 0.92f))
                    }
                }
            }
        }
    }
}
