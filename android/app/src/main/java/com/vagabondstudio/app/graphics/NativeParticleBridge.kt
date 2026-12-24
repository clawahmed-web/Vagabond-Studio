package com.vagabondstudio.app.graphics

import java.nio.FloatBuffer

/**
 * Thin JNI facade for the bounded native CPU particle simulation.
 * A caller-owned direct FloatBuffer avoids allocating a Java array every frame.
 */
internal class NativeParticleBridge {
    val isAvailable: Boolean

    init {
        isAvailable = try {
            System.loadLibrary("vagabond_engine")
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    external fun create(
        maxParticles: Int,
        emissionRate: Float,
        lifetimeMin: Float,
        lifetimeMax: Float,
        speedMin: Float,
        speedMax: Float,
        particleSize: Float,
        randomSeed: Int,
        directionRadians: Float,
        spreadRadians: Float
    ): Long

    /** Changes the live simulation cap without recreating or resetting its emitter. */
    external fun setMaxParticles(handle: Long, maxParticles: Int)

    /** Writes x/y/opacity triples into [snapshot] and returns the number of particles written. */
    external fun updateInto(handle: Long, deltaSeconds: Float, snapshot: FloatBuffer): Int

    external fun destroy(handle: Long)

    /** Returns the native Vulkan loader/device inventory; no Android surface is created. */
    external fun probeVulkanCapabilities(): LongArray

    /** Probes Vulkan presentation support for a live Android Surface; handles are released before returning. */
    external fun probeVulkanSurface(surface: android.view.Surface): LongArray
}
