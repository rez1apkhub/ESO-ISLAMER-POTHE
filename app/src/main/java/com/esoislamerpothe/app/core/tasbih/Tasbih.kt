package com.esoislamerpothe.app.core.tasbih

/** Counter state. [target] 0 means "no limit". [day] is the local date (yyyy-MM-dd) of [todayTotal]. */
data class TasbihState(
    val count: Int = 0,
    val target: Int = 33,
    val rounds: Int = 0,
    val todayTotal: Int = 0,
    val day: String = ""
)

/** Pure counter logic (no Android classes), so it can be unit-tested. */
object TasbihLogic {
    val TARGETS = listOf(33, 99, 100, 0)

    /** Result of one tap: the new state and whether a round (target) was just completed. */
    data class TapResult(val state: TasbihState, val roundCompleted: Boolean)

    fun tap(s: TasbihState, today: String): TapResult {
        val base = if (s.day == today) s else s.copy(todayTotal = 0, day = today)
        val count = base.count + 1
        val total = base.todayTotal + 1
        return if (base.target > 0 && count >= base.target) {
            TapResult(base.copy(count = 0, rounds = base.rounds + 1, todayTotal = total), true)
        } else {
            TapResult(base.copy(count = count, todayTotal = total), false)
        }
    }

    fun setTarget(s: TasbihState, target: Int): TasbihState = s.copy(target = target, count = 0)

    /** Clears the current count and rounds; today's total is kept. */
    fun reset(s: TasbihState): TasbihState = s.copy(count = 0, rounds = 0)
}
