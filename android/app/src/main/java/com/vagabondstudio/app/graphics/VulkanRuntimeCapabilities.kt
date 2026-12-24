package com.vagabondstudio.app.graphics

/**
 * Vulkan loader/device inventory. A discovered graphics queue is not proof that it can
 * present to this app's Android surface; that requires a surface-specific probe.
 */
data class VulkanRuntimeCapabilities(
    val loaderApiVersion: Int,
    val surfaceExtensionAvailable: Boolean,
    val androidSurfaceExtensionAvailable: Boolean,
    val physicalDeviceCount: Int,
    val deviceApiVersion: Int,
    val graphicsQueueAvailable: Boolean,
    val swapchainExtensionAvailable: Boolean,
    val vendorId: Long,
    val deviceId: Long,
    val deviceType: Int,
    val instanceCreated: Boolean
) {
    val loaderAvailable: Boolean get() = loaderApiVersion != 0

    /** Diagnostic candidate only; deliberately false until a real Android surface is tested. */
    val candidateForFurtherSurfaceTesting: Boolean
        get() = loaderAvailable && instanceCreated && physicalDeviceCount > 0 &&
            deviceApiVersion >= VK_API_VERSION_1_0 && graphicsQueueAvailable &&
            swapchainExtensionAvailable && surfaceExtensionAvailable && androidSurfaceExtensionAvailable

    val androidPresentationVerified: Boolean get() = false

    fun diagnosticSummary(): String = when {
        !loaderAvailable -> "Vulkan loader unavailable"
        !instanceCreated -> "Vulkan loader found; instance creation failed"
        physicalDeviceCount == 0 -> "Vulkan instance created; no physical devices found"
        !graphicsQueueAvailable -> "Vulkan devices found; no graphics queue in selected device"
        !swapchainExtensionAvailable -> "Vulkan graphics device found; swapchain extension unavailable"
        !surfaceExtensionAvailable || !androidSurfaceExtensionAvailable ->
            "Vulkan device found; Android surface extensions unavailable"
        else -> "Vulkan device inventory found; Android presentation still unverified"
    }

    companion object {
        private const val SNAPSHOT_SIZE = 11
        private const val VK_API_VERSION_1_0 = 1 shl 22

        fun fromNativeSnapshot(snapshot: LongArray?): VulkanRuntimeCapabilities? {
            if (snapshot == null || snapshot.size < SNAPSHOT_SIZE) return null
            return VulkanRuntimeCapabilities(
                loaderApiVersion = snapshot[0].toInt(),
                surfaceExtensionAvailable = snapshot[1] != 0L,
                androidSurfaceExtensionAvailable = snapshot[2] != 0L,
                physicalDeviceCount = snapshot[3].coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                deviceApiVersion = snapshot[4].toInt(),
                graphicsQueueAvailable = snapshot[5] != 0L,
                swapchainExtensionAvailable = snapshot[6] != 0L,
                vendorId = snapshot[7],
                deviceId = snapshot[8],
                deviceType = snapshot[9].toInt(),
                instanceCreated = snapshot[10] != 0L
            )
        }
    }
}
