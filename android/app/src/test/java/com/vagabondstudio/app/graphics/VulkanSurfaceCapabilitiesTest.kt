package com.vagabondstudio.app.graphics

import org.junit.Assert.*
import org.junit.Test

class VulkanSurfaceCapabilitiesTest {
    @Test fun parsesSuccessfulSurfacePresentationCandidate() {
        val result = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,2,1,1,1,1,2,3,2,4))
        assertNotNull(result)
        assertTrue(result!!.presentationCandidate)
        assertTrue(result.summary().contains("renderer not implemented"))
    }

    @Test fun rejectsMissingSurfaceOrPresentQueue() {
        val noSurface = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,0,1,1,1,1,0,0,0,0,0))
        assertFalse(noSurface!!.presentationCandidate)
        val noPresent = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,1,0,1,0,2,2,2,3))
        assertFalse(noPresent!!.presentationCandidate)
    }

    @Test fun rejectsMissingFormatsAndPresentModes() {
        val noFormats = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,1,1,1,1,0,2,2,3))
        assertFalse(noFormats!!.presentationCandidate)
        val noModes = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,1,1,1,1,2,0,2,3))
        assertFalse(noModes!!.presentationCandidate)
    }

    @Test fun rejectsMissingGraphicsQueueOrSwapchainExtension() {
        val noGraphics = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,0,1,1,1,2,2,2,3))
        assertFalse(noGraphics!!.presentationCandidate)
        val noSwapchain = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,1,1,0,1,2,2,2,3))
        assertFalse(noSwapchain!!.presentationCandidate)
    }

    @Test fun rejectsSurfaceMarkedUnsupportedEvenWhenCountsArePresent() {
        val unsupported = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,1,1,1,0,2,2,2,3))
        assertFalse(unsupported!!.presentationCandidate)
    }

    @Test fun detachInvalidatesAllOutstandingGenerations() {
        val lifecycle = VulkanSurfaceLifecycle()
        val generation = lifecycle.onCreated()
        assertTrue(lifecycle.beginProbe(generation))
        lifecycle.detach()
        assertFalse(lifecycle.isProbeActive(generation))
        assertFalse(lifecycle.completeProbe(generation))
        assertFalse(lifecycle.isResultCurrent(generation))
        assertEquals(VulkanSurfaceLifecycle.State.DETACHED, lifecycle.state)
    }

    @Test fun malformedSnapshotsAreIgnoredAndCountsAreBounded() {
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(null))
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,2)))
        val huge = VulkanSurfaceCapabilities.fromNativeSnapshot(longArrayOf(1,1,1,1,1,1,1,Long.MAX_VALUE,0,0,0))
        assertEquals(Int.MAX_VALUE, huge!!.formatCount)
    }

    @Test fun staleProbeCannotCompleteAfterSurfaceIsDestroyedOrRecreated() {
        val lifecycle = VulkanSurfaceLifecycle()
        val first = lifecycle.onCreated()
        assertTrue(lifecycle.beginProbe(first))
        lifecycle.onDestroyed()
        assertFalse(lifecycle.completeProbe(first))
        val second = lifecycle.onCreated()
        assertTrue(second > first)
        assertFalse(lifecycle.beginProbe(first))
        assertTrue(lifecycle.beginProbe(second))
        assertTrue(lifecycle.completeProbe(second))
    }

    @Test fun destroyedSurfaceInvalidatesPendingAndCompletedResults() {
        val lifecycle = VulkanSurfaceLifecycle()
        val pending = lifecycle.onCreated()
        assertTrue(lifecycle.beginProbe(pending))
        assertTrue(lifecycle.isProbeActive(pending))
        lifecycle.onDestroyed()
        assertFalse(lifecycle.isProbeActive(pending))
        assertFalse(lifecycle.completeProbe(pending))

        val recreated = lifecycle.onCreated()
        assertTrue(lifecycle.beginProbe(recreated))
        assertTrue(lifecycle.completeProbe(recreated))
        assertTrue(lifecycle.isResultCurrent(recreated))
        lifecycle.onDestroyed()
        assertFalse(lifecycle.isResultCurrent(recreated))
    }

    @Test fun onlyOneProbeCanStartPerSurfaceGeneration() {
        val lifecycle = VulkanSurfaceLifecycle()
        val generation = lifecycle.onCreated()
        assertTrue(lifecycle.beginProbe(generation))
        assertFalse(lifecycle.beginProbe(generation))
        assertTrue(lifecycle.completeProbe(generation))
        assertFalse(lifecycle.completeProbe(generation))
    }
}
