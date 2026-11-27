package com.freezedance.app.game

import android.content.Context

/** Remembers the last-used game settings on this device. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): GameConfig = runCatching {
        GameConfig(
            preset = Preset.valueOf(prefs.getString("preset", Preset.MEDIUM.name)!!),
            customDance = IntervalRange(prefs.getInt("danceMin", 8), prefs.getInt("danceMax", 20)),
            customFreeze = IntervalRange(prefs.getInt("freezeMin", 3), prefs.getInt("freezeMax", 8)),
            limit = when (prefs.getString("limitType", "none")) {
                "minutes" -> SessionLimit.Minutes(prefs.getInt("limitValue", 5))
                "freezes" -> SessionLimit.Freezes(prefs.getInt("limitValue", 10))
                else -> SessionLimit.None
            },
            countdown = prefs.getBoolean("countdown", true),
        )
    }.getOrDefault(GameConfig())

    fun save(config: GameConfig) {
        val (type, value) = when (val l = config.limit) {
            SessionLimit.None -> "none" to 0
            is SessionLimit.Minutes -> "minutes" to l.minutes
            is SessionLimit.Freezes -> "freezes" to l.count
        }
        prefs.edit()
            .putString("preset", config.preset.name)
            .putInt("danceMin", config.customDance.minSec)
            .putInt("danceMax", config.customDance.maxSec)
            .putInt("freezeMin", config.customFreeze.minSec)
            .putInt("freezeMax", config.customFreeze.maxSec)
            .putString("limitType", type)
            .putInt("limitValue", value)
            .putBoolean("countdown", config.countdown)
            .apply()
    }
}
