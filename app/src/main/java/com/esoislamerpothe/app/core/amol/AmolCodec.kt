package com.esoislamerpothe.app.core.amol

/** Plain-text storage formats (no JSON library, so this stays testable on the JVM). Parsers ignore bad entries. */
object AmolCodec {
    // ---- prayer marks: "key:c,key:c" ----
    fun encodeMarks(m: Map<Long, PrayerMark>): String = m.entries.joinToString(",") { "${it.key}:${it.value.code}" }

    fun decodeMarks(s: String?): Map<Long, PrayerMark> {
        val out = mutableMapOf<Long, PrayerMark>()
        s?.split(",")?.forEach { part ->
            val p = part.split(":")
            val k = p.getOrNull(0)?.toLongOrNull()
            val c = p.getOrNull(1)?.firstOrNull()
            val mk = c?.let { PrayerMark.fromCode(it) }
            if (k != null && mk != null) out[k] = mk
        }
        return out
    }

    // ---- periods: "start-end-n;start-end-n" ----
    fun encodePeriods(l: List<Period>): String = l.joinToString(";") { "${it.start}-${it.end}-${if (it.nifas) 1 else 0}" }

    fun decodePeriods(s: String?): List<Period> =
        s?.split(";")?.mapNotNull { part ->
            val p = part.split("-")
            val a = p.getOrNull(0)?.toLongOrNull()
            val b = p.getOrNull(1)?.toLongOrNull()
            if (a == null || b == null) null else Period(a, b, p.getOrNull(2) == "1")
        } ?: emptyList()

    // ---- daily checklist log: "day|id|count;..." ----
    fun encodeLog(m: Map<String, Int>): String = m.entries.filter { it.value > 0 }.joinToString(";") {
        // map key is "day|id"
        "${it.key}|${it.value}"
    }

    fun decodeLog(s: String?): Map<String, Int> {
        val out = mutableMapOf<String, Int>()
        s?.split(";")?.forEach { part ->
            val p = part.split("|")
            val day = p.getOrNull(0)?.toLongOrNull()
            val id = p.getOrNull(1)
            val n = p.getOrNull(2)?.toIntOrNull()
            if (day != null && !id.isNullOrBlank() && n != null && n > 0) out[logKey(day, id)] = n
        }
        return out
    }

    fun logKey(day: Long, id: String): String = "$day|$id"

    // ---- custom items: one per line, tab separated: id, title, kind, unit ----
    fun encodeItems(l: List<AmolItem>): String =
        l.joinToString("\n") { "${it.id}\t${clean(it.title)}\t${it.kind.name}\t${it.unit.name}\t${clean(it.group)}" }

    fun decodeItems(s: String?): List<AmolItem> =
        s?.lines()?.mapNotNull { line ->
            val p = line.split("\t")
            if (p.size < 5 || p[0].isBlank() || p[1].isBlank()) return@mapNotNull null
            val kind = runCatching { ItemKind.valueOf(p[2]) }.getOrNull() ?: return@mapNotNull null
            val unit = runCatching { ItemUnit.valueOf(p[3]) }.getOrNull() ?: return@mapNotNull null
            AmolItem(p[0], p[1], p[4], kind, unit)
        } ?: emptyList()

    fun clean(t: String): String = t.replace('\t', ' ').replace('\n', ' ').trim()

    // ---- nafl roza: "day:code,day:code" ----
    fun encodeNafl(m: Map<Long, Char>): String = m.entries.joinToString(",") { "${it.key}:${it.value}" }

    fun decodeNafl(s: String?): Map<Long, Char> {
        val out = mutableMapOf<Long, Char>()
        s?.split(",")?.forEach { part ->
            val p = part.split(":")
            val d = p.getOrNull(0)?.toLongOrNull()
            val c = p.getOrNull(1)?.firstOrNull()
            if (d != null && c != null) out[d] = c
        }
        return out
    }

    // ---- kaza roza: "year:day:reason:done;..." ----
    data class KazaRoza(val hijriYear: Int, val day: Int, val reason: Char, val done: Boolean)

    fun encodeKazaRoza(l: List<KazaRoza>): String =
        l.joinToString(";") { "${it.hijriYear}:${it.day}:${it.reason}:${if (it.done) 1 else 0}" }

    fun decodeKazaRoza(s: String?): List<KazaRoza> =
        s?.split(";")?.mapNotNull { part ->
            val p = part.split(":")
            val y = p.getOrNull(0)?.toIntOrNull()
            val d = p.getOrNull(1)?.toIntOrNull()
            val r = p.getOrNull(2)?.firstOrNull()
            if (y == null || d == null || r == null) null else KazaRoza(y, d, r, p.getOrNull(3) == "1")
        } ?: emptyList()
}
