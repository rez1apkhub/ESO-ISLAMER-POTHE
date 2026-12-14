package com.esoislamerpothe.app.core.amol

enum class ItemKind { GOOD, SIN }

/** TICK = done / not done; COUNT = a number per day; AMOUNT = money (taka) per day. */
enum class ItemUnit { TICK, COUNT, AMOUNT }

data class AmolItem(
    val id: String,
    val title: String,
    val group: String,
    val kind: ItemKind,
    val unit: ItemUnit = ItemUnit.TICK
)

/**
 * The built-in checklist. These are only names of deeds to tick; no rewards, rulings or other
 * religious claims are attached. The sin groups should be reviewed by a scholar (docs/ISLAMIC_REVIEW_POLICY.md).
 */
object AmolCatalog {
    const val G_NAFL = "সুন্নাত ও নফল নামাজ"
    const val G_QURAN = "কোরআন ও জ্ঞান"
    const val G_ZIKR = "জিকির ও দোয়া"
    const val G_CHARITY = "দান ও সদকা"
    const val G_GOOD = "ভালো কাজ"
    const val G_MY_GOOD = "আমার আমল"
    const val G_SMALL = "ছোট ভুল"
    const val G_BIG = "বড় গুনাহ"
    const val G_MY_SIN = "আমার তালিকা"

    val goodGroups = listOf(G_NAFL, G_QURAN, G_ZIKR, G_CHARITY, G_GOOD, G_MY_GOOD)
    val sinGroups = listOf(G_SMALL, G_BIG, G_MY_SIN)

    private fun g(id: String, title: String, group: String, unit: ItemUnit = ItemUnit.TICK) =
        AmolItem("g_$id", title, group, ItemKind.GOOD, unit)

    private fun s(id: String, title: String, group: String) =
        AmolItem("s_$id", title, group, ItemKind.SIN, ItemUnit.COUNT)

    val presets: List<AmolItem> = listOf(
        g("tahajjud", "তাহাজ্জুদ", G_NAFL),
        g("ishraq", "ইশরাক", G_NAFL),
        g("chasht", "চাশত", G_NAFL),
        g("witr", "বিতর", G_NAFL),
        g("sunnah", "সুন্নাত ও নফল (ফরজের সাথে)", G_NAFL),

        g("tilawat", "কোরআন তিলাওয়াত", G_QURAN),
        g("tafsir", "অনুবাদ/তাফসির পাঠ", G_QURAN),
        g("ilm", "ইসলামী জ্ঞান অর্জন (বই/লেকচার)", G_QURAN),

        g("morning_zikr", "সকালের জিকির", G_ZIKR),
        g("evening_zikr", "সন্ধ্যার জিকির", G_ZIKR),
        g("sleep_dua", "ঘুমের আগের দোয়া ও জিকির", G_ZIKR),
        g("istighfar", "ইস্তিগফার", G_ZIKR, ItemUnit.COUNT),
        g("durood", "দরুদ", G_ZIKR, ItemUnit.COUNT),
        g("dua", "দোয়া করা", G_ZIKR),
        g("tawbah", "তাওবা করেছি", G_ZIKR),

        g("sadaqah", "দান-সদকা (টাকা)", G_CHARITY, ItemUnit.AMOUNT),
        g("in_kind", "খাদ্য/বস্তু দান", G_CHARITY),
        g("zakat_fitra", "যাকাত/ফিতরা আদায়", G_CHARITY),

        g("parents", "পিতামাতার সেবা", G_GOOD),
        g("kin", "আত্মীয়ের খোঁজখবর", G_GOOD),
        g("salam", "সালাম দেওয়া", G_GOOD),
        g("sick", "রোগী দেখা", G_GOOD),
        g("neighbour", "প্রতিবেশীর সাহায্য", G_GOOD),
        g("forgive", "ক্ষমা করা", G_GOOD),
        g("truth", "সত্য কথা বলা", G_GOOD),
        g("trust", "আমানত রক্ষা", G_GOOD),

        s("anger", "রাগ ও কড়া কথা", G_SMALL),
        s("time", "সময় নষ্ট/অলসতা", G_SMALL),
        s("waste", "অপচয়", G_SMALL),
        s("promise", "ওয়াদা ভঙ্গ", G_SMALL),
        s("gaze", "দৃষ্টির অসংযম", G_SMALL),

        s("lie", "মিথ্যা বলা", G_BIG),
        s("backbite", "গীবত/পরনিন্দা", G_BIG),
        s("hurt", "কাউকে কষ্ট দেওয়া/জুলুম", G_BIG),
        s("rights", "অন্যের হক নষ্ট", G_BIG),
        s("haram_income", "হারাম উপার্জন (সুদ/ঘুষ)", G_BIG)
    )

    fun all(custom: List<AmolItem>): List<AmolItem> = presets + custom
}
