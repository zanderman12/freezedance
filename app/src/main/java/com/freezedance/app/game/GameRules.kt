package com.freezedance.app.game

import kotlin.random.Random

/** Pure timing rules, kept free of Android so they are easy to unit test. */
object GameRules {

    /** A random duration in milliseconds inside [range], inclusive at both ends. */
    fun pickDurationMs(range: IntervalRange, random: Random): Long =
        random.nextLong(range.minSec * 1000L, range.maxSec * 1000L + 1)

    /** Whether the session should end, checked each time a dance or freeze finishes. */
    fun isOver(limit: SessionLimit, elapsedMs: Long, freezesCompleted: Int): Boolean = when (limit) {
        SessionLimit.None -> false
        is SessionLimit.Minutes -> elapsedMs >= limit.minutes * 60_000L
        is SessionLimit.Freezes -> freezesCompleted >= limit.count
    }

    /** Shortens a dance so a timed session ends close to on time. Never returns less than 1 ms. */
    fun clampToLimit(limit: SessionLimit, elapsedMs: Long, durationMs: Long): Long {
        if (limit !is SessionLimit.Minutes) return durationMs
        val remaining = limit.minutes * 60_000L - elapsedMs
        return durationMs.coerceAtMost(remaining).coerceAtLeast(1)
    }
}
