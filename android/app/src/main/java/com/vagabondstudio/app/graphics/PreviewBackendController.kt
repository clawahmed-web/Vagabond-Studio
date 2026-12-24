package com.vagabondstudio.app.graphics

import com.vagabondstudio.app.model.SceneDocument

/** UI-facing lifecycle and command boundary for the live scene preview. */
interface PreviewBackendController {
    fun updateScene(scene: SceneDocument)
    fun updateQualityBudget(maxParticles: Int, simulationUpdatesPerSecond: Int, renderScale: Float, targetFps: Int)
    fun resumeRendering()
    fun pauseRendering()
    fun releasePreview()
}
