package com.vagabondstudio.app.graphics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RendererBackendSelectorTest {
    @Test
    fun automaticSelectsOnlyImplementedGlesBackend() {
        val result = RendererBackendSelector.select(capabilities(2, 0))
        assertEquals(ActiveRendererBackend.OPENGL_ES_2, result.backend)
        assertTrue(result.explanation.contains("implemented"))
    }

    @Test
    fun explicitVulkanRequestFallsBackInsteadOfPretendingVulkanExists() {
        val result = RendererBackendSelector.select(
            capabilities(3, 2),
            RendererPreference.VULKAN
        )
        assertEquals(ActiveRendererBackend.OPENGL_ES_2, result.backend)
        assertTrue(result.explanation.contains("not implemented"))
        assertTrue(result.explanation.contains("falling back"))
    }

    @Test
    fun missingOrIncompatibleContextHasNoActiveBackend() {
        assertEquals(
            ActiveRendererBackend.NONE,
            RendererBackendSelector.select(null).backend
        )
        assertEquals(
            ActiveRendererBackend.NONE,
            RendererBackendSelector.select(capabilities(1, 1)).backend
        )
    }

    private fun capabilities(major: Int, minor: Int) = GlRuntimeCapabilities(
        majorVersion = major,
        minorVersion = minor,
        vendor = "Test Vendor",
        renderer = "Test GPU",
        shadingLanguage = "GLSL ES",
        maxTextureSize = 4096,
        maxVertexAttributes = 16,
        maxVaryingVectors = 8,
        maxFragmentUniformVectors = 16,
        maxCombinedTextureUnits = 8,
        extensionCount = 12
    )
}
