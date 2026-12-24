package com.vagabondstudio.app.graphics

/** Surface-specific Vulkan presentation result; diagnostic only, never renderer activation. */
internal data class VulkanSurfaceCapabilities(
    val instanceCreated: Boolean,
    val surfaceCreated: Boolean,
    val physicalDeviceCount: Int,
    val graphicsQueueAvailable: Boolean,
    val presentQueueAvailable: Boolean,
    /** Null means the native probe found no usable queue family for this role. */
    val graphicsQueueFamilyIndex: Int? = 0,
    val presentQueueFamilyIndex: Int? = 0,
    val swapchainExtensionAvailable: Boolean,
    val surfaceSupported: Boolean,
    val formatCount: Int,
    val presentModeCount: Int,
    val minImageCount: Int,
    val maxImageCount: Int,
    /** Null means Vulkan's UINT32_MAX variable-extent sentinel was reported. */
    val currentExtent: VulkanSwapchainPolicy.Extent?,
    val minExtent: VulkanSwapchainPolicy.Extent,
    val maxExtent: VulkanSwapchainPolicy.Extent,
    /** Vulkan bitmasks are retained as Int bit patterns. */
    val supportedUsageFlags: Int,
    val supportedCompositeAlphaFlags: Int
) {
    val presentationCandidate: Boolean
        get() = instanceCreated && surfaceCreated && physicalDeviceCount > 0 &&
            graphicsQueueAvailable && presentQueueAvailable &&
            graphicsQueueFamilyIndex != null && presentQueueFamilyIndex != null && swapchainExtensionAvailable &&
            surfaceSupported && formatCount > 0 && presentModeCount > 0

    fun summary(): String = when {
        !instanceCreated -> "Vulkan instance creation failed for Android surface probe"
        !surfaceCreated -> "Vulkan Android surface creation failed"
        physicalDeviceCount == 0 -> "No Vulkan physical devices found for this surface"
        !swapchainExtensionAvailable -> "No tested device exposed VK_KHR_swapchain"
        !graphicsQueueAvailable -> "No graphics queue found"
        !presentQueueAvailable -> "No queue can present to this Android surface"
        graphicsQueueFamilyIndex == null || presentQueueFamilyIndex == null -> "Queue-family selection is incomplete"
        formatCount == 0 -> "Surface exposes no presentation formats"
        presentModeCount == 0 -> "Surface exposes no presentation modes"
        presentationCandidate -> "Android surface presentation capabilities detected; renderer not implemented"
        else -> "Android surface presentation is not supported"
    }

    companion object {
        private const val SNAPSHOT_SIZE = 21
        private const val VARIABLE_EXTENT = -1L

        fun fromNativeSnapshot(snapshot: LongArray?): VulkanSurfaceCapabilities? {
            if (snapshot == null || snapshot.size < SNAPSHOT_SIZE) return null
            fun count(index: Int) = snapshot[index].coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            fun dimension(index: Int): Int? =
                snapshot[index].takeIf { it in 1L..Int.MAX_VALUE.toLong() }?.toInt()

            val currentWidth = snapshot[11]
            val currentHeight = snapshot[12]
            val variableWidth = currentWidth == VARIABLE_EXTENT
            val variableHeight = currentHeight == VARIABLE_EXTENT
            if (variableWidth != variableHeight) return null
            val current = if (variableWidth) null else {
                val width = dimension(11) ?: return null
                val height = dimension(12) ?: return null
                VulkanSwapchainPolicy.Extent(width, height)
            }
            val minWidth = dimension(13) ?: return null
            val minHeight = dimension(14) ?: return null
            val maxWidth = dimension(15) ?: return null
            val maxHeight = dimension(16) ?: return null
            if (maxWidth < minWidth || maxHeight < minHeight) return null

            if (snapshot[19] !in -1L..Int.MAX_VALUE.toLong() ||
                snapshot[20] !in -1L..Int.MAX_VALUE.toLong()) return null
            val graphicsFamily = snapshot[19].takeIf { it >= 0L }?.toInt()
            val presentFamily = snapshot[20].takeIf { it >= 0L }?.toInt()
            if ((snapshot[3] != 0L) != (graphicsFamily != null) ||
                (snapshot[4] != 0L) != (presentFamily != null)) return null

            return VulkanSurfaceCapabilities(
                instanceCreated = snapshot[0] != 0L,
                surfaceCreated = snapshot[1] != 0L,
                physicalDeviceCount = count(2),
                graphicsQueueAvailable = snapshot[3] != 0L,
                presentQueueAvailable = snapshot[4] != 0L,
                graphicsQueueFamilyIndex = graphicsFamily,
                presentQueueFamilyIndex = presentFamily,
                swapchainExtensionAvailable = snapshot[5] != 0L,
                surfaceSupported = snapshot[6] != 0L,
                formatCount = count(7),
                presentModeCount = count(8),
                minImageCount = count(9),
                maxImageCount = count(10),
                currentExtent = current,
                minExtent = VulkanSwapchainPolicy.Extent(minWidth, minHeight),
                maxExtent = VulkanSwapchainPolicy.Extent(maxWidth, maxHeight),
                supportedUsageFlags = snapshot[17].toInt(),
                supportedCompositeAlphaFlags = snapshot[18].toInt()
            )
        }
    }
}

/**
 * Maps the native VkSurfaceCapabilitiesKHR snapshot into the pure policy model.
 * Formats and present modes are explicit inputs because they are queried separately.
 */
internal object VulkanSurfacePolicyAdapter {
    fun toSupport(
        capabilities: VulkanSurfaceCapabilities,
        formats: List<VulkanSwapchainPolicy.SurfaceFormat>,
        presentModes: Set<VulkanSwapchainPolicy.PresentMode>,
        requiredUsageFlags: Int
    ): VulkanSwapchainPolicy.Support? {
        if (!capabilities.presentationCandidate || formats.isEmpty() || presentModes.isEmpty()) return null
        if (capabilities.minImageCount < 1 || capabilities.maxImageCount < 0) return null

        // Reject an impossible render-target contract at the adapter boundary rather
        // than passing contradictory support data into the later swapchain planner.
        if (requiredUsageFlags == 0 ||
            (requiredUsageFlags and capabilities.supportedUsageFlags) != requiredUsageFlags) return null
        if (capabilities.supportedCompositeAlphaFlags and 0xF == 0) return null

        return VulkanSwapchainPolicy.Support(
            minImageCount = capabilities.minImageCount,
            maxImageCount = capabilities.maxImageCount,
            minWidth = capabilities.minExtent.width,
            maxWidth = capabilities.maxExtent.width,
            minHeight = capabilities.minExtent.height,
            maxHeight = capabilities.maxExtent.height,
            formats = formats,
            presentModes = presentModes,
            supportedUsageFlags = capabilities.supportedUsageFlags,
            requiredUsageFlags = requiredUsageFlags,
            compositeAlphaFlags = capabilities.supportedCompositeAlphaFlags,
            fixedExtent = capabilities.currentExtent
        )
    }
}
