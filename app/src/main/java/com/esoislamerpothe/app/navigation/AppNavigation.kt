package com.esoislamerpothe.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.esoislamerpothe.app.ui.components.GlassNavigationBar
import com.esoislamerpothe.app.ui.components.GlassBackdrop
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import com.esoislamerpothe.app.ui.components.GlassBackground
import com.esoislamerpothe.app.ui.components.DockItem
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.esoislamerpothe.app.feature.common.ModuleItem
import com.esoislamerpothe.app.feature.common.ModuleList
import com.esoislamerpothe.app.feature.home.HomeScreen
import com.esoislamerpothe.app.feature.prayer.PrayerScreen
import com.esoislamerpothe.app.feature.ramadan.RamadanScreen
import com.esoislamerpothe.app.feature.qibla.QiblaScreen
import com.esoislamerpothe.app.feature.notify.NotifyScreen
import com.esoislamerpothe.app.feature.tasbih.TasbihScreen
import com.esoislamerpothe.app.core.notify.PrayerAlarms
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.esoislamerpothe.app.core.amol.AmolStore
import com.esoislamerpothe.app.core.amol.UserProfile
import com.esoislamerpothe.app.feature.amol.AmolTrackerScreen
import com.esoislamerpothe.app.feature.quran.QuranListScreen
import com.esoislamerpothe.app.feature.quran.QuranReaderScreen
import com.esoislamerpothe.app.feature.quran.QuranMushafScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.esoislamerpothe.app.feature.amol.ProfileSetupScreen
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Column
import com.esoislamerpothe.app.ui.components.AppHeader

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "হোম", Icons.Filled.Home),
    Quran("quran", "কোরআন", Icons.AutoMirrored.Filled.MenuBook),
    Ramadan("ramadan", "রমজান", Icons.Filled.NightsStay),
    Amol("amol", "আমল", Icons.Filled.CheckCircle),
    Ibadah("ibadah", "ইবাদত", Icons.Filled.Favorite),
    Settings("settings", "সেটিংস", Icons.Filled.Settings)
}

private val quranModules = listOf(
    ModuleItem("পবিত্র কোরআন", "১১৪টি সূরা, ৩০টি পারা — যাচাইকৃত আরবি পাঠ"),
    ModuleItem("অনুবাদ ও তাফসির", "লাইসেন্স যাচাইয়ের পর যুক্ত হবে"),
    ModuleItem("তাজবিদ ও অডিও তিলাওয়াত", "যাচাইকৃত তথ্য ও লাইসেন্সসহ"),
    ModuleItem("বুকমার্ক ও পাঠের অগ্রগতি", "ব্যক্তিগত তথ্য ডিভাইসে সংরক্ষিত থাকবে")
)

private const val ROUTE_PRAYER = "prayer"
private const val ROUTE_QIBLA = "qibla"
private const val ROUTE_NOTIFY = "notify"
private const val ROUTE_TASBIH = "tasbih"
private const val ROUTE_KNOWLEDGE = "knowledge"

private val ibadahModules = listOf(
    ModuleItem("ইসলামিক অডিও", "নিজের অডিও সংগ্রহ ও প্লেয়ার", "audio_center"),
    ModuleItem("নির্বাচিত কোরআনের আয়াত", "সূত্রসহ পাঠ", "quran_collections"),
    ModuleItem("নামাজ শিক্ষা", "অ্যানিমেশন প্রিভিউ", "namaz_learning"),
    ModuleItem("নামাজের সময়সূচি ও নিষিদ্ধ সময়", "অবস্থানভিত্তিক গণনা; বিজ্ঞপ্তি সেটিংস আলাদা", ROUTE_PRAYER),
    ModuleItem("কিবলা কম্পাস", "ডিভাইস সেন্সরভিত্তিক", ROUTE_QIBLA),
    ModuleItem("নামাজের বিজ্ঞপ্তি ও সময় সমন্বয়", "ওয়াক্ত শুরুর বিজ্ঞপ্তি, আগাম স্মরণ, মিনিট যোগ-বিয়োগ", ROUTE_NOTIFY),
    ModuleItem("ডিজিটাল তাসবিহ", "গণনা, লক্ষ্য ও চক্র — ফোনে সংরক্ষিত", ROUTE_TASBIH),
    ModuleItem("আমল ট্র্যাকার", "নামাজ, কাজা, রোজা, ভালো আমল, গুনাহ ও ড্যাশবোর্ড", Tab.Amol.route),
    ModuleItem("যাকাত হিসাব", "নিজের নিসাব ও সম্পদের মূল্য দিয়ে আনুমানিক হিসাব", "zakat"),
    ModuleItem("ইসলামী জ্ঞান বিভাগ", "হাদিস, দোয়া, শিক্ষা — ধাপে ধাপে আসছে", ROUTE_KNOWLEDGE)
)

