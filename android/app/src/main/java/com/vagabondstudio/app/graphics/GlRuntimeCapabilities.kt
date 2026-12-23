package com.vagabondstudio.app.graphics

import android.opengl.GLES20

/**
 * Immutable limits reported by the active OpenGL ES context.
 *
 * Values are runtime observations, not estimates inferred from a device brand or model.
 * The preview requests an ES 2.0-compatible context; newer contexts may report higher versions.
 */
data class GlRuntimeCapabilities(
    val majorVersion: Int,
    val minorVersion: Int,
    val vendor: String,
    val renderer: String,
    val shadingLanguage: String,
    val maxTextureSize: Int,
    val maxVertexAttributes: Int,
    val maxVaryingVectors: Int,
    val maxFragmentUniformVectors: Int,
    val maxCombinedTextureUnits: Int,
    val extensionCount: Int
) {
    val supportsGles20: Boolean
        get() = majorVersion > 2 || (majorVersion == 2 && minorVersion >= 0)

    val supportsGles30: Boolean
        get() = majorVersion >= 3

    fun diagnosticSummary(): String =
        "OpenGL ES $majorVersion.$minorVersion · $renderer · max texture $maxTextureSize"

    companion object {
        private val versionPattern = Regex("OpenGL ES(?:-CM)?\\s+(\\d+)\\.(\\d+)", RegexOption.IGNORE_CASE)

        fun parseVersion(version: String?): Pair<Int, Int>? {
            val match = version?.let(versionPattern::find) ?: return null
            val major = match.groupValues[1].toIntOrNull() ?: return null
            val minor = match.groupValues[2].toIntOrNull() ?: return null
            if (major < 1 || minor < 0) return null
            return major to minor
        }
    }
}

/**
 * Must be called from the current GLSurfaceView render thread after EGL has created its context.
 */
internal object GlRuntimeProbe {
    fun capture(): GlRuntimeCapabilities? {
        val version = GLES20.glGetString(GLES20.GL_VERSION) ?: return null
        val parsedVersion = GlRuntimeCapabilities.parseVersion(version) ?: return null
        fun limit(parameter: Int): Int {
            val value = IntArray(1)
            GLES20.glGetIntegerv(parameter, value, 0)
            return value[0].coerceAtLeast(0)
        }

        return GlRuntimeCapabilities(
            majorVersion = parsedVersion.first,
            minorVersion = parsedVersion.second,
            vendor = GLES20.glGetString(GLES20.GL_VENDOR).orEmpty(),
            renderer = GLES20.glGetString(GLES20.GL_RENDERER).orEmpty(),
            shadingLanguage = GLES20.glGetString(GLES20.GL_SHADING_LANGUAGE_VERSION).orEmpty(),
            maxTextureSize = limit(GLES20.GL_MAX_TEXTURE_SIZE),
            maxVertexAttributes = limit(GLES20.GL_MAX_VERTEX_ATTRIBS),
            maxVaryingVectors = limit(0x8DFC), // GL_MAX_VARYING_VECTORS
            maxFragmentUniformVectors = limit(0x8DFD), // GL_MAX_FRAGMENT_UNIFORM_VECTORS
            maxCombinedTextureUnits = limit(0x8B4D), // GL_MAX_COMBINED_TEXTURE_IMAGE_UNITS
            extensionCount = GLES20.glGetString(GLES20.GL_EXTENSIONS)
                ?.split(Regex("\\s+"))
                ?.count(String::isNotBlank)
                ?: 0
        )
    }
}
