package com.vagabondstudio.app.graphics

import org.junit.Assert.*
import org.junit.Test

class VulkanSurfaceProbeTest {
    private fun snapshot(
        formats: LongArray = longArrayOf(44, 0, 50, 0),
        modes: LongArray = longArrayOf(2, 1, 0)
    ): LongArray {
        val formatCount = formats.size / 2
        val modeCount = modes.size
        val header = longArrayOf(
            1, 1, 1, 1, 1, 1, 1,
            formatCount.toLong(), modeCount.toLong(),
            2, 3, 1080, 2400, 1, 1, 4096, 4096, 0x7, 0xF,
            formatCount.toLong(), modeCount.toLong()
        )
        return header + formats + modes
    }

    @Test fun parsesActualFormatsAndAllSupportedPresentModes() {
        val result = VulkanSurfaceProbe.fromNativeSnapshot(snapshot())
        assertNotNull(result)
        assertEquals(
            listOf(
                VulkanSwapchainPolicy.SurfaceFormat(44, 0),
                VulkanSwapchainPolicy.SurfaceFormat(50, 0)
            ),
            result!!.formats
        )
        assertEquals(
            setOf(
                VulkanSwapchainPolicy.PresentMode.FIFO,
                VulkanSwapchainPolicy.PresentMode.MAILBOX,
                VulkanSwapchainPolicy.PresentMode.IMMEDIATE
            ),
            result.presentModes
        )
        assertEquals(listOf(2, 1, 0), result.rawPresentModes)
    }

    @Test fun rejectsMissingOrTruncatedPayloads() {
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(null))
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(LongArray(20)))
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(snapshot().copyOf(25)))
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(snapshot() + 99L))
    }

    @Test fun rejectsCountsThatDoNotMatchCapabilityHeader() {
        val mismatched = snapshot().also { it[19] = 1 }
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(mismatched))
        val negative = snapshot().also { it[20] = -1 }
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(negative))
        val excessive = snapshot().also { it[19] = 257 }
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(excessive))
    }

    @Test fun rejectsInvalidUnsignedVulkanValues() {
        val invalidFormat = snapshot().also { it[21] = -1 }
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(invalidFormat))
        val invalidColorSpace = snapshot().also { it[22] = 0x1_0000_0000L }
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(invalidColorSpace))
        val invalidMode = snapshot().also { it[25] = -1 }
        assertNull(VulkanSurfaceProbe.fromNativeSnapshot(invalidMode))
    }

    @Test fun preservesUnknownModesButDoesNotOfferThemToCurrentPolicy() {
        val result = VulkanSurfaceProbe.fromNativeSnapshot(
            snapshot(formats = longArrayOf(44, 0), modes = longArrayOf(1000, 2))
        )
        assertNotNull(result)
        assertEquals(listOf(1000, 2), result!!.rawPresentModes)
        assertEquals(setOf(VulkanSwapchainPolicy.PresentMode.FIFO), result.presentModes)
    }

    @Test fun rejectsPayloadWithoutKnownPolicyPresentMode() {
        assertNull(
            VulkanSurfaceProbe.fromNativeSnapshot(
                snapshot(formats = longArrayOf(44, 0), modes = longArrayOf(1000))
            )
        )
    }
}