private val knowledgeModules = listOf(
    ModuleItem("ইসলামিক লাইব্রেরি", "ক্যাটাগরি ও ব্যক্তিগত PDF বুকশেলফ", "library"),
    ModuleItem("হাদিস শরিফ", "বিদ্যমান নির্বাচিত হাদিস — আলেমের পর্যালোচনা বাকি", "hadith_library"),
    ModuleItem("দোয়া ও জিকির", "আরবি, উচ্চারণ, অর্থ ও সূত্র", "dua_library"),
    ModuleItem("আল্লাহর ৯৯টি নাম", "আরবি, উচ্চারণ, অর্থ"),
    ModuleItem("নামাজ শিক্ষা", "অ্যানিমেশন প্রিভিউ — পর্যালোচনা বাকি", "namaz_learning"),
    ModuleItem("হজ ও ওমরাহ", "ধাপে ধাপে শিক্ষা"),
    ModuleItem("মাসআলা-মাসায়েল", "যাচাইকৃত কনটেন্ট ও পর্যালোচনা প্রয়োজন"),
    ModuleItem("জীবনী ও ইতিহাস", "রাসুলুল্লাহ ﷺ, সাহাবি ও নবীগণ"),
    ModuleItem("জান্নাত-জাহান্নাম ও পরকাল", "কোরআন ও হাদিসের সূত্রসহ"),
    ModuleItem("শিশুদের ইসলামী শিক্ষা", "সহজ ভাষায়"),
    ModuleItem("ইসলামী ক্যালেন্ডার", "হিজরি ও গ্রেগরিয়ান মাস, তারিখভিত্তিক নামাজের সময়", "islamic_calendar")
)

private val settingsModules = listOf(
    ModuleItem("অবস্থান ও গণনা পদ্ধতি", "শহর/জিপিএস, গণনা পদ্ধতি, আসর, হিজরি তারিখ সমন্বয়", ROUTE_PRAYER),
    ModuleItem("বিজ্ঞপ্তি ও সময় সমন্বয়", "ওয়াক্তের বিজ্ঞপ্তি, আগাম স্মরণ, মিনিট যোগ-বিয়োগ", ROUTE_NOTIFY),
    ModuleItem("ভাষা ও থিম", "পরবর্তী ধাপে আসছে"),
    ModuleItem("অফলাইন ব্যাকআপ", "নিজের আমল, তাসবিহ ও কোরআনের তথ্য সংরক্ষণ ও পুনরুদ্ধার", "backup"),
    ModuleItem("দৈনিক আমল ও অগ্রগতির প্রতিবেদন", "চার্টসহ", Tab.Amol.route)
)

@Composable
fun AppRoot() {
    val appContext = LocalContext.current
    val amolStore = remember { AmolStore(appContext) }
    var profile by remember { mutableStateOf(amolStore.profile()) }
    var dataRevision by remember { mutableIntStateOf(0) }
    val p = profile
    if (p == null) {
        // First launch: choose male/female once; tracking starts from this moment.
        GlassBackground(backdrop = GlassBackdrop.Calm) {
            ProfileSetupScreen(onDone = { g ->
                amolStore.setProfile(UserProfile(g, System.currentTimeMillis()))
                profile = amolStore.profile()
            })
        }
        return
    }
    key(dataRevision) { MainShell(p, onRestored = { profile = amolStore.profile(); dataRevision++ }) }
}

