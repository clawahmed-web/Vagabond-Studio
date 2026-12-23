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
class VulkanDiagnosticSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    private val onResult: (VulkanSurfaceCapabilities?, String) -> Unit
) : SurfaceView(context, attrs), SurfaceHolder.Callback {
    private val bridge = NativeParticleBridge()
    private val lifecycle = VulkanSurfaceLifecycle()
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
            val result = runCatching {
                VulkanSurfaceCapabilities.fromNativeSnapshot(bridge.probeVulkanSurface(surface))
            }.getOrNull()
            if (lifecycle.completeProbe(generation) && !closed.get()) {
                Handler(Looper.getMainLooper()).post { if (!closed.get()) onResult(result, result?.summary() ?: "Vulkan surface probe returned an invalid snapshot") }
            }
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) = Unit

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        lifecycle.onDestroyed()
    }

    fun releaseDiagnostic() {
        if (!closed.compareAndSet(false, true)) return
        lifecycle.detach()
        holder.removeCallback(this)
        executor.shutdownNow()
    }
}
