package com.esoislamerpothe.app.core.ramadan

data class RamadanDua(
    val title: String,
    val arabic: String,
    val bangla: String,
    val source: String,
    /** true = text and grading come from the bundled open hadith dataset; false = common practice, scholar review pending. */
    val sourceVerified: Boolean
)

/**
 * Ramadan duas.
 * Iftar duas: Arabic and Bengali are quoted from the open hadith dataset (fawazahmed0/hadith-api, Sunan Abu Dawud).
 * Niyat / Taraweeh texts are commonly practised wordings, NOT scholar-reviewed yet — they are labelled in the UI
 * and listed in docs/CONTENT_SOURCES.md.
 */
object RamadanDuas {
    val items = listOf(
        RamadanDua(
            title = "রোজার নিয়ত (সাহরির সময়)",
            arabic = "وَبِصَوْمِ غَدٍ نَوَيْتُ مِنْ شَهْرِ رَمَضَانَ",
            bangla = "আমি রমজান মাসের আগামীকালের রোজা রাখার নিয়ত করলাম। (মনে মনে নিয়ত করাই মূল; মুখে বলা প্রচলিত রীতি।)",
            source = "প্রচলিত নিয়ত — আলেমের পর্যালোচনা বাকি",
            sourceVerified = false
        ),
        RamadanDua(
            title = "ইফতারের দোয়া (হাসান)",
            arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الأَجْرُ إِنْ شَاءَ اللَّهُ",
            bangla = "পিপাসা দূরীভূত হয়েছে, শিরা-উপশিরাগুলো সিক্ত হয়েছে এবং ইনশাআল্লাহ প্রতিদানও নির্ধারিত হয়েছে।",
            source = "সুনান আবু দাউদ ২৩৫৭ — হাসান (আলবানি প্রমুখ)",
            sourceVerified = true
        ),
        RamadanDua(
            title = "ইফতারের দোয়া (সনদ দুর্বল)",
            arabic = "اللَّهُمَّ لَكَ صُمْتُ وَعَلَى رِزْقِكَ أَفْطَرْتُ",
            bangla = "হে আল্লাহ! আমি আপনার উদ্দেশ্যেই সওম পালন করেছি এবং আপনার দেয়া রিযিক দ্বারাই ইফতার করেছি।",
            source = "সুনান আবু দাউদ ২৩৫৮ — দুর্বল (আলবানি প্রমুখ); সহীহ সনদের দোয়া ওপরেরটি",
            sourceVerified = true
        ),
        RamadanDua(
            title = "তারাবির নিয়ত",
            arabic = "",
            bangla = "মনে মনে নিয়ত: “আমি আল্লাহর জন্য তারাবির ২ রাকাত সুন্নত নামাজ আদায়ের নিয়ত করলাম।” (জামাতে হলে ইমামের পেছনে।)",
            source = "প্রচলিত নিয়ত — আলেমের পর্যালোচনা বাকি",
            sourceVerified = false
        ),
        RamadanDua(
            title = "তারাবির প্রতি ৪ রাকাতের পর তাসবিহ",
            arabic = "سُبْحَانَ ذِي الْمُلْكِ وَالْمَلَكُوتِ، سُبْحَانَ ذِي الْعِزَّةِ وَالْعَظَمَةِ وَالْهَيْبَةِ وَالْقُدْرَةِ وَالْكِبْرِيَاءِ وَالْجَبَرُوتِ، سُبْحَانَ الْمَلِكِ الْحَيِّ الَّذِي لَا يَنَامُ وَلَا يَمُوتُ، سُبُّوحٌ قُدُّوسٌ رَبُّنَا وَرَبُّ الْمَلَائِكَةِ وَالرُّوحِ",
            bangla = "পবিত্র সেই সত্তা যিনি রাজত্ব ও মহাক্ষমতার অধিকারী; পবিত্র তিনি, যিনি মর্যাদা, মহত্ত্ব, প্রতাপ, শক্তি, বড়ত্ব ও প্রভাবের অধিকারী; পবিত্র সেই চিরঞ্জীব বাদশাহ যিনি ঘুমান না, মারা যান না; অতি পবিত্র, অতি নির্মল আমাদের রব ও ফেরেশতা ও রুহের রব।",
            source = "প্রচলিত তাসবিহ — আলেমের পর্যালোচনা বাকি",
            sourceVerified = false
        ),
        RamadanDua(
            title = "তারাবির পর মুনাজাত",
            arabic = "اللَّهُمَّ إِنَّا نَسْأَلُكَ الْجَنَّةَ وَنَعُوذُ بِكَ مِنَ النَّارِ",
            bangla = "হে আল্লাহ! আমরা আপনার কাছে জান্নাত চাই এবং জাহান্নাম থেকে আপনার আশ্রয় চাই। এরপর নিজের ভাষায় দুনিয়া-আখিরাতের কল্যাণ, ক্ষমা ও রহমত চেয়ে দোয়া করুন।",
            source = "প্রচলিত মুনাজাত — আলেমের পর্যালোচনা বাকি",
            sourceVerified = false
        )
    )
}
