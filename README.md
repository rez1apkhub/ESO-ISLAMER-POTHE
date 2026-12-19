# হিদায়াহ (HIDAYAH) — 1.0.0-rc3

Native Android app (Kotlin + Jetpack Compose + Material 3). Formerly ESO ISLAMER POTHE.
Package: `com.esoislamerpothe.app`. Version code 20; Android 7.0+.
**Release candidate for personal testing, not a public/stable release.** v0.16 was reported successful by the owner; RC1/RC2/RC3 Android builds and device checks have not been confirmed here.

## RC3 improvements

- Quran: offline whole-Quran Arabic/Bengali literal verse search. Search-only normalization ignores selected Arabic recitation marks; original display text remains unchanged. At most 150 results displayed, full match count and direct verse navigation. Bookmark list now ignores invalid records instead of crashing.
- Quran fonts: install your own trusted licensed TTF/OTF (12 MiB max), preview Quran samples, and return to bundled Amiri Quran. Both verse and Mushaf readers, search results and Arabic surah labels use the selected font. No new licensed Indo-Pak font is bundled; the text remains Uthmani and the page boundaries remain Madani. Verify font shaping, diacritics and ligatures before use. The font is not included in the tracker backup.
- Library: local PDF first-page thumbnails on populated category tiles and individual books, preserving the existing 3D shelf and category counts. Covers are generated lazily with an 8 MiB memory cache and can be disabled. Sort books by title, rename books and move them across categories, without changing the actual PDF or its reading notes. Empty/unreadable PDFs retain the decorative shelf tile; persistent document access is required for new imports.
- Zakat: offline estimate based on user-supplied zakatable assets, eligible debts, chosen current nisab (BDT), and user-confirmed conditions. Standard monetary 2.5% arithmetic; does not decide eligibility, calculate live metal prices, or cover agricultural/livestock/special cases. No financial entries saved. Review with a qualified scholar before relying on the estimate. Source: [Islamic Relief Worldwide calculator](https://islamic-relief.org/zakat-calculator/) and [nisab explanation](https://islamic-relief.org/nisab/).
- CI smoke checks add numeric precision, threshold, confirmation, invalid inputs and search normalization tests.

## Retained RC2 improvements

- Home: 12 compact multicolor glass quick actions, with direct Hadith, audio, calendar and backup access.
- Calendar: Saturday-first Gregorian month grid with calculated Hijri day numbers in each cell; previous/next month, today, selected date and calculated prayer times. Uses saved location, time zone, calculation method, Asr convention, manual adjustments and Hijri offset. Range: ±120 months. Local moon sighting may differ.
- Backup: create and select an offline `.hidayah` file using Android's document picker. Includes profile, daily amol, prayer and fasting records, tasbih history, Quran bookmarks and reading preferences, Ramadan progress, and hadith/dua favorites. Import checks the file format, field types, size (4 MiB) and SHA-256 integrity before presenting a replacement confirmation. Import replaces the included groups (not a merge); the app refreshes its navigation/profile afterward. Files are **not encrypted**: keep them private. PDF/audio files, PDF notes, location/notification settings and document access permissions are excluded deliberately. On a new installation, finish initial profile setup before restoring.
- Namaz preview: direct pose selector, saved camera/gender/step/quality preferences across configuration changes, wrapped yaw and optional simpler geometry. Geometry remains procedural; it is not a photorealistic human model or approved full prayer lesson.
- CI validates Quran asset structure and executes standalone Java backup/calendar smoke tests before Android unit tests and APK assembly.

See `docs/RELEASE_AUDIT.md` for remaining original modules and gates. Quran text/data and religious instructions remain subject to source/licensing/scholar review; see `docs/CONTENT_SOURCES.md` and `docs/ISLAMIC_REVIEW_POLICY.md`.

## GitHub deployment (two ZIP parts)

1. Extract **both** release ZIPs into the same empty folder; their contents have the same project root. Do not upload ZIP containers themselves.
2. Upload the extracted Part 1 contents, then Part 2 contents, to the existing GitHub repo's root. Keep directories intact (including the hidden `.github`). Replace same-name files; do not delete files from previous parts while uploading.
3. Verify the root contains `app/`, `gradle/`, `scripts/`, `.github/`, `gradlew`, `build.gradle.kts` and `settings.gradle.kts`.
4. After **both** parts are committed, open Actions > Android Build; test must succeed before the build starts. The artifact `eso-islamer-pothe-debug-apk` contains the debug APK. The unsigned release APK is not a signed distribution build.
5. Install the debug APK and check version 1.0.0-rc3 in Android app info. For updates, Android requires the same signing key; if installation fails due to a different signature, do not uninstall before backing up data. Send the Actions error log if a test or build fails.

## Test status and device checklist

Locally passed: `python3 scripts/check_quran.py` (structural validation, not religious verification), `bash scripts/check_core.sh` (Java backup codec, Gregorian month grid, Zakat math and Quran search normalization).
Gradle attempt failed before build due unavailable Gradle distribution download in the execution environment. No Android compile, signed APK, emulator or physical-device test was performed.

On phone:
- Quran: find الحمد and a Bengali word, tap a result, verify verse position, test invalid/empty query; import a trusted custom font, check all marks in verse and Mushaf modes, restart, reset to Amiri Quran. Do not rely on the imported appearance if marks are missing.
- Library: add a local sample PDF, confirm category and book cover, rename/move and read it; check notes and bookmarks remain tied to the PDF; turn covers off; open an unreadable/password-protected PDF and verify fallback.
- Zakat: sample confirmed assets ৳500,000, eligible debts ৳100,000, sample threshold ৳400,000 => arithmetic estimate ৳10,000. This threshold is only a test value, not a real nisab. Try above-threshold, below-threshold, unchecked and invalid inputs.
- Home: open all 12 tiles and return; confirm labels fit, touch targets work and prior modules remain usable.
- Calendar: choose previous/next and today's month, confirm day numbers, compare selected-day prayer schedule with the existing prayer screen for today and test Hijri offset.
- Backup: after saving sample test data, export; change a test bookmark or tasbih count; import and confirm it restores. Cancel once and verify no data changed. Try a non-backup file; no records should change. Keep a private copy of the original backup before testing restore. Test on a secondary device/profile if possible.
- Namaz: test male/female, all camera modes, direct pose selector, normal/detail and simple graphics, pause/repeat/zoom.
- Regression: Quran, prayers, notification alarms, PDF reading/notes, audio and widget.

## Existing features

Quran 114 surahs, Bengali translation, 604-page Madani layout, glow controls and bookmarks; prayer timetable and alerts, Qibla, Ramadan, tasbih, amol tracker, local audio player, selected hadith/duas, local PDF library with notes, procedural prayer preview and widget. Some modules remain partial or pending; release audit is authoritative.

## Build locally

Open in Android Studio with JDK 17 and Android SDK 35. Run `./gradlew testDebugUnitTest assembleDebug` after dependency sync. Keep signing credentials out of Git; see `docs/BUILD_GUIDE.md`.
