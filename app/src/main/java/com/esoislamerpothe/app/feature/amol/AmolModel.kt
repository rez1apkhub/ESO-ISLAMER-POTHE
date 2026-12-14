package com.esoislamerpothe.app.feature.amol

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.esoislamerpothe.app.core.amol.AmolCatalog
import com.esoislamerpothe.app.core.amol.AmolCodec
import com.esoislamerpothe.app.core.amol.AmolItem
import com.esoislamerpothe.app.core.amol.AmolStore
import com.esoislamerpothe.app.core.amol.ItemKind
import com.esoislamerpothe.app.core.amol.Period
import com.esoislamerpothe.app.core.amol.PrayerMark
import com.esoislamerpothe.app.core.amol.UserProfile
import com.esoislamerpothe.app.core.prayer.PrayerSettings

/** Holds the tracker data as Compose state and writes every change straight to the phone's storage. */
class AmolModel(private val store: AmolStore, val ps: PrayerSettings, val profile: UserProfile) {
    var marks by mutableStateOf(store.marks())
        private set
    var periods by mutableStateOf(store.periods())
        private set
    var customItems by mutableStateOf(store.customItems())
        private set
    var log by mutableStateOf(store.log())
        private set
    var nafl by mutableStateOf(store.nafl())
        private set
    var kaza by mutableStateOf(store.kazaRoza())
        private set

    /** Bumps on every change so derived values (dashboard) can be recomputed. */
    var version by mutableIntStateOf(0)
        private set

    val items: List<AmolItem> get() = AmolCatalog.all(customItems)

    private fun bump() { version++ }

    fun mark(key: Long, m: PrayerMark?) { store.setMark(key, m); marks = store.marks(); bump() }

    fun savePeriods(l: List<Period>) { store.savePeriods(l); periods = store.periods(); bump() }

    fun addCustom(title: String, kind: ItemKind) {
        store.addCustomItem(title, kind)
        customItems = store.customItems(); bump()
    }

    fun setLog(day: Long, id: String, count: Int) { store.setLog(day, id, count); log = store.log(); bump() }

    fun logOf(day: Long, id: String): Int = log[AmolCodec.logKey(day, id)] ?: 0

    fun setNafl(day: Long, code: Char?) { store.setNafl(day, code); nafl = store.nafl(); bump() }

    fun saveKaza(l: List<AmolCodec.KazaRoza>) { store.saveKazaRoza(l); kaza = store.kazaRoza(); bump() }
}
