package com.vagabondstudio.app.graphics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VulkanRuntimeCapabilitiesTest {
    @Test
    fun parsesCompleteNativeSnapshotWithoutClaimingPresentation() {
        val result = VulkanRuntimeCapabilities.fromNativeSnapshot(
            longArrayOf(1L shl 22, 1, 1, 2, 1L shl 22, 1, 1, 0x5143, 0x1234, 2, 1)
        )
        assertNotNull(result)
        assertTrue(result!!.loaderAvailable)
        assertTrue(result.candidateForFurtherSurfaceTesting)
        assertFalse(result.androidPresentationVerified)
        assertTrue(result.diagnosticSummary().contains("unverified"))
    }

    @Test
    fun missingLoaderOrFailedInstanceCannotBeCandidate() {
        val noLoader = VulkanRuntimeCapabilities.fromNativeSnapshot(LongArray(11))
        assertNotNull(noLoader)
        assertFalse(noLoader!!.candidateForFurtherSurfaceTesting)
        val failedInstance = VulkanRuntimeCapabilities.fromNativeSnapshot(
            longArrayOf(1L shl 22, 1, 1, 1, 1L shl 22, 1, 1, 1, 1, 1, 0)
        )
        assertFalse(failedInstance!!.candidateForFurtherSurfaceTesting)
    }

    @Test
    fun missingGraphicsQueueOrSwapchainIsRejected() {
        val noGraphics = VulkanRuntimeCapabilities.fromNativeSnapshot(
            longArrayOf(1L shl 22, 1, 1, 1, 1L shl 22, 0, 1, 1, 1, 1, 1)
        )
        assertFalse(noGraphics!!.candidateForFurtherSurfaceTesting)
        val noSwapchain = VulkanRuntimeCapabilities.fromNativeSnapshot(
            longArrayOf(1L shl 22, 1, 1, 1, 1L shl 22, 1, 0, 1, 1, 1, 1)
        )
        assertFalse(noSwapchain!!.candidateForFurtherSurfaceTesting)
    }

    @Test
    fun missingAndroidSurfaceExtensionsIsRejected() {
        val result = VulkanRuntimeCapabilities.fromNativeSnapshot(
            longArrayOf(1L shl 22, 1, 0, 1, 1L shl 22, 1, 1, 1, 1, 1, 1)
        )
        assertFalse(result!!.candidateForFurtherSurfaceTesting)
    }

    @Test
    fun malformedSnapshotIsIgnored() {
        assertNull(VulkanRuntimeCapabilities.fromNativeSnapshot(null))
        assertNull(VulkanRuntimeCapabilities.fromNativeSnapshot(longArrayOf(1, 2, 3)))
    }
}
