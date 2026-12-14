package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.amol.AmolCodec
import com.esoislamerpothe.app.core.tasbih.TasbihLogic
import com.esoislamerpothe.app.core.tasbih.TasbihState
import com.esoislamerpothe.app.core.tasbih.TasbihStatsCalc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihTest {
    @Test fun countsAndCompletesRound() {
        var s = TasbihState(target = 3)
        var r = TasbihLogic.tap(s); s = r.state
        assertEquals(1, s.count); assertFalse(r.roundCompleted); assertFalse(r.strong)
        s = TasbihLogic.tap(s).state
        r = TasbihLogic.tap(s); s = r.state
        assertTrue(r.roundCompleted); assertTrue(r.strong)
        assertEquals(0, s.count); assertEquals(1, s.rounds)
    }

    @Test fun strongVibrationEveryTenthAndAtTarget() {
        var s = TasbihState(target = 33)
        val strong = mutableListOf<Int>()
        for (i in 1..33) { val r = TasbihLogic.tap(s); s = r.state; if (r.strong) strong += i }
        assertEquals(listOf(10, 20, 30, 33), strong)
    }

    @Test fun unlimitedNeverCompletes() {
        var s = TasbihState(target = 0)
        repeat(200) { s = TasbihLogic.tap(s).state }
        assertEquals(200, s.count); assertEquals(0, s.rounds)
    }

    @Test fun selectingOtherDhikrResetsCountOnly() {
        val s = TasbihState(count = 5, rounds = 2, selected = "p-a")
        val n = TasbihLogic.select(s, "p-b")
        assertEquals(0, n.count); assertEquals(2, n.rounds); assertEquals("p-b", n.selected)
        assertEquals(s, TasbihLogic.select(s, "p-a"))
    }

    @Test fun statsFromLog() {
        val log = mapOf(
            AmolCodec.logKey(100, "p-a") to 10, AmolCodec.logKey(99, "p-a") to 5,
            AmolCodec.logKey(99, "c0") to 7, AmolCodec.logKey(90, "p-b") to 3
        )
        val st = TasbihStatsCalc.compute(log, 100)
        assertEquals(10, st.today); assertEquals(25, st.lifetime)
        assertEquals(25, st.last30Total); assertEquals(2, st.activeDaysStreak)
        assertEquals(7, st.last7.size); assertEquals(10, st.last7.last())
        assertEquals("p-a", st.byKey.first().first)
    }
}
