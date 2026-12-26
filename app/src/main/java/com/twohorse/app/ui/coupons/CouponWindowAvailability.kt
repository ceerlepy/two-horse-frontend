package com.twohorse.app.ui.coupons

import com.twohorse.app.domain.model.CouponWindow

/*
 * A TJK altılı/beşli can no longer be played once its first leg has
 * started, so the coupon screen stops offering that window (the 1st
 * beşli at 19:00 once its first race is off, for example). A window
 * whose first-leg time is unknown stays offered.
 */
data class CouponWindowKey(
    val pool: String,
    val number: Int
)

/*
 * The windows still open at [nowMillis], or null when the backend sent
 * no windows (older backend, foreign or tomorrow's card): then every
 * window is offered, as before.
 */
fun openCouponWindows(
    windows: List<CouponWindow>,
    firstLegStartMillis: (raceNumber: Int) -> Long?,
    nowMillis: Long
): Set<CouponWindowKey>? {
    if (windows.isEmpty()) return null

    return windows
        .filter { window ->
            val start = firstLegStartMillis(window.startRace)
            start == null || nowMillis < start
        }
        .map { CouponWindowKey(it.pool, it.number) }
        .toSet()
}
