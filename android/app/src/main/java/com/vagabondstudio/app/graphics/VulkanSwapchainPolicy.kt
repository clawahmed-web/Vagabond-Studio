package com.vagabondstudio.app.graphics

/**
 * Hardware-independent policy for choosing conservative swapchain parameters.
 * This class does not call Vulkan; the native renderer must still validate every
 * choice against live VkSurfaceCapabilitiesKHR and VkSurfaceFormatKHR values.
 */
internal object VulkanSwapchainPolicy {
    data class SurfaceFormat(val format: Int, val colorSpace: Int)
    data class Extent(val width: Int, val height: Int)
    enum class PresentMode { FIFO, MAILBOX, IMMEDIATE }

    data class Support(
        val minImageCount: Int,
        val maxImageCount: Int,
        val minWidth: Int,
        val maxWidth: Int,
        val minHeight: Int,
        val maxHeight: Int,
        val formats: List<SurfaceFormat>,
        val presentModes: Set<PresentMode>,
        val supportedUsageFlags: Int,
        val requiredUsageFlags: Int,
        val compositeAlphaFlags: Int,
        /** Non-null when Vulkan reports a fixed currentExtent; null means the app chooses. */
        val fixedExtent: Extent? = null
    )

    data class Plan(
        val imageCount: Int,
        val width: Int,
        val height: Int,
        val format: SurfaceFormat,
        val presentMode: PresentMode,
        val imageUsageFlags: Int,
        val compositeAlphaFlag: Int
    )

    fun choose(
        support: Support,
        requestedWidth: Int,
        requestedHeight: Int,
        preferredFormats: List<SurfaceFormat>
    ): Plan? {
        if (support.minImageCount < 1 || support.minImageCount == Int.MAX_VALUE || support.maxImageCount < 0) return null
        if (support.maxImageCount != 0 && support.maxImageCount < support.minImageCount) return null
        if (support.minWidth < 1 || support.minHeight < 1 ||
            support.maxWidth < support.minWidth || support.maxHeight < support.minHeight) return null
        if (requestedWidth < 1 || requestedHeight < 1 || support.formats.isEmpty()) return null
        if (support.requiredUsageFlags == 0 ||
            (support.requiredUsageFlags and support.supportedUsageFlags) != support.requiredUsageFlags) return null

        val format = preferredFormats.firstOrNull { it in support.formats }
            ?: support.formats.firstOrNull() ?: return null
        val presentMode = when {
            PresentMode.MAILBOX in support.presentModes -> PresentMode.MAILBOX
            PresentMode.FIFO in support.presentModes -> PresentMode.FIFO
            else -> return null
        }
        val alpha = listOf(0x1, 0x2, 0x4, 0x8).firstOrNull {
            (support.compositeAlphaFlags and it) != 0
        } ?: return null
        val desiredCount = support.minImageCount + 1 // Safe: Int.MAX_VALUE was rejected above.
        val imageCount = if (support.maxImageCount == 0) desiredCount
            else minOf(desiredCount, support.maxImageCount)
        val extent = support.fixedExtent ?: Extent(
            requestedWidth.coerceIn(support.minWidth, support.maxWidth),
            requestedHeight.coerceIn(support.minHeight, support.maxHeight)
        )
        if (extent.width !in support.minWidth..support.maxWidth ||
            extent.height !in support.minHeight..support.maxHeight) return null
        return Plan(
            imageCount = imageCount,
            width = extent.width,
            height = extent.height,
            format = format,
            presentMode = presentMode,
            imageUsageFlags = support.requiredUsageFlags,
            compositeAlphaFlag = alpha
        )
    }
}
