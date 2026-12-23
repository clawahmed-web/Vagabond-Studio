package com.vagabondstudio.app.quality

import org.junit.Assert.assertEquals
import org.junit.Test

class QualityHysteresisTest {
    @Test
    fun downshiftRequiresTwoConsecutiveSamples() {
        val controller = QualityHysteresis(QualityProfile.HIGH)
        assertEquals(QualityProfile.HIGH, controller.update(QualityProfile.BALANCED))
        assertEquals(QualityProfile.BALANCED, controller.update(QualityProfile.BALANCED))
    }

    @Test
    fun upgradeRequiresThreeConsecutiveSamples() {
        val controller = QualityHysteresis(QualityProfile.LOW)
        assertEquals(QualityProfile.LOW, controller.update(QualityProfile.BALANCED))
        assertEquals(QualityProfile.LOW, controller.update(QualityProfile.BALANCED))
        assertEquals(QualityProfile.BALANCED, controller.update(QualityProfile.BALANCED))
    }

    @Test
    fun noisyCandidateResetsPendingConfirmation() {
        val controller = QualityHysteresis(QualityProfile.HIGH)
        assertEquals(QualityProfile.HIGH, controller.update(QualityProfile.BALANCED))
        assertEquals(QualityProfile.HIGH, controller.update(QualityProfile.HIGH))
        assertEquals(QualityProfile.HIGH, controller.update(QualityProfile.BALANCED))
    }

    @Test
    fun emergencyProtectionBypassesHysteresis() {
        val controller = QualityHysteresis(QualityProfile.ULTRA)
        assertEquals(QualityProfile.LOW, controller.update(QualityProfile.LOW, emergency = true))
    }

    @Test
    fun manualForceImmediatelyChangesCurrentProfile() {
        val controller = QualityHysteresis(QualityProfile.LOW)
        assertEquals(QualityProfile.ULTRA, controller.force(QualityProfile.ULTRA))
        assertEquals(QualityProfile.ULTRA, controller.update(QualityProfile.ULTRA))
    }
}
