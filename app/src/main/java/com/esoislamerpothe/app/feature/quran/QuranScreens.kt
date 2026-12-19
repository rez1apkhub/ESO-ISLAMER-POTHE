package com.esoislamerpothe.app.feature.quran

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.geometry.Offset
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
import com.esoislamerpothe.app.core.quran.ReaderFont
import com.esoislamerpothe.app.ui.components.GlassCard
import com.esoislamerpothe.app.ui.components.GlassChip
import com.esoislamerpothe.app.ui.components.GlassTokens
import com.esoislamerpothe.app.ui.components.entrance

private val Gold = GlassTokens.Gold
private val Ivory = GlassTokens.Ivory
private val glowColors = listOf(Color(0xFF39FF75), Color(0xFFFFCF56), Color(0xFF50BFFF), Color(0xFF59FFF0), Color(0xFFC18AFF), Color.White)
private val glowNames = listOf("সবুজ", "সোনালি", "নীল", "সায়ান", "বেগুনি", "সাদা")
private fun glowStyle(color: Color, strength: Int) = TextStyle(shadow = if (strength == 0) null else Shadow(color.copy(alpha = .95f), Offset.Zero, (strength / 4f).coerceAtLeast(1f)))
@Composable
private fun GlowControls(enabled: Boolean, color: Int, strength: Int, toggle: () -> Unit, changeColor: () -> Unit, changeStrength: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassChip("নিয়ন", enabled, compact = true, onClick = toggle)
            if (enabled) GlassChip(glowNames[color], true, compact = true, onClick = changeColor)
        }
        if (enabled) {
            Text("আলোর মাত্রা: $strength%", color = Ivory, fontSize = 12.sp)
            Slider(value = strength.toFloat(), onValueChange = { changeStrength(it.toInt()) }, valueRange = 0f..100f)
        }
    }
}


