package com.vagabondstudio.app.graphics

import org.junit.Assert.*
import org.junit.Test

class VulkanSurfaceCapabilitiesTest {
    private fun snapshot(
        currentWidth: Long = 1080,
        currentHeight: Long = 2400,
        minWidth: Long = 1,
        minHeight: Long = 1,
        maxWidth: Long = 4096,
        maxHeight: Long = 4096,
        usage: Long = 0x7,
        alpha: Long = 0xF
    ) = longArrayOf(1,1,2,1,1,1,1,2,3,2,4,currentWidth,currentHeight,
        minWidth,minHeight,maxWidth,maxHeight,usage,alpha,0,0)

    @Test fun parsesSuccessfulSurfacePresentationCandidate() {
        val result = VulkanSurfaceCapabilities.fromNativeSnapshot(snapshot())
        assertNotNull(result)
        assertTrue(result!!.presentationCandidate)
        assertEquals(VulkanSwapchainPolicy.Extent(1080, 2400), result.currentExtent)
        assertTrue(result.summary().contains("renderer not implemented"))
    }

    @Test fun parsesVariableExtentSentinelAsApplicationSelectedExtent() {
        val result = VulkanSurfaceCapabilities.fromNativeSnapshot(
            snapshot(currentWidth = -1, currentHeight = -1)
        )
        assertNotNull(result)
        assertNull(result!!.currentExtent)
    }

    @Test fun rejectsHalfSentinelAndInvalidExtentBounds() {
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(snapshot(currentWidth = -1)))
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(snapshot(minWidth = 200, maxWidth = 100)))
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(snapshot(minHeight = 0)))
    }

    @Test fun mapsNativeCapabilitiesToPolicyWithoutLosingFixedExtentOrFlags() {
        val caps = VulkanSurfaceCapabilities.fromNativeSnapshot(
            snapshot(usage = 0x5, alpha = 0x9)
        )!!
        val formats = listOf(VulkanSwapchainPolicy.SurfaceFormat(44, 0))
        val modes = setOf(VulkanSwapchainPolicy.PresentMode.FIFO)
        val support = VulkanSurfacePolicyAdapter.toSupport(caps, formats, modes, requiredUsageFlags = 0x1)
        assertNotNull(support)
        assertEquals(VulkanSwapchainPolicy.Extent(1080, 2400), support!!.fixedExtent)
        assertEquals(0x5, support.supportedUsageFlags)
        assertEquals(0x9, support.compositeAlphaFlags)
        assertEquals(formats, support.formats)
    }

    @Test fun adapterLeavesVariableExtentUnsetAndRejectsUnsupportedRequirements() {
        val caps = VulkanSurfaceCapabilities.fromNativeSnapshot(
            snapshot(currentWidth = -1, currentHeight = -1, usage = 0x1)
        )!!
        val modes = setOf(VulkanSwapchainPolicy.PresentMode.FIFO)
        val format = listOf(VulkanSwapchainPolicy.SurfaceFormat(44, 0))
        val support = VulkanSurfacePolicyAdapter.toSupport(caps, format, modes, requiredUsageFlags = 0x1)!!
        assertNull(support.fixedExtent)
        assertNull(VulkanSurfacePolicyAdapter.toSupport(caps, format, modes, requiredUsageFlags = 0x2))
    }

    @Test fun rejectsMissingSurfaceOrPresentQueue() {
        val noSurface = snapshot().also { it[1] = 0 }
        val noPresent = snapshot().also { it[4] = 0; it[20] = -1 }
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(noSurface)!!.presentationCandidate)
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(noPresent)!!.presentationCandidate)
    }

    @Test fun rejectsMissingFormatsAndPresentModes() {
        val noFormats = snapshot().also { it[7] = 0 }
        val noModes = snapshot().also { it[8] = 0 }
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(noFormats)!!.presentationCandidate)
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(noModes)!!.presentationCandidate)
    }

    @Test fun rejectsMissingGraphicsQueueOrSwapchainExtension() {
        val noGraphics = snapshot().also { it[3] = 0; it[19] = -1 }
        val noSwapchain = snapshot().also { it[5] = 0 }
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(noGraphics)!!.presentationCandidate)
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(noSwapchain)!!.presentationCandidate)
    }


    @Test fun retainsDistinctGraphicsAndPresentQueueFamilyIndices() {
        val result = VulkanSurfaceCapabilities.fromNativeSnapshot(
            snapshot().also { it[19] = 3; it[20] = 7 }
        )
        assertNotNull(result)
        assertEquals(3, result!!.graphicsQueueFamilyIndex)
        assertEquals(7, result.presentQueueFamilyIndex)
        assertTrue(result.presentationCandidate)
    }

    @Test fun rejectsQueueFlagsWithoutMatchingFamilyIndices() {
        val missingGraphicsIndex = snapshot().also { it[19] = -1 }
        val missingPresentIndex = snapshot().also { it[20] = -1 }
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(missingGraphicsIndex))
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(missingPresentIndex))
    }

    @Test fun rejectsSurfaceMarkedUnsupportedEvenWhenCountsArePresent() {
        val unsupported = snapshot().also { it[6] = 0 }
        assertFalse(VulkanSurfaceCapabilities.fromNativeSnapshot(unsupported)!!.presentationCandidate)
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
        assertNull(VulkanSurfaceCapabilities.fromNativeSnapshot(snapshot().copyOf(11)))
        val huge = snapshot().also { it[7] = Long.MAX_VALUE }
        assertEquals(Int.MAX_VALUE, VulkanSurfaceCapabilities.fromNativeSnapshot(huge)!!.formatCount)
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
