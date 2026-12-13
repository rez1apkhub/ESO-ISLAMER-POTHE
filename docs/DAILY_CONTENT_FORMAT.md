# Daily Ayah / Hadith / Dua — content format

File: `app/src/main/assets/content/daily_content.json`

The home screen shows one entry per category per day (rotating by day of year).
An entry is displayed **only if** `status` is `"Approved"` (scholar-reviewed) or `"SourceVerified"`
(copied exactly from a named dataset, review pending) and `translation` and `source` are not empty
(`arabic` is also required for ayah, dua and ramadan_ayah). Drafts (`Draft`, `Reviewed`) are ignored.
Sections: `ayah`, `hadith`, `dua`, `ramadan_ayah`, `ramadan_hadith`.

## Entry fields

| Field | Meaning |
|---|---|
| id | Unique id, e.g. `ayah-001` |
| arabic | Arabic text copied from a verified source (never typed from memory or AI) |
| transliteration | Optional Bangla pronunciation |
| translation | Bangla meaning from a licensed translation |
| source | Exact reference. Ayah: surah and ayah number. Hadith: book, chapter, number. Dua: source book/ayah/hadith |
| grade | Hadith grading with the scholar's name (required for hadith by policy) |
| reviewer | Name of the reviewing scholar |
| status | `Draft`, `Reviewed` (hidden), `SourceVerified` (shown with review-pending label), `Approved` (shown as scholar-reviewed) |

## Shape (structure only — not real content)

```json
{
  "ayah": [
    {
      "id": "ayah-001",
      "arabic": "<verified Arabic text>",
      "transliteration": "",
      "translation": "<licensed Bangla translation>",
      "source": "<surah name, surah:ayah>",
      "grade": "",
      "reviewer": "<reviewer name>",
      "status": "Approved"
    }
  ],
  "hadith": [],
  "dua": []
}
```

Check the Arabic against the verified Quran/Hadith source and confirm the translation license
(see CONTENT_SOURCES.md) before setting `status` to `Approved`.