@Composable
fun QuranListScreen(
    onOpenSurah: (surah: Int, ayah: Int) -> Unit,
    onOpenMushaf: (page: Int) -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenFont: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val surahs = remember { QuranRepository.index(context) }
    val listFont = remember { ReaderFont.family(context) }
    val store = remember { QuranStore(context) }
    val last = remember { store.lastRead() }
    var savedOnly by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val filteredSurahs = surahs.filter { s -> search.isBlank() || listOf(s.name, s.arabic, s.meaning, s.number.toString(), BnFormat.digits(s.number.toString())).any { it.contains(search.trim(), ignoreCase = true) } }
    val saved = store.bookmarks().mapNotNull { key ->
        val parts = key.split(":")
        val sn = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        val an = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
        if (parts.size == 2 && sn in 1..surahs.size && an in 1..surahs[sn - 1].ayahCount) "$sn:$an" else null
    }.toSet()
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
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onOpenSearch, modifier = Modifier.weight(1f)) { Text("আয়াত অনুসন্ধান") }
                TextButton(onClick = onOpenFont, modifier = Modifier.weight(1f)) { Text("আরবি ফন্ট") }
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
        item { OutlinedTextField(value = search, onValueChange = { search = it; savedOnly = false }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("সূরা খুঁজুন (নাম বা নম্বর)") }) }
        if (!savedOnly && filteredSurahs.isEmpty()) item { Text("কোনো সূরা পাওয়া যায়নি", color = Ivory) }
        item { GlassChip("বুকমার্ক", savedOnly) { savedOnly = !savedOnly } }
        if (savedOnly) {
            items(saved.sortedWith(compareBy<String> { it.substringBefore(":").toInt() }.thenBy { it.substringAfter(":").toInt() })) { key ->
                val sn = key.substringBefore(":").toInt()
                val an = key.substringAfter(":").toInt()
                TextButton(onClick = { onOpenSurah(sn, an) }) { Text(surahs[sn-1].name + " · আয়াত " + BnFormat.digits(an.toString()), color = Gold) }
            }
            if (saved.isEmpty()) item { Text("কোনো বুকমার্ক নেই", color = Ivory) }
        }
        items(if (savedOnly) emptyList() else filteredSurahs, key = { it.number }) { s ->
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
                    Text(s.arabic, fontFamily = listFont, fontSize = 20.sp, color = Gold)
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
    var glow by remember { mutableStateOf(store.glow) }
    var hue by remember { mutableIntStateOf(store.glowColor) }
    var strength by remember { mutableIntStateOf(store.glowStrength) }
    var bookmarks by remember { mutableStateOf(store.bookmarks()) }
    var focus by remember { mutableStateOf(false) }
    val audio = rememberRecitationPlayer()
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { audio.load(it) } }
    val font = remember { ReaderFont.family(context) }
    val ink = if (glow) glowColors[hue] else Ivory
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = if (startAyah > 1) startAyah.coerceAtMost(ayahs.size) else 0)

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
        modifier = if (glow) modifier.fillMaxSize().background(Color.Black) else modifier.fillMaxSize(),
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
                    Text(info.arabic, fontFamily = font, fontSize = 30.sp, color = Gold, textAlign = TextAlign.Center)
                    Text(info.name + " — " + info.meaning, fontSize = 14.sp, color = Ivory)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassChip("আ−", false) { size = (size - 2).coerceAtLeast(20); store.arabicSize = size }
                        GlassChip("আ+", false) { size = (size + 2).coerceAtMost(44); store.arabicSize = size }
                        GlassChip("অনুবাদ", showTr) { showTr = !showTr; store.showTranslation = showTr }
                    }
                    GlassChip("শুধু পাঠ", focus) { focus = !focus }
                    if (!focus) {
                        Text("নিজের তিলাওয়াত অডিও (স্থানীয় ফাইল; সূরা মিলিয়ে নিন)", color = Ivory, fontSize = 12.sp)
                        Row {
                            TextButton(onClick = { audioPicker.launch(arrayOf("audio/*")) }) { Text("অডিও নির্বাচন", color = Gold) }
                            TextButton(onClick = { audio.toggle() }, enabled = audio.ready) { Text(if (audio.playing) "বিরতি" else "চালান", color = Gold) }
                        }
                        Text(audio.status, color = Ivory, fontSize = 12.sp)
                    }
                    GlowControls(glow, hue, strength, { glow = !glow; store.glow = glow }, { hue = (hue + 1) % 6; store.glowColor = hue }, { strength = it; store.glowStrength = it })
                    Text(
                        "আরবি: উসমানী হাফস · বাংলা অনুবাদ: শাইখ মুহিউদ্দীন খান (ওপেন ডেটাসেট, আলেমদের পর্যালোচনা বাকি)",
                        fontSize = 10.sp, color = Ivory.copy(alpha = 0.65f), textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(ayahs, key = { it.number }) { a ->
            Column(Modifier.fillMaxWidth().background(if (glow) Color.Black else Color(0xFF10372D), RoundedCornerShape(12.dp)).border(1.dp, if (glow) ink.copy(alpha = .22f) else Gold.copy(alpha = .45f), RoundedCornerShape(12.dp))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        BnFormat.digits(a.number.toString()),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Gold
                    )
                    Text(
                        a.arabic,
                        fontFamily = font,
                        style = if (glow) glowStyle(ink, strength) else TextStyle.Default,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = size.sp,
                        lineHeight = (size * 1.9f).sp,
                        textAlign = TextAlign.End,
                        color = ink
                    )
                    if (!focus) TextButton(onClick = { bookmarks = store.toggleBookmark(surah, a.number) }) { Text(if ("$surah:${a.number}" in bookmarks) "★ সংরক্ষিত" else "☆ বুকমার্ক", color = Gold) }
                    if (!focus && showTr && a.bengali.isNotBlank()) {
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
    val font = remember { ReaderFont.family(context) }

    var glow by remember { mutableStateOf(store.glow) }
    var hue by remember { mutableIntStateOf(store.glowColor) }
    var strength by remember { mutableIntStateOf(store.glowStrength) }
    LaunchedEffect(state) {
        snapshotFlow { state.currentPage }.collect { store.mushafPage = it + 1 }
    }

    Column(modifier = modifier.fillMaxSize().then(if (glow) Modifier.background(Color.Black) else Modifier)) {
        GlowControls(glow, hue, strength, { glow = !glow; store.glow = glow }, { hue = (hue + 1) % 6; store.glowColor = hue }, { strength = it; store.glowStrength = it })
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
                MushafPage(page + 1, size, font, glow, glowColors[hue], strength)
            }
        }
    }
}

@Composable
private fun MushafPage(page: Int, size: Int, font: FontFamily, glow: Boolean, neon: Color, strength: Int) {
    val ink = if (glow) neon else PageInk
    val style = if (glow) glowStyle(neon, strength) else TextStyle.Default
    val context = LocalContext.current
    val items = remember(page) { QuranRepository.mushafPage(context, page) }
    Column(
        Modifier
            .fillMaxSize()
            .shadow(10.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.horizontalGradient(if (glow) listOf(Color.Black, Color.Black) else listOf(Color(0xFFE9DAB0), PageCream, PageCream)))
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
                            Text(item.info.arabic, fontFamily = font, fontSize = (size + 2).sp, color = ink, style = style, fontWeight = FontWeight.Bold)
                        }
                        is MushafItem.Bismillah -> Text(
                            item.arabic, Modifier.fillMaxWidth(), fontFamily = font, fontSize = size.sp,
                            textAlign = TextAlign.Center, color = ink, style = style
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
                                lineHeight = (size * 1.95f).sp, textAlign = TextAlign.Justify, color = ink, style = style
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
