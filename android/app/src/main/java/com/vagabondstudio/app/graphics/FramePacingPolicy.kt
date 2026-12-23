package com.vagabondstudio.app.graphics

/** Vsync phase accumulator for stable fractional frame rates without catch-up bursts. */
class FramePacingPolicy {
    private var phase = 0
    private var lastVsyncNanos = Long.MIN_VALUE

    fun shouldRequestRender(frameTimeNanos: Long, targetFramesPerSecond: Int, displayRefreshRate: Int): Boolean {
        val now = frameTimeNanos.coerceAtLeast(0L)
        if (lastVsyncNanos != Long.MIN_VALUE && now <= lastVsyncNanos) return false
        lastVsyncNanos = now
        val refreshRate = displayRefreshRate.coerceIn(1, 240)
        val target = targetFramesPerSecond.coerceIn(1, refreshRate)
        phase += target
        if (phase < refreshRate) return false
        phase -= refreshRate
        return true
    }

    fun reset() {
        phase = 0
        lastVsyncNanos = Long.MIN_VALUE
    }
}
