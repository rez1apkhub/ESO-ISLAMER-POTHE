# HIDAYAH 1.0.0-rc3 — release audit

Personal testing only; not stable or approved for public distribution. User reported v0.16 successful. RC1, RC2 and RC3 Android builds and device tests not confirmed. RC3 core Java smoke and Quran structure validations passed; Gradle download blocked locally.

## Original 28 modules (source inspection, not runtime verification)

| Module | Status |
|---|---|
| Home | Implemented, device check pending |
| Prayer schedule | Implemented, accuracy/device check pending |
| Namaz learning | Partial procedural animation with direct pose jump and lower-detail mode; realistic models and scholar review pending |
| Quran | Partial; full text/translation assets, Madani pages, offline verse search and custom font import; exact bundled Indo-Pak font, Indo-Pak text/page arrangement, tafsir, word-by-word, synced audio pending |
| Hadith | Partial; searchable selected existing daily hadith, not complete Mishkat |
| Dua and dhikr | Partial; Quranic selections, full azkar pending |
| Tasbih | Implemented, device check pending |
| Prayer tracking | Implemented, rules review pending |
| Qada prayer | Implemented, rules review pending |
| Ramadan | Implemented, rules review pending |
| Qada fasting | Implemented, rules review pending |
| Nafl worship | Partial, amol tracking |
| Qibla | Implemented, sensor check pending |
| Zakat | Partial: user-supplied nisab/assets/debts and confirmed conditions; standard money arithmetic tested, scholar and device review pending; no automatic nisab prices |
| Hajj and Umrah | Not implemented |
| Fiqh | Not implemented |
| 99 Names | Not implemented |
| Prophet biography | Not implemented |
| Companions biography | Not implemented |
| Prophets biography | Not implemented |
| Paradise and Hell | Not implemented |
| Judgment and afterlife | Not implemented |
| Children education | Not implemented |
| Islamic calendar | Implemented dual Gregorian/Hijri month grid and selected-day calculated prayer schedule; local moon-sighting/feature device check pending. Bengali civil calendar not included. |
| Amol and progress | Implemented, device/rules review pending |
| Notifications | Partial, licensed azan and device tests pending |
| Profile/settings | Partial |
| Storage/sync | Local storage + scoped offline file backup/restore of tracker, Quran, favorites and tasbih; PDF/audio/notes and prayer/notification settings excluded. Cloud sync pending. |

Additional gaps: licensed reciter/ruqyah/nasheed catalog, background audio, EPUB, licensed books (PDF covers now obtained from user files), customizable dashboard, light/auto theme, live widget countdown.

## Release gates
- GitHub test and debug/release builds pass.
- Install debug APK and check navigation, audio, widget, alarms, Quran, PDF notes and data retention.
- Resolve outstanding requirements or obtain explicit scope acceptance.
- Verify religious content and licenses, sign release with owner credentials.

## RC2 specific gates
- Verify backup cancellation, invalid file handling, process/navigation refresh and restoration on phone with test records. File is not encrypted; checksum is corruption detection, not authentication. Multi-group restore is best-effort with rollback on write failure, not power-loss atomic.
- Verify calendar date alignment, Hijri offset, time zone, and prayer schedule against existing calculator.
- Compare detail and simple animation geometry on physical devices. No licensed photorealistic character or new religious content added.

## RC3 specific gates
- Verify text search on Arabic and Bengali queries, navigation jumps and original verse display on device.
- Test trusted custom TTF/OTF preview and restart/reset, verify glyph coverage with a qualified reviewer. No new Quran font supplied.
- Test PDF first-page covers, cache behavior, permissions, metadata editing and existing PDF notes.
- Verify Zakat on Android with sample figures; scholar review of guidance and scope. Source: https://islamic-relief.org/zakat-calculator/ and https://islamic-relief.org/nisab/.
