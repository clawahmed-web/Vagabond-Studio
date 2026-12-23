package com.vagabondstudio.app.graphics

/** Surface-specific Vulkan presentation result; this is diagnostic, not renderer activation. */
data class VulkanSurfaceCapabilities(
    val instanceCreated: Boolean,
    val surfaceCreated: Boolean,
    val physicalDeviceCount: Int,
    val graphicsQueueAvailable: Boolean,
    val presentQueueAvailable: Boolean,
    val swapchainExtensionAvailable: Boolean,
    val surfaceSupported: Boolean,
    val formatCount: Int,
    val presentModeCount: Int,
    val minImageCount: Int,
    val maxImageCount: Int
) {
    val presentationCandidate: Boolean
        get() = instanceCreated && surfaceCreated && physicalDeviceCount > 0 &&
            graphicsQueueAvailable && presentQueueAvailable && swapchainExtensionAvailable &&
            surfaceSupported && formatCount > 0 && presentModeCount > 0

    fun summary(): String = when {
        !instanceCreated -> "Vulkan instance creation failed for Android surface probe"
        !surfaceCreated -> "Vulkan Android surface creation failed"
        physicalDeviceCount == 0 -> "No Vulkan physical devices found for this surface"
        !swapchainExtensionAvailable -> "No tested device exposed VK_KHR_swapchain"
        !graphicsQueueAvailable -> "No graphics queue found"
        !presentQueueAvailable -> "No queue can present to this Android surface"
        formatCount == 0 -> "Surface exposes no presentation formats"
        presentModeCount == 0 -> "Surface exposes no presentation modes"
        presentationCandidate -> "Android surface presentation capabilities detected; renderer not implemented"
        else -> "Android surface presentation is not supported"
    }

    companion object {
        private const val SNAPSHOT_SIZE = 11
        fun fromNativeSnapshot(snapshot: LongArray?): VulkanSurfaceCapabilities? {
            if (snapshot == null || snapshot.size < SNAPSHOT_SIZE) return null
            fun count(index: Int) = snapshot[index].coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
            return VulkanSurfaceCapabilities(
                instanceCreated = snapshot[0] != 0L,
                surfaceCreated = snapshot[1] != 0L,
                physicalDeviceCount = count(2),
                graphicsQueueAvailable = snapshot[3] != 0L,
                presentQueueAvailable = snapshot[4] != 0L,
                swapchainExtensionAvailable = snapshot[5] != 0L,
                surfaceSupported = snapshot[6] != 0L,
                formatCount = count(7),
                presentModeCount = count(8),
                minImageCount = count(9),
                maxImageCount = count(10)
            )
        }
    }
}
