package com.vagabondstudio.app.graphics

/**
 * Thin JNI facade for the bounded native CPU particle simulation.
 * The renderer invokes it from its dedicated GL thread.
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
        randomSeed: Int
    ): Long

    external fun update(handle: Long, deltaSeconds: Float): FloatArray

    external fun destroy(handle: Long)
}
