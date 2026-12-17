# হিদায়াহ (Hidayah) — formerly ESO ISLAMER POTHE

Native Android app (Kotlin + Jetpack Compose + Material 3).

## Current status: Phase 1 (foundation) + Phase 2a (prayer times, Qibla)

| Item | Status |
|---|---|
| Android project, Gradle wrapper, version catalog | Done |
| App icon (Hidayah artwork: legacy, round, adaptive) | Done |
| Emerald/gold light and dark themes | Done |
| 5-tab navigation (হোম, কোরআন, ইবাদত, জ্ঞান, প্রোফাইল) | Done |
| Home screen: holographic glass header, prayer box (start–end, sunrise/sunset), ayah/hadith/dua boxes | Done — needs on-phone visual check |
| Floating emerald-glass navigation bar with gold outline | Done |
| Premium emerald-and-gold glass home on the Islamic night-scene background | Written — needs on-phone visual check |
| Digital Tasbih: thumb-zone counter, vibration (deep on every 10th and last count), tick sound in ringer mode, phrase list + Quranic duas + manual phrase, dashboard | Written — needs on-phone check |
| আমল ট্র্যাকার: 5-waqt confirmation (alone/jamaat/missed), kaza list, kaza reminders at every waqt, menstrual-period option, roza (fard/kaza/nafl), good deeds, wrong deeds, day/week/month/year dashboard | Written — needs on-phone check and scholar review of rules |
| Prayer notifications + manual minute adjustment (Ibadah > নামাজের বিজ্ঞপ্তি) | Written — needs real-device test |
| Hijri date (Umm al-Qura, ±2 day adjustment) | Done |
| Daily ayah / hadith / dua | Done — 20 ayat, 23 hadith, 16 Quranic duas copied from open datasets; scholar review pending (docs/CONTENT_SOURCES.md) |
| Holographic 3D home (tilt parallax, rainbow sheen), current-waqt time-remaining ring | Done — needs on-phone visual check |
| Ramadan tab (countdown, sehri/iftar, ayat, hadith, amol guide, 30-day tracker) | Done |
| GitHub Actions workflow (debug + unsigned release APK) | Done |
| Prayer times (astronomical calculation, 5 methods, Hanafi/Standard Asr, city list + GPS) | Done — first build pending |
| Forbidden (নিষিদ্ধ) and Makruh times | Done as **DRAFT** — scholar review pending |
| Qibla compass (sensor-based, declination-corrected) | Done — needs testing on a real phone |
| Unit tests (prayer times, Qibla) in CI | Done |
| Azan/prayer notifications, manual minute adjustment | **Not started** (Phase 2b) |
| Quran, Hadith, Dua, Tasbih, Qada, Fasting, Zakat, Sync | **Not started** — shown as "শীঘ্রই আসছে" |

Ayah, hadith and dua text is copied by script from open datasets (never written by AI) and is labeled
"scholar review pending" in the app. The forbidden/makruh-time explanations and the Ramadan amol guide are
marked DRAFT. Check licenses before any public release (docs/CONTENT_SOURCES.md).
Other content will be added only from verified, licensed sources following `docs/ISLAMIC_REVIEW_POLICY.md`.

## Build the APK with GitHub (no Android Studio needed)

1. Create a new GitHub repository (empty).
2. Upload the **contents** of this folder to the repository root
   (so `app/`, `gradle/`, `gradlew`, `.github/` are at the top level).
   Make sure the hidden `.github` folder is uploaded; with the git command line, `git add -A` includes it.
3. Open the **Actions** tab. The workflow **Android Build** runs on every push
   (or press **Run workflow**).
4. When it finishes, open the run and download the artifact
   **eso-islamer-pothe-debug-apk**. Unzip it and install `app-debug.apk` on your phone
   (allow "install unknown apps" for your browser/file manager).

If the build fails, open the failed step, copy the red error text and send it to me; I will fix it.

## Build locally (Android Studio)

Open this folder in Android Studio (JDK 17), let Gradle sync, press Run.

## Layout

```
app/                    Android application module
  src/main/java/com/esoislamerpothe/app/
    MainActivity.kt
    navigation/         Bottom navigation + routes
    feature/            One package per feature (home, common, ...)
    ui/theme/           Colors and theme
  src/main/res/         Icons (mipmap-*), strings, themes
store/                  512px Play Store icon + original artwork
docs/                   Roadmap, build guide, review policy
.github/workflows/      CI
```

### v0.11.0
- Qibla dial: cardinal labels, tick marks, gradient needle, turn guidance, alignment haptic, and accuracy-gated confirmation.
- Library: confirmation before removing a local book reference; original PDF is retained.
- Qibla distance calculation clamps floating-point roundoff.
- Pure Kotlin calculator smoke checks passed; Android compilation and device testing not performed.

### v0.12.0
- Native local PDF reader using Android PdfRenderer, page navigation, page jump and saved last page.
- Prayer schedule glass rows with next-prayer emphasis when the next prayer is in today's schedule.
- Android compilation and device testing pending. No new licensed assets included.

### v0.13.0
- Quran reader: local user-selected audio playback, pause, lifecycle cleanup. No bundled or remote reciter catalog; audio is not synchronized with verses.
- PDF reader: 100–300% zoom with scrolling and one persistent bookmark per book.
- Android compilation and device testing pending.

## v0.14.0 (partial Step 1)
Local categorized audio collection, persisted document access, seek/repeat/sleep timer, six Quran selections from existing data. Playback stops when screen leaves foreground. No licensed recordings, new font, or scholar review added. Android build untested.

## v0.16.0
- All-books shelf with cross-category title search.
- Persistent private per-page PDF notes.
- Based on v0.15.0 Hotfix. Android build and device verification pending.
- Licensed books, EPUB, realistic models, audio catalog and font remain outstanding.

## 1.0.0-rc1 (personal testing)
- Searchable selected hadith library using existing source-labelled entries, separate favorites.
- Quran asset integrity check in CI; build runs after tests.
- See docs/RELEASE_AUDIT.md for all 28 module statuses and blockers. Not a stable release.
