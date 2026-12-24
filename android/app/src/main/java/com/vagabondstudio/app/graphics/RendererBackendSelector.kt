package com.vagabondstudio.app.graphics

/**
 * Runtime selection contract. Only GLES 2.0 is currently backed by a real renderer.
 * Vulkan is deliberately represented as unavailable until its implementation exists.
 */
enum class RendererPreference { AUTOMATIC, OPENGL_ES, VULKAN }
enum class ActiveRendererBackend { OPENGL_ES_2, NONE }

data class RendererSelection(
    val backend: ActiveRendererBackend,
    val explanation: String
)

object RendererBackendSelector {
    fun select(
        capabilities: GlRuntimeCapabilities?,
        preference: RendererPreference = RendererPreference.AUTOMATIC
    ): RendererSelection {
        if (capabilities == null || !capabilities.supportsGles20) {
            return RendererSelection(
                ActiveRendererBackend.NONE,
                "No compatible OpenGL ES 2.0 context is available."
            )
        }

        return when (preference) {
            RendererPreference.AUTOMATIC,
            RendererPreference.OPENGL_ES -> RendererSelection(
                ActiveRendererBackend.OPENGL_ES_2,
                "Using the implemented OpenGL ES 2.0 renderer."
            )
            RendererPreference.VULKAN -> RendererSelection(
                ActiveRendererBackend.OPENGL_ES_2,
                "Vulkan renderer is not implemented; safely falling back to OpenGL ES 2.0."
            )
        }
    }
}
