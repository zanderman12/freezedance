package com.freezedance.app.music

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent

interface MusicController {
    fun play()
    fun pause()
    /** True when any app is currently playing audio. */
    fun isMusicActive(): Boolean
}

/**
 * Controls whichever app last played media (Spotify, YouTube Music, ...) by sending the same
 * play/pause key events a Bluetooth headset button sends. Needs no permissions or Spotify login.
 * Explicit PLAY and PAUSE codes are used instead of PLAY_PAUSE so repeated calls never invert state.
 */
class MediaKeyMusicController(context: Context) : MusicController {
    private val audio = context.getSystemService(AudioManager::class.java)

    override fun play() = send(KeyEvent.KEYCODE_MEDIA_PLAY)
    override fun pause() = send(KeyEvent.KEYCODE_MEDIA_PAUSE)
    override fun isMusicActive(): Boolean = audio.isMusicActive

    private fun send(keyCode: Int) {
        val time = SystemClock.uptimeMillis()
        audio.dispatchMediaKeyEvent(KeyEvent(time, time, KeyEvent.ACTION_DOWN, keyCode, 0))
        audio.dispatchMediaKeyEvent(KeyEvent(time, time, KeyEvent.ACTION_UP, keyCode, 0))
    }
}
