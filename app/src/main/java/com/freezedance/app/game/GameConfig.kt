package com.freezedance.app.game

/** An inclusive range of whole seconds, e.g. "dance for 8 to 20 seconds". */
data class IntervalRange(val minSec: Int, val maxSec: Int) {
    init {
        require(minSec >= 1) { "minSec must be at least 1" }
        require(maxSec >= minSec) { "maxSec must be >= minSec" }
    }

    override fun toString() = if (minSec == maxSec) "${minSec}s" else "$minSec–${maxSec}s"
}

enum class Preset(val label: String, val dance: IntervalRange?, val freeze: IntervalRange?) {
    EASY("Easy", IntervalRange(15, 30), IntervalRange(3, 6)),
    MEDIUM("Medium", IntervalRange(8, 20), IntervalRange(3, 8)),
    HARD("Hard", IntervalRange(4, 12), IntervalRange(2, 10)),
    CUSTOM("Custom", null, null),
}

/** When a session ends on its own. */
sealed interface SessionLimit {
    data object None : SessionLimit
    data class Minutes(val minutes: Int) : SessionLimit
    data class Freezes(val count: Int) : SessionLimit
}

data class GameConfig(
    val preset: Preset = Preset.MEDIUM,
    /** Used only when [preset] is [Preset.CUSTOM]. */
    val customDance: IntervalRange = IntervalRange(8, 20),
    /** Used only when [preset] is [Preset.CUSTOM]. */
    val customFreeze: IntervalRange = IntervalRange(3, 8),
    val limit: SessionLimit = SessionLimit.None,
    val countdown: Boolean = true,
) {
    val dance: IntervalRange get() = preset.dance ?: customDance
    val freeze: IntervalRange get() = preset.freeze ?: customFreeze
}
