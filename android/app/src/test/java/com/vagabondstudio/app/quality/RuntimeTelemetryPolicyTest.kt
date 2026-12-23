package com.vagabondstudio.app.quality

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RuntimeTelemetryPolicyTest {
    @Test
    fun classifiesConservativeAndCapableGraphicsTiers() {
        assertEquals(GraphicsTier.ENTRY, classifyGraphicsTier(96, 2048, false))
        assertEquals(GraphicsTier.MID, classifyGraphicsTier(192, 4096, false))
        assertEquals(GraphicsTier.HIGH, classifyGraphicsTier(512, 16384, true))
        assertEquals(GraphicsTier.ENTRY, classifyGraphicsTier(512, 16384, false))
    }

    @Test
    fun frameWindowAveragesAndRemainsBounded() {
        val window = FrameTimeWindow(capacity = 2)
        assertNull(window.averageFrameTimeMs())
        assertEquals(16.0, window.addFrameDurationNanos(16_000_000L)!!, 0.001)
        assertEquals(20.0, window.addFrameDurationNanos(24_000_000L)!!, 0.001)
        assertEquals(24.0, window.addFrameDurationNanos(24_000_000L)!!, 0.001)
        assertEquals(2, window.sampleCount())
    }

    @Test
    fun invalidFrameDurationsDoNotPolluteTheWindow() {
        val window = FrameTimeWindow()
        assertNull(window.addFrameDurationNanos(-1L))
        assertNull(window.addFrameDurationNanos(0L))
        assertNull(window.addFrameDurationNanos(2_000_000_000L))
        assertEquals(0, window.sampleCount())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnboundedOrEmptyCapacity() {
        FrameTimeWindow(0)
    }
}
