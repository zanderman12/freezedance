package com.freezedance.app.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameRulesTest {
    @Test
    fun pickedDurationsStayInsideRange() {
        val range = IntervalRange(3, 8)
        val random = Random(42)
        repeat(10_000) {
            val ms = GameRules.pickDurationMs(range, random)
            assertTrue("$ms out of range", ms in 3_000L..8_000L)
        }
    }

    @Test
    fun fixedRangeAlwaysGivesSameDuration() {
        assertEquals(5_000L, GameRules.pickDurationMs(IntervalRange(5, 5), Random(1)))
    }

    @Test
    fun limitNoneNeverEnds() {
        assertFalse(GameRules.isOver(SessionLimit.None, Long.MAX_VALUE / 2, 1_000))
    }

    @Test
    fun minutesLimitEndsAtTime() {
        val limit = SessionLimit.Minutes(2)
        assertFalse(GameRules.isOver(limit, 119_999, 0))
        assertTrue(GameRules.isOver(limit, 120_000, 0))
    }

    @Test
    fun freezesLimitEndsAfterCount() {
        val limit = SessionLimit.Freezes(3)
        assertFalse(GameRules.isOver(limit, 0, 2))
        assertTrue(GameRules.isOver(limit, 0, 3))
    }

    @Test
    fun danceIsClampedToRemainingTime() {
        val limit = SessionLimit.Minutes(1)
        assertEquals(10_000L, GameRules.clampToLimit(limit, 50_000, 20_000))
        assertEquals(20_000L, GameRules.clampToLimit(limit, 10_000, 20_000))
        assertEquals(1L, GameRules.clampToLimit(limit, 70_000, 20_000))
        assertEquals(20_000L, GameRules.clampToLimit(SessionLimit.Freezes(3), 999_999, 20_000))
    }

    @Test
    fun customPresetUsesCustomRanges() {
        val config = GameConfig(preset = Preset.CUSTOM, customDance = IntervalRange(2, 4), customFreeze = IntervalRange(1, 2))
        assertEquals(IntervalRange(2, 4), config.dance)
        assertEquals(IntervalRange(1, 2), config.freeze)
        assertEquals(Preset.HARD.dance, config.copy(preset = Preset.HARD).dance)
    }
}
