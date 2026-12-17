# HIDAYAH 1.0.0-rc1 — release audit

Personal testing only; not stable or approved for public distribution. User reported v0.16 successful. RC build and device tests pending.

## Original 28 modules (source inspection, not runtime verification)

| Module | Status |
|---|---|
| Home | Implemented, device check pending |
| Prayer schedule | Implemented, accuracy/device check pending |
| Namaz learning | Partial procedural animation; realistic models and scholar review pending |
| Quran | Partial; full text and translation assets, Madani pages; Indo-Pak font, tafsir, word-by-word, synchronized audio pending |
| Hadith | Partial; searchable selected existing daily hadith, not complete Mishkat |
| Dua and dhikr | Partial; Quranic selections, full azkar pending |
| Tasbih | Implemented, device check pending |
| Prayer tracking | Implemented, rules review pending |
| Qada prayer | Implemented, rules review pending |
| Ramadan | Implemented, rules review pending |
| Qada fasting | Implemented, rules review pending |
| Nafl worship | Partial, amol tracking |
| Qibla | Implemented, sensor check pending |
| Zakat | Not implemented |
| Hajj and Umrah | Not implemented |
| Fiqh | Not implemented |
| 99 Names | Not implemented |
| Prophet biography | Not implemented |
| Companions biography | Not implemented |
| Prophets biography | Not implemented |
| Paradise and Hell | Not implemented |
| Judgment and afterlife | Not implemented |
| Children education | Not implemented |
| Islamic calendar | Partial Hijri calculation, full calendar pending |
| Amol and progress | Implemented, device/rules review pending |
| Notifications | Partial, licensed azan and device tests pending |
| Profile/settings | Partial |
| Storage/sync | Local storage; cloud sync and backup pending |

Additional gaps: licensed reciter/ruqyah/nasheed catalog, background audio, EPUB, licensed books, customizable dashboard, light/auto theme, live widget countdown.

## Release gates
- GitHub test and debug/release builds pass.
- Install debug APK and check navigation, audio, widget, alarms, Quran, PDF notes and data retention.
- Resolve outstanding requirements or obtain explicit scope acceptance.
- Verify religious content and licenses, sign release with owner credentials.
