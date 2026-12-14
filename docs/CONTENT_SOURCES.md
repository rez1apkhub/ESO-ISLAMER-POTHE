# Content Sources and Licenses

All ayah, hadith and dua text in `app/src/main/assets/content/daily_content.json` was copied **by script**
(exact text, no retyping, no AI writing) from open datasets, by chapter/verse or hadith number.

| Content | Dataset (GitHub) | Edition | Used for |
|---|---|---|---|
| Quran Arabic (Uthmani, Hafs) | fawazahmed0/quran-api | ara-quranuthmanihaf | Ayah, Dua, Ramadan ayat |
| Quran Bengali translation | fawazahmed0/quran-api | ben-muhiuddinkhan (Shaykh Muhiuddin Khan) | Ayah, Dua, Ramadan ayat |
| 40 Hadith of Imam Nawawi, Arabic + Bengali | fawazahmed0/hadith-api | ara-nawawi, ben-nawawi | Daily hadith |
| Sahih al-Bukhari, Bengali | fawazahmed0/hadith-api | ben-bukhari | Ramadan hadith |
| Sahih Muslim, Bengali | fawazahmed0/hadith-api | ben-muslim | Ramadan hadith |

## Status of each entry
- `SourceVerified`: text copied exactly from the dataset above. **Scholar review is still pending.**
  The app shows "উৎস থেকে হুবহু নেওয়া — আলেমের পর্যালোচনা বাকি" under each such entry.
- `Approved`: reviewed by a named scholar (field `reviewer`). The app then shows "আলেম কর্তৃক পর্যালোচিত".

## Selection
- Ayah and dua entries were chosen by chapter:verse reference. Duas are Quranic duas (whole verses).
- Daily hadith: a subset of Imam Nawawi's collection with clean text; each carries the compiler's own
  source reference (Bukhari/Muslim/Tirmidhi) and the grading where the text states it.
- Hadith grading shown as "সহীহ (বুখারী ও মুসলিমে সংকলিত)" means the hadith is reported in those books;
  it is not an independent grading.
- Hadith Arabic for Bukhari/Muslim items is not shown because the dataset text includes the chain of narrators.

## LICENSE CHECK REQUIRED BEFORE PUBLISHING (e.g. Google Play)
The datasets are openly available on GitHub, but the **underlying texts and translations may carry their own
terms** (for example, Tanzil-derived Quran text requires attribution and unaltered text; hadith translations
come from various publishers). Confirm each license (or get permission) and add the required attribution
inside the app before any public release. Until then, treat this build as a personal/testing build.

## Not yet included
Tafsir, tajweed, audio recitation, non-Quranic duas (Hisnul Muslim etc.), other hadith books.


## Added with the tasbih and amol tracker (scholar review pending)

- `core/tasbih/Tasbih.kt` `DhikrCatalog`: eight short, widely known phrases (Arabic, Bangla reading, plain meaning), written by the developer, NOT copied from a dataset. No virtues or rewards are attached. Must be checked by a scholar before a public release. Quranic duas in the tasbih picker come from the verified `daily_content.json`.
- `core/amol/AmolCatalog.kt`: names of good deeds and of wrong deeds (grouped "ছোট ভুল" / "বড় গুনাহ"). Only names, no rulings. The grouping needs scholar review.
- Rules applied by the prayer tracker (`core/amol/Amol.kt`): a waqt is exempt only when it lies entirely inside a recorded period; a missed prayer goes to the kaza list until marked made up; missed Ramadan fasts always go to the kaza-roza list. These rules, including nifas, need scholar review.

## Quran reader (v0.3.0, mushaf mode v0.4.0)
- Arabic: `ara-quranuthmanihaf` (Uthmani Hafs); Bengali: `ben-muhiuddinkhan` — both from `fawazahmed0/quran-api`, bundled in `assets/quran/`.
- Status: SourceVerified. Scholar review and licence check are required before Play Store release.
- Mushaf mode (v0.4.0): page boundaries (604 pages, Madani) from `info.json` of `fawazahmed0/quran-api`. Font: Amiri Quran (SIL OFL 1.1, see `docs/AMIRI_QURAN_OFL.txt`). Tajweed colouring is NOT included: the open `cpfair/quran-tajweed` offsets do not align with the bundled text version.
- Not available / not written by the developer: Bengali transliteration (উচ্চারণ) and Bengali tafsir — no verified open dataset found; they will be added only from a licensed, verified source.

## Ramadan duas (v0.4.0) — `core/ramadan/RamadanDuas.kt`
- Iftar duas: Arabic + Bengali quoted from `fawazahmed0/hadith-api` (Sunan Abu Dawud 2357 — hasan; 2358 — daif). Status: SourceVerified.
- Roza niyat, Taraweeh niyat, Taraweeh tasbih and munajat: commonly practised wordings written by the developer — **scholar review pending** (labelled in the UI).
