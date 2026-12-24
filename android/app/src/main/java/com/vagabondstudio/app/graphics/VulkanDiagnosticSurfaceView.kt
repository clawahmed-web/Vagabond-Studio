package com.vagabondstudio.app.graphics

import android.content.Context
import android.util.AttributeSet
import android.os.Handler
import android.os.Looper
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/** Opt-in, isolated SurfaceView used only to inspect Vulkan presentation support. */
internal class VulkanDiagnosticSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    private val onResult: (VulkanSurfaceProbe?, String) -> Unit
) : SurfaceView(context, attrs), SurfaceHolder.Callback {
    private val bridge = NativeParticleBridge()
    private val lifecycle = VulkanSurfaceLifecycle()
    private val surfaceAccessLock = Any()
    private val executor = Executors.newSingleThreadExecutor()
    private val closed = AtomicBoolean(false)

    init {
        holder.addCallback(this)
        setWillNotDraw(true)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        if (closed.get()) return
        val generation = lifecycle.onCreated()
        val surface: Surface = holder.surface
        if (!bridge.isAvailable || !surface.isValid || !lifecycle.beginProbe(generation)) {
            onResult(null, "Native Vulkan probe unavailable or Android Surface invalid")
            return
        }
        executor.execute {
            // surfaceDestroyed waits for this critical section, so JNI never starts
            // with a Surface that has already been released by SurfaceHolder.
            val result = synchronized(surfaceAccessLock) {
                if (!lifecycle.isProbeActive(generation)) {
                    null
                } else {
                    runCatching {
                        VulkanSurfaceProbe.fromNativeSnapshot(bridge.probeVulkanSurface(surface))
                    }.getOrNull()
                }
            }
            if (lifecycle.completeProbe(generation) && !closed.get()) {
                Handler(Looper.getMainLooper()).post {
                    if (!closed.get() && lifecycle.isResultCurrent(generation)) {
                        onResult(result, result?.capabilities?.summary() ?: "Vulkan surface probe returned an invalid or incomplete format/mode snapshot")
                    }
                }
            }
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        synchronized(surfaceAccessLock) {
            lifecycle.onDestroyed()
        }
    }

    fun releaseDiagnostic() {
        if (!closed.compareAndSet(false, true)) return
        holder.removeCallback(this)
        synchronized(surfaceAccessLock) {
            lifecycle.detach()
        }
        executor.shutdownNow()
    }
}
