package com.esoislamerpothe.app.feature.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import com.esoislamerpothe.app.R
import com.esoislamerpothe.app.core.quran.MushafItem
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
fun QuranListScreen(
    onOpenSurah: (surah: Int, ayah: Int) -> Unit,
    onOpenMushaf: (page: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.index(context) }
    val store = remember { QuranStore(context) }
    val last = remember { store.lastRead() }
    var mushaf by remember { mutableStateOf(store.mushafMode) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(GlassTokens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip("অর্থসহ পাঠ", !mushaf, Modifier.weight(1f), compact = true) { mushaf = false; store.mushafMode = false }
                GlassChip("মুসহাফ (তিলাওয়াত)", mushaf, Modifier.weight(1f), compact = true) { mushaf = true; store.mushafMode = true }
            }
        }
        if (mushaf) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenMushaf(store.mushafPage) },
                    reading = true
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("মুসহাফ — পাতা উল্টে পড়ুন", fontSize = 12.sp, color = Ivory.copy(alpha = 0.85f))
                        Text(
                            "পাতা " + BnFormat.digits(store.mushafPage.toString()) + " থেকে চালিয়ে যান",
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Gold
                        )
                    }
                }
            }
        }
        if (last != null && !mushaf) {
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
                onClick = {
                    if (mushaf) onOpenMushaf(QuranRepository.surahStartPage(context, s.number))
                    else onOpenSurah(s.number, 1)
                },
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


private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"
private fun arabicNumber(n: Int): String = n.toString().map { ARABIC_DIGITS[it - '0'] }.joinToString("")

private val PageCream = Color(0xFFF7EDCF)
private val PageInk = Color(0xFF241A08)
private val PageGold = Color(0xFF9A7414)

/** Mushaf mode: 604 pages (Madani page boundaries), RTL, with a 3D page-turn effect. Original Quranic text, Amiri Quran font. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuranMushafScreen(startPage: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { QuranStore(context) }
    val state = rememberPagerState(initialPage = (startPage - 1).coerceIn(0, 603)) { QuranRepository.PAGE_COUNT }
    var size by remember { mutableIntStateOf(store.arabicSize.coerceIn(22, 40)) }
    val font = remember { FontFamily(Font(R.font.amiri_quran)) }

    LaunchedEffect(state) {
        snapshotFlow { state.currentPage }.collect { store.mushafPage = it + 1 }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassChip("আ−", false, compact = true) { size = (size - 2).coerceAtLeast(22); store.arabicSize = size }
            GlassChip("আ+", false, compact = true) { size = (size + 2).coerceAtMost(40); store.arabicSize = size }
            Text(
                "পাতা " + BnFormat.digits((state.currentPage + 1).toString()) + " / " + BnFormat.digits("604"),
                Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, color = Ivory
            )
            Text("← পাতা উল্টান", fontSize = 10.sp, color = Ivory.copy(alpha = 0.7f))
        }
        // reverseLayout: page 1 on the right, swipe right-to-left to go forward, like a real mushaf.
        HorizontalPager(
            state = state,
            reverseLayout = true,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            pageSpacing = 0.dp,
            beyondViewportPageCount = 1
        ) { page ->
            val offset = (state.currentPage - page) + state.currentPageOffsetFraction
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Spine on the right edge; page swings around it.
                        transformOrigin = TransformOrigin(1f, 0.5f)
                        cameraDistance = 14f * density
                        rotationY = (offset.coerceIn(-1f, 1f)) * -55f
                        alpha = 1f - (kotlin.math.abs(offset).coerceIn(0f, 1f) * 0.45f)
                    }
            ) {
                MushafPage(page + 1, size, font)
            }
        }
    }
}

@Composable
private fun MushafPage(page: Int, size: Int, font: FontFamily) {
    val context = LocalContext.current
    val items = remember(page) { QuranRepository.mushafPage(context, page) }
    Column(
        Modifier
            .fillMaxSize()
            .shadow(10.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFE9DAB0), PageCream, PageCream)))
            .border(2.dp, PageGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                items.forEach { item ->
                    when (item) {
                        is MushafItem.Title -> Box(
                            Modifier.fillMaxWidth()
                                .border(1.5.dp, PageGold, RoundedCornerShape(8.dp))
                                .background(PageGold.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.info.arabic, fontFamily = font, fontSize = (size + 2).sp, color = PageInk, fontWeight = FontWeight.Bold)
                        }
                        is MushafItem.Bismillah -> Text(
                            item.arabic, Modifier.fillMaxWidth(), fontFamily = font, fontSize = size.sp,
                            textAlign = TextAlign.Center, color = PageInk
                        )
                        is MushafItem.Ayat -> {
                            val text = buildAnnotatedString {
                                item.ayahs.forEach { a ->
                                    append(a.arabic)
                                    withStyle(SpanStyle(color = PageGold, fontWeight = FontWeight.Bold)) {
                                        append(" \uFD3F" + arabicNumber(a.number) + "\uFD3E ")
                                    }
                                }
                            }
                            Text(
                                text, Modifier.fillMaxWidth(), fontFamily = font, fontSize = size.sp,
                                lineHeight = (size * 1.95f).sp, textAlign = TextAlign.Justify, color = PageInk
                            )
                        }
                    }
                }
            }
        }
        Text(
            arabicNumber(page), Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
            fontFamily = font, fontSize = 14.sp, color = PageGold
        )
    }
}
