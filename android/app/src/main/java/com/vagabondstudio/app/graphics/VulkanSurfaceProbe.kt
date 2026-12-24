package com.vagabondstudio.app.graphics

/**
 * Immutable result of a single native Android-surface probe.
 *
 * The native bridge returns the 21-value capability/queue header followed by
 * two bounded counts, VkSurfaceFormatKHR (format/colorSpace) pairs, and present
 * mode values. Unknown Vulkan present modes are retained in rawPresentModes
 * but are not offered to the current swapchain policy.
 */
internal data class VulkanSurfaceProbe(
    val capabilities: VulkanSurfaceCapabilities,
    val formats: List<VulkanSwapchainPolicy.SurfaceFormat>,
    val presentModes: Set<VulkanSwapchainPolicy.PresentMode>,
    val rawPresentModes: List<Int>
) {
    companion object {
        private const val HEADER_SIZE = 23
        private const val MAX_ENTRIES = 256
        private const val UINT32_MAX = 0xFFFF_FFFFL

        fun fromNativeSnapshot(snapshot: LongArray?): VulkanSurfaceProbe? {
            if (snapshot == null || snapshot.size < HEADER_SIZE) return null
            val capabilities = VulkanSurfaceCapabilities.fromNativeSnapshot(snapshot) ?: return null
            val formatCount = snapshot[21]
            val modeCount = snapshot[22]
            if (formatCount !in 0L..MAX_ENTRIES.toLong() ||
                modeCount !in 0L..MAX_ENTRIES.toLong()) return null
            if (formatCount != capabilities.formatCount.toLong() ||
                modeCount != capabilities.presentModeCount.toLong()) return null

            val expectedSize = HEADER_SIZE + formatCount.toInt() * 2 + modeCount.toInt()
            if (snapshot.size != expectedSize) return null
            if (formatCount == 0L || modeCount == 0L) return null

            val formats = ArrayList<VulkanSwapchainPolicy.SurfaceFormat>(formatCount.toInt())
            var offset = HEADER_SIZE
            repeat(formatCount.toInt()) {
                val format = snapshot[offset++]
                val colorSpace = snapshot[offset++]
                if (format !in 0L..UINT32_MAX || colorSpace !in 0L..UINT32_MAX) return null
                formats += VulkanSwapchainPolicy.SurfaceFormat(format.toInt(), colorSpace.toInt())
            }

            val rawModes = ArrayList<Int>(modeCount.toInt())
            val supportedModes = mutableSetOf<VulkanSwapchainPolicy.PresentMode>()
            repeat(modeCount.toInt()) {
                val raw = snapshot[offset++]
                if (raw !in 0L..UINT32_MAX) return null
                val value = raw.toInt()
                rawModes += value
                when (value) {
                    0 -> supportedModes += VulkanSwapchainPolicy.PresentMode.IMMEDIATE
                    1 -> supportedModes += VulkanSwapchainPolicy.PresentMode.MAILBOX
                    2 -> supportedModes += VulkanSwapchainPolicy.PresentMode.FIFO
                }
            }

            if (formats.isEmpty() || supportedModes.isEmpty()) return null
            return VulkanSurfaceProbe(capabilities, formats, supportedModes, rawModes)
        }
    }
}
