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

    /** Writes x/y/opacity triples into [snapshot] and returns the number of particles written. */
    external fun updateInto(handle: Long, deltaSeconds: Float, snapshot: FloatBuffer): Int

    external fun destroy(handle: Long)
}
