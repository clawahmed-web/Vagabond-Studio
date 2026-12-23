package com.vagabondstudio.app.quality

import org.junit.Assert.assertEquals
import org.junit.Test

class QualityManagerTest {
    @Test
    fun automaticModeUsesConservativeTierBaseline() {
        val result = QualityManager.recommend(
            QualityRequest.Automatic,
            RuntimeSnapshot(GraphicsTier.ENTRY, 900, null, ThermalPressure.NONE)
        )
        assertEquals(QualityProfile.LOW, result)
    }

    @Test
    fun manualSelectionIsRespectedWhenHeadroomIsHealthy() {
        val result = QualityManager.recommend(
            QualityRequest.Manual(QualityProfile.HIGH),
            RuntimeSnapshot(GraphicsTier.ENTRY, 2_000, 24.0, ThermalPressure.NONE)
        )
        assertEquals(QualityProfile.HIGH, result)
    }

    @Test
    fun severeThermalPressureCapsQuality() {
        val result = QualityManager.recommend(
            QualityRequest.Manual(QualityProfile.ULTRA),
            RuntimeSnapshot(GraphicsTier.HIGH, 3_000, 16.0, ThermalPressure.SEVERE)
        )
        assertEquals(QualityProfile.LOW, result)
    }

    @Test
    fun sustainedSlowFramesReduceQuality() {
        val result = QualityManager.recommend(
            QualityRequest.Manual(QualityProfile.HIGH),
            RuntimeSnapshot(GraphicsTier.HIGH, 2_000, 48.0, ThermalPressure.NONE)
        )
        assertEquals(QualityProfile.BALANCED, result)
    }

    @Test
    fun invalidNegativeFrameTimeDoesNotTriggerQualityUpgrade() {
        val result = QualityManager.recommend(
            QualityRequest.Manual(QualityProfile.HIGH),
            RuntimeSnapshot(GraphicsTier.HIGH, 2_000, -1.0, ThermalPressure.NONE)
        )
        assertEquals(QualityProfile.HIGH, result)
    }

    @Test
    fun lowMemoryCapsQuality() {
        val result = QualityManager.recommend(
            QualityRequest.Manual(QualityProfile.ULTRA),
            RuntimeSnapshot(GraphicsTier.HIGH, 300, 16.0, ThermalPressure.NONE)
        )
        assertEquals(QualityProfile.LOW, result)
    }
}
