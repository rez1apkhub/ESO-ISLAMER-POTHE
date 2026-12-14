# Roadmap

Phases follow your project brief. A phase is "done" only when it builds, runs and is tested.

| Phase | Scope | Status |
|---|---|---|
| 1 | Project foundation, theme, navigation, icon, CI | Done (build verified by GitHub Actions only) |
| 2a | Prayer times (location, methods, Hanafi Asr, forbidden times), Qibla | Written; needs real-device test |
| 2b | Prayer notifications (AlarmManager, boot reschedule, permissions), early reminder, manual minute adjustment | Written; needs real-device test. No azan audio yet (needs a licensed, verified recording) |
| 2d | Premium emerald-and-gold glass redesign (Hidayah branding, new icon, scene backgrounds) | Written; needs on-phone visual check |
| 2c | Holographic 3D home, current-waqt countdown ring, daily ayah/hadith/dua, Ramadan page + tracker | Written; needs on-phone check; scholar review of content pending |
| 3 | Quran (verified Arabic text, translation, tafsir, tajweed, audio, bookmarks) | Not started — needs content sources/licenses |
| 4 | Hadith, Dua, 99 Names, Tasbih | Not started — needs content sources/licenses |
| 5 | Prayer/Qada, fasting/Qada, nafl, reports (Room database) | Not started |
| 6 | Knowledge library (zakat, hajj, fiqh, seerah, children) | Not started — needs scholar review |
| 7 | Firebase auth, sync, backup (needs your Firebase project) | Not started |
| 8 | Full testing, signed release | Not started |

## Planned structure change
The brief suggests multiple Gradle modules (core/*, feature/*). Phase 1 uses one `app` module with
feature packages so it builds reliably. Features will be split into modules when they grow.

## Decisions needed from you (later phases)
- Quran Arabic text source and Bengali translation/tafsir choices (licenses).
- Hadith books and translations, and who will review religious content.
- Firebase project + `google-services.json` (never commit it publicly).
- Release signing keystore.

## Next after v0.3.0
- Quran: search, bookmarks list, para/juz navigation, tafsir (licensed source).
- Azan audio (licensed, verified recording).
- Settings: change gender, backup/restore of amol data.
- Bangla calendar (needs verified rules).
