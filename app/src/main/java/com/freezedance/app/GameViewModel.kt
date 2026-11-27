package com.freezedance.app

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.freezedance.app.game.GameConfig
import com.freezedance.app.game.Phase
import com.freezedance.app.game.SessionRunner
import com.freezedance.app.game.SessionState
import com.freezedance.app.game.SettingsStore
import com.freezedance.app.music.MediaKeyMusicController
import com.freezedance.app.music.VibratorHaptics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GameViewModel(app: Application) : AndroidViewModel(app) {
    val music = MediaKeyMusicController(app)
    private val settings = SettingsStore(app)
    private val runner = SessionRunner(
        music = music,
        haptics = VibratorHaptics(app),
        now = { SystemClock.elapsedRealtime() },
    )

    val session: StateFlow<SessionState> = runner.state

    var config by mutableStateOf(settings.load())
        private set

    /** Shown when the app pressed "play" but no audio started (music app closed, nothing queued). */
    var musicNotDetected by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun updateConfig(newConfig: GameConfig) {
        config = newConfig
        settings.save(newConfig)
    }

    fun start() {
        job?.cancel()
        musicNotDetected = false
        job = viewModelScope.launch {
            launch {
                session.first { it.phase == Phase.Dancing }
                delay(1500)
                if (session.value.phase == Phase.Dancing && !music.isMusicActive()) musicNotDetected = true
            }
            runner.run(config)
        }
    }

    fun toggle() {
        runner.toggle()
        musicNotDetected = false
    }

    fun stop() {
        job?.cancel()
        job = null
        runner.reset()
        musicNotDetected = false
    }
}
