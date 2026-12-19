package com.esoislamerpothe.app.core.quran;

import java.text.Normalizer;
import java.util.Locale;

/** Search-only normalization. Never changes the stored or displayed Quran strings. */
public final class QuranSearch {
    private QuranSearch() {}
    public static String normalize(String input) {
        String value = Normalizer.normalize(input, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            // Arabic vowel/recitation marks, tatweel, common Quranic annotation marks; preserve Bengali marks.
            if (c == '\u0640' || (c >= '\u0610' && c <= '\u061A') ||
                (c >= '\u064B' && c <= '\u065F') || c == '\u0670' ||
                (c >= '\u06D6' && c <= '\u06ED')) continue;
            if (c == '\u0671') c = '\u0627'; // alif wasla
            s.append(c);
        }
        return s.toString().trim().replaceAll("\\s+", " ");
    }
}
