package com.vagabondstudio.app.graphics

import kotlin.math.min
import kotlin.math.roundToInt

data class RenderTargetDimensions(val width: Int, val height: Int)

object RenderTargetSizing {
    fun calculate(width: Int, height: Int, requestedScale: Float, maxTextureSize: Int): RenderTargetDimensions {
        val safeWidth = width.coerceAtLeast(1)
        val safeHeight = height.coerceAtLeast(1)
        val safeLimit = maxTextureSize.coerceAtLeast(1)
        val safeScale = if (requestedScale.isFinite()) requestedScale.coerceIn(0.1f, 1f) else 1f
        val textureLimitScale = safeLimit.toFloat() / max(safeWidth, safeHeight)
        val effectiveScale = min(safeScale, textureLimitScale)
        return RenderTargetDimensions(
            width = (safeWidth * effectiveScale).roundToInt().coerceIn(1, safeLimit),
            height = (safeHeight * effectiveScale).roundToInt().coerceIn(1, safeLimit)
        )
    }

    private fun max(first: Int, second: Int): Int = if (first >= second) first else second
}
