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
