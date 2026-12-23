package com.vagabondstudio.app.graphics

import org.junit.Assert.assertEquals
import org.junit.Test

class RenderTargetSizingTest {
    @Test
    fun appliesRequestedScaleWithoutChangingAspectRatio() {
        assertEquals(RenderTargetDimensions(540, 960), RenderTargetSizing.calculate(1080, 1920, 0.5f, 4096))
    }

    @Test
    fun clampsToMaximumTextureDimensionAndPreservesAspectRatio() {
        assertEquals(RenderTargetDimensions(288, 512), RenderTargetSizing.calculate(1080, 1920, 0.8f, 512))
    }

    @Test
    fun invalidDimensionsAndScaleAreSafelyBounded() {
        assertEquals(RenderTargetDimensions(1, 1), RenderTargetSizing.calculate(0, -20, Float.NaN, 0))
    }

    @Test
    fun fullScaleRetainsSurfaceDimensionsWhenWithinDeviceLimit() {
        assertEquals(RenderTargetDimensions(720, 1280), RenderTargetSizing.calculate(720, 1280, 1f, 4096))
    }
}
