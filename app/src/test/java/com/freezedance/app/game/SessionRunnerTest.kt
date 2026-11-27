package com.freezedance.app.game

import com.freezedance.app.music.Haptics
import com.freezedance.app.music.MusicController
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

private class FakeMusic : MusicController {
    val calls = mutableListOf<String>()
    override fun play() { calls += "play" }
    override fun pause() { calls += "pause" }
    override fun isMusicActive() = calls.lastOrNull() == "play"
}

private object NoHaptics : Haptics {
    override fun freeze() = Unit
    override fun dance() = Unit
    override fun tick() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class SessionRunnerTest {

    private fun TestScope.runner(music: MusicController) =
        SessionRunner(music, NoHaptics, Random(7), now = { testScheduler.currentTime })

    // Fixed 10 s dances and 4 s freezes make the timeline predictable.
    private val fixed = GameConfig(
        preset = Preset.CUSTOM,
        customDance = IntervalRange(10, 10),
        customFreeze = IntervalRange(4, 4),
        countdown = false,
    )

    @Test
    fun alternatesDanceAndFreezeOnSchedule() = runTest {
        val music = FakeMusic()
        val r = runner(music)
        val job = launch { r.run(fixed) }

        runCurrent()
        assertEquals(Phase.Dancing, r.state.value.phase)
        advanceTimeBy(10_001)
        assertEquals(Phase.Frozen, r.state.value.phase)
        advanceTimeBy(4_000)
        assertEquals(Phase.Dancing, r.state.value.phase)
        assertEquals(1, r.state.value.freezesCompleted)
        assertEquals(listOf("play", "pause", "play"), music.calls)

        job.cancel()
        advanceUntilIdle()
        assertEquals("pause", music.calls.last())
    }

    @Test
    fun freezeLimitEndsSessionWithMusicPaused() = runTest {
        val music = FakeMusic()
        val r = runner(music)
        launch { r.run(fixed.copy(limit = SessionLimit.Freezes(2))) }
        advanceUntilIdle()

        assertEquals(Phase.Finished, r.state.value.phase)
        assertEquals(2, r.state.value.freezesCompleted)
        assertEquals("pause", music.calls.last())
        // dance, freeze, dance, freeze -> finished = 28 s
        assertEquals(28_000L, testScheduler.currentTime)
    }

    @Test
    fun minutesLimitEndsOnTime() = runTest {
        val r = runner(FakeMusic())
        launch { r.run(fixed.copy(limit = SessionLimit.Minutes(1))) }
        advanceUntilIdle()

        assertEquals(Phase.Finished, r.state.value.phase)
        // Dances are clamped, so the session ends no later than one freeze past the limit.
        assertTrue(testScheduler.currentTime in 60_000L..64_000L)
    }

    @Test
    fun manualToggleSwitchesImmediately() = runTest {
        val music = FakeMusic()
        val r = runner(music)
        val job = launch { r.run(fixed) }
        runCurrent()

        advanceTimeBy(2_000)
        r.toggle()
        runCurrent()
        assertEquals(Phase.Frozen, r.state.value.phase)
        assertEquals(2_000L, testScheduler.currentTime)

        r.toggle()
        runCurrent()
        assertEquals(Phase.Dancing, r.state.value.phase)
        assertEquals(listOf("play", "pause", "play"), music.calls)
        job.cancel()
    }

    @Test
    fun countdownPausesMusicThenStartsIt() = runTest {
        val music = FakeMusic()
        val r = runner(music)
        val job = launch { r.run(fixed.copy(countdown = true)) }
        runCurrent()

        assertEquals(Phase.Countdown(3), r.state.value.phase)
        assertEquals(listOf("pause"), music.calls)
        advanceTimeBy(3_001)
        assertEquals(Phase.Dancing, r.state.value.phase)
        assertEquals(listOf("pause", "play"), music.calls)
        job.cancel()
    }
}
