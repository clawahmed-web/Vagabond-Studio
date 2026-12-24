package com.vagabondstudio.app.quality

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.vagabondstudio.app.graphics.GlRuntimeCapabilities

/**
 * Reads device-local runtime signals. No network calls, device identifiers or persistent tracking.
 * This class must be called from the main thread; GL frame samples arrive through a main-thread callback.
 */
class AndroidRuntimeTelemetry(context: Context) {
    private val appContext = context.applicationContext
    private val activityManager =
        appContext.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val powerManager =
        appContext.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun snapshot(
        capabilities: GlRuntimeCapabilities?,
        averageFrameTimeMs: Double?
    ): RuntimeSnapshot {
        val memory = ActivityManager.MemoryInfo()
        val availableMemoryMb = runCatching {
            activityManager.getMemoryInfo(memory)
            (memory.availMem / (1024L * 1024L)).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }.getOrDefault(0)

        val graphicsTier = classifyGraphicsTier(
            memoryClassMb = activityManager.memoryClass,
            maxTextureSize = capabilities?.maxTextureSize ?: 0,
            supportsGles30 = capabilities?.supportsGles30 == true
        )

        return RuntimeSnapshot(
            graphicsTier = graphicsTier,
            availableMemoryMb = availableMemoryMb,
            averageFrameTimeMs = averageFrameTimeMs?.takeIf { it.isFinite() && it > 0.0 },
            thermalPressure = readThermalPressure()
        )
    }

    private fun readThermalPressure(): ThermalPressure {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return ThermalPressure.UNKNOWN
        return runCatching {
            when (powerManager.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_LIGHT -> ThermalPressure.LIGHT
                PowerManager.THERMAL_STATUS_MODERATE -> ThermalPressure.MODERATE
                PowerManager.THERMAL_STATUS_SEVERE,
                PowerManager.THERMAL_STATUS_CRITICAL,
                PowerManager.THERMAL_STATUS_EMERGENCY,
                PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalPressure.SEVERE
                else -> ThermalPressure.NONE
            }
        }.getOrDefault(ThermalPressure.UNKNOWN)
    }
}

internal fun classifyGraphicsTier(
    memoryClassMb: Int,
    maxTextureSize: Int,
    supportsGles30: Boolean
): GraphicsTier = when {
    memoryClassMb >= 256 && maxTextureSize >= 8192 && supportsGles30 -> GraphicsTier.HIGH
    memoryClassMb >= 128 && maxTextureSize >= 4096 -> GraphicsTier.MID
    else -> GraphicsTier.ENTRY
}

/** Bounded rolling frame-time window. All values are milliseconds. */
class FrameTimeWindow(private val capacity: Int = 60) {
    init { require(capacity in 1..600) }

    private val samples = ArrayDeque<Double>(capacity)

    fun addFrameDurationNanos(durationNanos: Long): Double? {
        if (durationNanos <= 0L) return averageFrameTimeMs()
        val millis = durationNanos / 1_000_000.0
        if (!millis.isFinite() || millis <= 0.0 || millis > 1_000.0) return averageFrameTimeMs()
        if (samples.size == capacity) samples.removeFirst()
        samples.addLast(millis)
        return averageFrameTimeMs()
    }

    fun averageFrameTimeMs(): Double? =
        if (samples.isEmpty()) null else samples.average()

    fun sampleCount(): Int = samples.size
}
