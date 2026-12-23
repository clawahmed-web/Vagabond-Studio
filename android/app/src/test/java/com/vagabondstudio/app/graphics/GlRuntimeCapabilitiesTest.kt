package com.vagabondstudio.app.graphics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlRuntimeCapabilitiesTest {
    @Test
    fun parsesOpenGlEsVersions() {
        assertEquals(2 to 0, GlRuntimeCapabilities.parseVersion("OpenGL ES 2.0"))
        assertEquals(3 to 2, GlRuntimeCapabilities.parseVersion("OpenGL ES 3.2 V@145.0"))
        assertEquals(1 to 1, GlRuntimeCapabilities.parseVersion("OpenGL ES-CM 1.1"))
    }

    @Test
    fun rejectsMissingOrMalformedVersions() {
        assertNull(GlRuntimeCapabilities.parseVersion(null))
        assertNull(GlRuntimeCapabilities.parseVersion("OpenGL 4.6"))
        assertNull(GlRuntimeCapabilities.parseVersion("OpenGL ES unknown"))
        assertNull(GlRuntimeCapabilities.parseVersion("OpenGL ES 0.0"))
    }

    @Test
    fun capabilityFlagsReflectReportedVersionOnly() {
        val es2 = capabilities(2, 0)
        assertTrue(es2.supportsGles20)
        assertFalse(es2.supportsGles30)

        val es31 = capabilities(3, 1)
        assertTrue(es31.supportsGles20)
        assertTrue(es31.supportsGles30)
    }

    @Test
    fun diagnosticSummaryUsesObservedRendererAndLimits() {
        val summary = capabilities(3, 0).diagnosticSummary()
        assertTrue(summary.contains("OpenGL ES 3.0"))
        assertTrue(summary.contains("Test GPU"))
        assertTrue(summary.contains("max texture 4096"))
    }

    private fun capabilities(major: Int, minor: Int) = GlRuntimeCapabilities(
        majorVersion = major,
        minorVersion = minor,
        vendor = "Test Vendor",
        renderer = "Test GPU",
        shadingLanguage = "OpenGL ES GLSL ES",
        maxTextureSize = 4096,
        maxVertexAttributes = 16,
        maxVaryingVectors = 8,
        maxFragmentUniformVectors = 16,
        maxCombinedTextureUnits = 8,
        extensionCount = 12
    )
}
