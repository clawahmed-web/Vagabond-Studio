package com.vagabondstudio.app.graphics

import org.junit.Assert.*
import org.junit.Test

class VulkanSwapchainPolicyTest {
    private val preferred = VulkanSwapchainPolicy.SurfaceFormat(44, 0)
    private val fallback = VulkanSwapchainPolicy.SurfaceFormat(50, 0)

    private fun support(
        maxImages: Int = 4,
        modes: Set<VulkanSwapchainPolicy.PresentMode> = setOf(
            VulkanSwapchainPolicy.PresentMode.FIFO,
            VulkanSwapchainPolicy.PresentMode.MAILBOX
        ),
        usage: Int = 0x7,
        requiredUsage: Int = 0x3
    ) = VulkanSwapchainPolicy.Support(
        minImageCount = 2,
        maxImageCount = maxImages,
        minWidth = 64,
        maxWidth = 1920,
        minHeight = 64,
        maxHeight = 1080,
        formats = listOf(fallback, preferred),
        presentModes = modes,
        supportedUsageFlags = usage,
        requiredUsageFlags = requiredUsage,
        compositeAlphaFlags = 0x5
    )

    @Test fun prefersRequestedFormatMailboxAndOpaqueAlpha() {
        val plan = VulkanSwapchainPolicy.choose(support(), 1280, 720, listOf(preferred))!!
        assertEquals(preferred, plan.format)
        assertEquals(VulkanSwapchainPolicy.PresentMode.MAILBOX, plan.presentMode)
        assertEquals(0x1, plan.compositeAlphaFlag)
        assertEquals(3, plan.imageCount)
    }

    @Test fun fallsBackToFirstFormatAndFifoWhenMailboxIsUnavailable() {
        val plan = VulkanSwapchainPolicy.choose(
            support(modes = setOf(VulkanSwapchainPolicy.PresentMode.FIFO)),
            800, 600, listOf(VulkanSwapchainPolicy.SurfaceFormat(99, 0))
        )!!
        assertEquals(fallback, plan.format)
        assertEquals(VulkanSwapchainPolicy.PresentMode.FIFO, plan.presentMode)
    }

    @Test fun clampsExtentAndHonorsFiniteMaximumImageCount() {
        val plan = VulkanSwapchainPolicy.choose(support(maxImages = 2), 4000, 20, emptyList())!!
        assertEquals(2, plan.imageCount)
        assertEquals(1920, plan.width)
        assertEquals(64, plan.height)
    }

    @Test fun zeroMaximumImageCountMeansNoAdvertisedUpperBound() {
        val plan = VulkanSwapchainPolicy.choose(support(maxImages = 0), 640, 480, emptyList())!!
        assertEquals(3, plan.imageCount)
    }

    @Test fun capsImageCountAtMinimumWhenMaximumEqualsMinimum() {
        val exact = support().copy(minImageCount = 3, maxImageCount = 3)
        val plan = VulkanSwapchainPolicy.choose(exact, 640, 480, emptyList())!!
        assertEquals(3, plan.imageCount)
    }

    @Test fun prefersExactFormatAndColorSpacePair() {
        val sameFormatDifferentColorSpace = VulkanSwapchainPolicy.SurfaceFormat(44, 1)
        val exactPair = VulkanSwapchainPolicy.SurfaceFormat(44, 2)
        val capabilities = support().copy(formats = listOf(sameFormatDifferentColorSpace, exactPair))
        val plan = VulkanSwapchainPolicy.choose(capabilities, 640, 480, listOf(exactPair))!!
        assertEquals(exactPair, plan.format)
    }

    @Test fun rejectsMissingRequiredUsageAndAcceptsMailboxOnlySupport() {
        assertNull(VulkanSwapchainPolicy.choose(support(usage = 0x1), 640, 480, emptyList()))
        val mailboxOnly = VulkanSwapchainPolicy.choose(
            support(modes = setOf(VulkanSwapchainPolicy.PresentMode.MAILBOX)),
            640, 480, emptyList()
        )
        assertNotNull(mailboxOnly)
        assertEquals(VulkanSwapchainPolicy.PresentMode.MAILBOX, mailboxOnly?.presentMode)
    }

    @Test fun rejectsNoSupportedPresentMode() {
        assertNull(VulkanSwapchainPolicy.choose(support(modes = emptySet()), 640, 480, emptyList()))
        assertNull(VulkanSwapchainPolicy.choose(
            support(modes = setOf(VulkanSwapchainPolicy.PresentMode.IMMEDIATE)),
            640, 480, emptyList()
        ))
    }

    @Test fun rejectsInvalidCountsExtentsAndEmptyFormats() {
        assertNull(VulkanSwapchainPolicy.choose(support(maxImages = 1), 640, 480, emptyList()))
        val invalidExtent = support().copy(maxWidth = 32)
        assertNull(VulkanSwapchainPolicy.choose(invalidExtent, 640, 480, emptyList()))
        val noFormats = support().copy(formats = emptyList())
        assertNull(VulkanSwapchainPolicy.choose(noFormats, 640, 480, emptyList()))
    }

    @Test fun honorsFixedSurfaceExtentInsteadOfRequestedWindowSize() {
        val fixed = support().copy(fixedExtent = VulkanSwapchainPolicy.Extent(1024, 768))
        val plan = VulkanSwapchainPolicy.choose(fixed, 640, 480, emptyList())!!
        assertEquals(1024, plan.width)
        assertEquals(768, plan.height)
    }

    @Test fun rejectsFixedExtentOutsideAdvertisedBounds() {
        val fixed = support().copy(fixedExtent = VulkanSwapchainPolicy.Extent(4096, 768))
        assertNull(VulkanSwapchainPolicy.choose(fixed, 640, 480, emptyList()))
    }

    @Test fun rejectsImageCountOverflow() {
        val invalid = support().copy(minImageCount = Int.MAX_VALUE, maxImageCount = 0)
        assertNull(VulkanSwapchainPolicy.choose(invalid, 640, 480, emptyList()))
    }

    @Test fun rejectsNoCompositeAlphaSupportAndNonPositiveRequestedSize() {
        assertNull(VulkanSwapchainPolicy.choose(support().copy(compositeAlphaFlags = 0), 640, 480, emptyList()))
        assertNull(VulkanSwapchainPolicy.choose(support(), 0, 480, emptyList()))
    }
}