@Composable
private fun MainShell(profile: UserProfile, onRestored: () -> Unit) {
    val navController = rememberNavController()
    val appContext = LocalContext.current
    LaunchedEffect(Unit) {
        PrayerAlarms.ensureChannel(appContext)
        PrayerAlarms.reschedule(appContext)
    }
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val dockItems = Tab.entries.map { DockItem(it.route, it.label, it.icon) }
    val selectedRoute = when (currentRoute) {
        ROUTE_PRAYER, ROUTE_QIBLA, ROUTE_NOTIFY, ROUTE_TASBIH, ROUTE_KNOWLEDGE, "namaz_learning", "dua_library", "library", "audio_center", "quran_collections", "hadith_library", "islamic_calendar", "zakat" -> Tab.Ibadah.route
        "backup" -> Tab.Settings.route
        "quran_search", "quran_font" -> Tab.Quran.route
        else -> if (currentRoute != null && (currentRoute.startsWith("reader/") || currentRoute.startsWith("mushaf/"))) Tab.Quran.route else currentRoute
    }

    val onHome = currentRoute == null || currentRoute == Tab.Home.route
    GlassBackground(backdrop = if (onHome) GlassBackdrop.Scene else GlassBackdrop.Calm) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                GlassNavigationBar(
                    items = dockItems,
                    selectedRoute = selectedRoute,
                    onSelect = { item ->
                        // Always works, even from a sub-page: clear everything above Home, then open the tab.
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
            AppHeader()
            NavHost(
                navController = navController,
                startDestination = Tab.Home.route,
                modifier = Modifier.weight(1f),
                enterTransition = { fadeIn(tween(260)) },
                exitTransition = { fadeOut(tween(180)) },
                popEnterTransition = { fadeIn(tween(260)) },
                popExitTransition = { fadeOut(tween(180)) }
            ) {
                composable(Tab.Home.route) {
                    HomeScreen(
                        onOpenPrayer = { navController.navigate(ROUTE_PRAYER) },
                        onOpenQibla = { navController.navigate(ROUTE_QIBLA) },
                        onOpenNotify = { navController.navigate(ROUTE_NOTIFY) },
                        onOpenAmol = {
                            navController.navigate(Tab.Amol.route) { launchSingleTop = true }
                        },
                        onOpenTasbih = { navController.navigate(ROUTE_TASBIH) },
                        onOpenSettings = {
                            navController.navigate(Tab.Settings.route) { launchSingleTop = true }
                        },
                        onOpenRamadan = { navController.navigate(Tab.Ramadan.route) },
                        onOpenLibrary = { navController.navigate("library") },
                        onOpenNamaz = { navController.navigate("namaz_learning") },
                        onOpenDua = { navController.navigate("dua_library") },
                        onOpenQuran = { navController.navigate(Tab.Quran.route) },
                        onOpenCalendar = { navController.navigate("islamic_calendar") },
                        onOpenHadith = { navController.navigate("hadith_library") },
                        onOpenAudio = { navController.navigate("audio_center") },
                        onOpenBackup = { navController.navigate("backup") },
                        onOpenReader = { sur, ay -> navController.navigate("reader/$sur/$ay") }
                    )
                }
                composable(Tab.Quran.route) {
                    QuranListScreen(
                        onOpenSurah = { sur, ay -> navController.navigate("reader/$sur/$ay") },
                        onOpenMushaf = { pg -> navController.navigate("mushaf/$pg") },
                        onOpenSearch = { navController.navigate("quran_search") },
                        onOpenFont = { navController.navigate("quran_font") }
                    )
                }
                composable(
                    "mushaf/{page}",
                    arguments = listOf(navArgument("page") { type = NavType.IntType })
                ) { entry ->
                    QuranMushafScreen(startPage = (entry.arguments?.getInt("page") ?: 1).coerceIn(1, 604))
                }
                composable(
                    "reader/{surah}/{ayah}",
                    arguments = listOf(
                        navArgument("surah") { type = NavType.IntType },
                        navArgument("ayah") { type = NavType.IntType }
                    )
                ) { entry ->
                    QuranReaderScreen(
                        surah = (entry.arguments?.getInt("surah") ?: 1).coerceIn(1, 114),
                        startAyah = entry.arguments?.getInt("ayah") ?: 1
                    )
                }
                composable(Tab.Ibadah.route) {
                    ModuleList("ইবাদত", ibadahModules, onOpen = { navController.navigate(it) })
                }
                composable(Tab.Ramadan.route) { RamadanScreen() }
                composable("islamic_calendar") { com.esoislamerpothe.app.feature.calendar.IslamicCalendarScreen() }
                composable("backup") { com.esoislamerpothe.app.feature.settings.BackupScreen(onRestored) }
                composable("zakat") { com.esoislamerpothe.app.feature.zakat.ZakatScreen() }
                composable("quran_search") { com.esoislamerpothe.app.feature.quran.QuranSearchScreen { sur, ay -> navController.navigate("reader/$sur/$ay") } }
                composable("quran_font") { com.esoislamerpothe.app.feature.quran.ReaderFontScreen() }
                composable("library") { com.esoislamerpothe.app.feature.library.LibraryScreen() }
                composable("audio_center") { com.esoislamerpothe.app.feature.quran.AudioCenterScreen() }
                composable("quran_collections") { com.esoislamerpothe.app.feature.quran.QuranCollectionsScreen() }
                composable("hadith_library") { com.esoislamerpothe.app.feature.common.DuaLibraryScreen(com.esoislamerpothe.app.core.content.DailyKind.HADITH) }
                composable("dua_library") { com.esoislamerpothe.app.feature.common.DuaLibraryScreen() }
                composable("namaz_learning") { com.esoislamerpothe.app.feature.prayer.NamazLearningScreen() }
                composable(ROUTE_PRAYER) { PrayerScreen() }
                composable(ROUTE_QIBLA) { QiblaScreen() }
                composable(ROUTE_NOTIFY) { NotifyScreen() }
                composable(ROUTE_TASBIH) { TasbihScreen() }
                composable(Tab.Amol.route) {
                    AmolTrackerScreen(profile, onOpenNotify = { navController.navigate(ROUTE_NOTIFY) })
                }
                composable(ROUTE_KNOWLEDGE) { ModuleList("ইসলামী জ্ঞান", knowledgeModules, onOpen = { navController.navigate(it) }) }
                composable(Tab.Settings.route) {
                    ModuleList("সেটিংস", settingsModules, onOpen = { navController.navigate(it) })
                }
            }
            }
        }
    }
}
