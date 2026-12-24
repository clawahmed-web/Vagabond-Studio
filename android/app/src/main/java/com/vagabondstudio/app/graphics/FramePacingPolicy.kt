package com.vagabondstudio.app.graphics

/**
 * Vsync phase accumulator for stable fractional frame rates without catch-up bursts.
 *
 * A display mode or quality-profile change starts a fresh phase. Carrying phase
 * from a previous refresh/target pair can otherwise produce an immediate extra
 * render request after a refresh-rate transition.
 */
class FramePacingPolicy {
    private var phase = 0
    private var lastVsyncNanos = Long.MIN_VALUE
    private var lastRefreshRate = 0
    private var lastTargetFramesPerSecond = 0

    fun shouldRequestRender(frameTimeNanos: Long, targetFramesPerSecond: Int, displayRefreshRate: Int): Boolean {
        val now = frameTimeNanos.coerceAtLeast(0L)
        if (lastVsyncNanos != Long.MIN_VALUE && now <= lastVsyncNanos) return false

        val refreshRate = displayRefreshRate.coerceIn(1, 240)
        val target = targetFramesPerSecond.coerceIn(1, refreshRate)
        if (refreshRate != lastRefreshRate || target != lastTargetFramesPerSecond) {
            phase = 0
            lastRefreshRate = refreshRate
            lastTargetFramesPerSecond = target
        }

        lastVsyncNanos = now
        phase += target
        if (phase < refreshRate) return false
        phase -= refreshRate
        return true
    }

    fun reset() {
        phase = 0
        lastVsyncNanos = Long.MIN_VALUE
        lastRefreshRate = 0
        lastTargetFramesPerSecond = 0
    }
}
