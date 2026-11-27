package com.freezedance.app.game

import com.freezedance.app.music.Haptics
import com.freezedance.app.music.MusicController
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.random.Random

sealed interface Phase {
    data object Idle : Phase
    data class Countdown(val secondsLeft: Int) : Phase
    data object Dancing : Phase
    data object Frozen : Phase
    data object Finished : Phase
}

data class SessionState(val phase: Phase = Phase.Idle, val freezesCompleted: Int = 0)

/**
 * Runs one freeze dance session: alternates random dance and freeze intervals,
 * pausing and resuming the music. A call to [toggle] ends the current interval early
 * (the manual "Freeze now" / "Dance now" button).
 */
class SessionRunner(
    private val music: MusicController,
    private val haptics: Haptics,
    private val random: Random = Random.Default,
    private val now: () -> Long,
) {
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private val overrides = Channel<Unit>(Channel.CONFLATED)

    fun toggle() {
        val phase = _state.value.phase
        if (phase == Phase.Dancing || phase == Phase.Frozen) overrides.trySend(Unit)
    }

    fun reset() {
        _state.value = SessionState()
    }

    /** Suspends until the session finishes. Cancelling it stops the session and pauses the music. */
    suspend fun run(config: GameConfig) {
        try {
            if (config.countdown) {
                music.pause()
                for (n in 3 downTo 1) {
                    _state.value = SessionState(Phase.Countdown(n))
                    haptics.tick()
                    delay(1000)
                }
            }
            while (overrides.tryReceive().isSuccess) Unit // drop taps made during the countdown

            val start = now()
            var freezes = 0
            var dancing = true
            music.play()
            haptics.dance()

            while (true) {
                _state.value = SessionState(if (dancing) Phase.Dancing else Phase.Frozen, freezes)
                val duration = if (dancing) {
                    GameRules.clampToLimit(
                        config.limit,
                        now() - start,
                        GameRules.pickDurationMs(config.dance, random),
                    )
                } else {
                    GameRules.pickDurationMs(config.freeze, random)
                }
                withTimeoutOrNull(duration) { overrides.receive() }

                if (!dancing) freezes++
                if (GameRules.isOver(config.limit, now() - start, freezes)) break

                dancing = !dancing
                if (dancing) {
                    music.play()
                    haptics.dance()
                } else {
                    music.pause()
                    haptics.freeze()
                }
            }
            music.pause()
            haptics.freeze()
            _state.value = SessionState(Phase.Finished, freezes)
        } finally {
            if (_state.value.phase != Phase.Finished) music.pause()
        }
    }
}
