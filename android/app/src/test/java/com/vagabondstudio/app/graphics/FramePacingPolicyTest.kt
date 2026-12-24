package com.vagabondstudio.app.graphics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FramePacingPolicyTest {
    @Test
    fun thirtyFpsRequestsEveryOtherSixtyHzVsync() {
        val policy = FramePacingPolicy()
        val results = (0..5).map { policy.shouldRequestRender(it * 16_666_667L, 30, 60) }
        assertEquals(listOf(false, true, false, true, false, true), results)
    }

    @Test
    fun fortyFiveFpsUsesThreeOfFourSixtyHzVsyncs() {
        val policy = FramePacingPolicy()
        val results = (0..7).map { policy.shouldRequestRender(it * 16_666_667L, 45, 60) }
        assertEquals(listOf(false, true, true, true, false, true, true, true), results)
    }

    @Test
    fun sixtyFpsRequestsEverySixtyHzVsync() {
        val policy = FramePacingPolicy()
        repeat(5) { index -> assertTrue(policy.shouldRequestRender(index * 16_666_667L, 60, 60)) }
    }

    @Test
    fun fasterDisplaysCanScheduleMoreFramesAndDuplicateTimestampsAreIgnored() {
        val policy = FramePacingPolicy()
        assertFalse(policy.shouldRequestRender(1L, 45, 90))
        assertFalse(policy.shouldRequestRender(1L, 45, 90))
        assertTrue(policy.shouldRequestRender(2L, 45, 90))
    }

    @Test
    fun resetRestartsTheVsyncPhase() {
        val policy = FramePacingPolicy()
        assertFalse(policy.shouldRequestRender(1L, 30, 60))
        policy.reset()
        assertFalse(policy.shouldRequestRender(2L, 30, 60))
    }
    @Test
    fun refreshRateChangeStartsANewVsyncPhase() {
        val policy = FramePacingPolicy()
        assertFalse(policy.shouldRequestRender(1L, 45, 60))
        // A carried 60 Hz phase would incorrectly request immediately here.
        assertFalse(policy.shouldRequestRender(2L, 45, 90))
        assertTrue(policy.shouldRequestRender(3L, 45, 90))
    }

    @Test
    fun targetFrameRateChangeStartsANewVsyncPhase() {
        val policy = FramePacingPolicy()
        assertFalse(policy.shouldRequestRender(1L, 45, 60))
        // Switching profiles must not inherit the previous target's remainder.
        assertFalse(policy.shouldRequestRender(2L, 30, 60))
        assertTrue(policy.shouldRequestRender(3L, 30, 60))
    }

    @Test
    fun resetClearsRefreshAndTargetConfiguration() {
        val policy = FramePacingPolicy()
        assertFalse(policy.shouldRequestRender(1L, 45, 90))
        policy.reset()
        assertFalse(policy.shouldRequestRender(2L, 45, 90))
        assertTrue(policy.shouldRequestRender(3L, 45, 90))
    }

}
