package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.tasbih.TasbihLogic
import com.esoislamerpothe.app.core.tasbih.TasbihState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihTest {
    @Test fun countsAndCompletesRound() {
        var s = TasbihState(target = 3, day = "d1")
        var r = TasbihLogic.tap(s, "d1"); s = r.state
        assertEquals(1, s.count); assertFalse(r.roundCompleted)
        r = TasbihLogic.tap(s, "d1"); s = r.state
        r = TasbihLogic.tap(s, "d1"); s = r.state
        assertTrue(r.roundCompleted)
        assertEquals(0, s.count); assertEquals(1, s.rounds); assertEquals(3, s.todayTotal)
    }

    @Test fun unlimitedNeverCompletes() {
        var s = TasbihState(target = 0, day = "d1")
        repeat(200) { s = TasbihLogic.tap(s, "d1").state }
        assertEquals(200, s.count); assertEquals(0, s.rounds)
    }

    @Test fun newDayResetsTodayTotalOnly() {
        val s = TasbihState(count = 5, target = 33, rounds = 2, todayTotal = 50, day = "d1")
        val n = TasbihLogic.tap(s, "d2").state
        assertEquals(1, n.todayTotal); assertEquals(6, n.count); assertEquals(2, n.rounds)
    }

    @Test fun resetKeepsTodayTotal() {
        val n = TasbihLogic.reset(TasbihState(count = 5, rounds = 2, todayTotal = 50, day = "d1"))
        assertEquals(0, n.count); assertEquals(0, n.rounds); assertEquals(50, n.todayTotal)
    }
}
