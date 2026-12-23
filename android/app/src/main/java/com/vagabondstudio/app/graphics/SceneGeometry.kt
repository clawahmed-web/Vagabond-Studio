package com.vagabondstudio.app.graphics

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure procedural scene geometry. Vertex layout is x, y, r, g, b, a.
 * Kept independent of Android/OpenGL so geometry can be validated by JVM tests.
 */
internal object SceneGeometry {
    const val FLOATS_PER_VERTEX = 6
    const val WATER_SEGMENTS = 32
    const val WATER_VERTEX_COUNT = WATER_SEGMENTS * 6
    const val ICE_FACETS = 8
    const val ICE_VERTEX_COUNT = ICE_FACETS * 3
    const val GLYPH_MARKS = 30
    const val GLYPH_VERTEX_COUNT = GLYPH_MARKS * 12
    const val POINT_CLOUD_COUNT = 128
    const val PARTICLE_COUNT = 96
    const val PETAL_COUNT = 6
    const val PETAL_VERTEX_COUNT = PETAL_COUNT * 3

    fun flower(): FloatArray {
        val values = ArrayList<Float>(PETAL_VERTEX_COUNT * FLOATS_PER_VERTEX)
        for (petal in 0 until PETAL_COUNT) {
            val angle = petal * (2f * PI / PETAL_COUNT)
            append(values, 0f, 0f, 0.95f, 0.40f, 0.66f, 0.92f)
            append(values, cos(angle - 0.28f) * 0.50f, sin(angle - 0.28f) * 0.50f, 0.62f, 0.38f, 0.95f, 0.88f)
            append(values, cos(angle + 0.28f) * 0.50f, sin(angle + 0.28f) * 0.50f, 0.95f, 0.58f, 0.76f, 0.88f)
        }
        return values.toFloatArray()
    }

    fun water(): FloatArray {
        val values = ArrayList<Float>(WATER_VERTEX_COUNT * FLOATS_PER_VERTEX)
        for (segment in 0 until WATER_SEGMENTS) {
            val x0 = -0.92f + 1.84f * segment / WATER_SEGMENTS
            val x1 = -0.92f + 1.84f * (segment + 1) / WATER_SEGMENTS
            val y0 = -0.12f + 0.075f * sin(x0 * 7f)
            val y1 = -0.12f + 0.075f * sin(x1 * 7f)
            val bottom = -0.78f
            append(values, x0, y0, 0.20f, 0.82f, 0.91f, 0.92f)
            append(values, x0, bottom, 0.035f, 0.30f, 0.62f, 0.82f)
            append(values, x1, y1, 0.24f, 0.91f, 0.94f, 0.92f)
            append(values, x1, y1, 0.24f, 0.91f, 0.94f, 0.92f)
            append(values, x0, bottom, 0.035f, 0.30f, 0.62f, 0.82f)
            append(values, x1, bottom, 0.04f, 0.42f, 0.70f, 0.82f)
        }
        return values.toFloatArray()
    }

    fun ice(facets: Int = ICE_FACETS): FloatArray {
        val safeFacets = facets.coerceIn(4, 16)
        val values = ArrayList<Float>(safeFacets * 3 * FLOATS_PER_VERTEX)
        val radius = 0.72f
        for (facet in 0 until safeFacets) {
            val a0 = facet * (2f * PI / safeFacets) - PI / 2f
            val a1 = (facet + 1) * (2f * PI / safeFacets) - PI / 2f
            val tint = if (facet % 2 == 0) 0.72f else 0.48f
            append(values, 0f, 0f, 0.68f, 0.91f, 1f, 0.96f)
            append(values, cos(a0) * radius, sin(a0) * radius, tint, 0.88f, 1f, 0.92f)
            append(values, cos(a1) * radius, sin(a1) * radius, 0.38f, 0.72f, 0.98f, 0.90f)
        }
        return values.toFloatArray()
    }

    fun glyphs(): FloatArray {
        val values = ArrayList<Float>(GLYPH_VERTEX_COUNT * FLOATS_PER_VERTEX)
        for (index in 0 until GLYPH_MARKS) {
            val column = index % 6
            val row = index / 6
            val centerX = -0.72f + column * 0.285f
            val centerY = 0.58f - row * 0.285f
            val size = 0.045f + (index % 3) * 0.008f
            val red = 0.50f + (index % 4) * 0.10f
            val green = 0.72f + (index % 3) * 0.07f
            quad(values, centerX, centerY, size * 0.55f, size, red, green, 1f, 0.92f)
            quad(values, centerX, centerY - size * 1.35f, size, size * 0.12f, red, green, 1f, 0.72f)
        }
        return values.toFloatArray()
    }

    fun pointCloud(count: Int = POINT_CLOUD_COUNT): FloatArray {
        val safeCount = count.coerceIn(16, POINT_CLOUD_COUNT)
        val values = FloatArray(safeCount * FLOATS_PER_VERTEX)
        for (index in 0 until safeCount) {
            val offset = index * FLOATS_PER_VERTEX
            val t = index.toFloat() / safeCount
            val angle = index * 2.3999632f
            val radius = 0.08f + 0.78f * sqrt(t)
            values[offset] = cos(angle) * radius
            values[offset + 1] = sin(angle) * radius
            values[offset + 2] = 0.30f + 0.60f * t
            values[offset + 3] = 0.72f + 0.22f * (1f - t)
            values[offset + 4] = 1f
            values[offset + 5] = 0.88f
        }
        return values
    }

    fun particles(): FloatArray {
        val values = FloatArray(PARTICLE_COUNT * FLOATS_PER_VERTEX)
        for (index in 0 until PARTICLE_COUNT) {
            val offset = index * FLOATS_PER_VERTEX
            val angle = index * 2.3999632f
            val radius = 0.48f + 0.10f * sin(index * 1.71f)
            values[offset] = cos(angle) * radius
            values[offset + 1] = sin(angle) * radius
            values[offset + 2] = 0.8f
            values[offset + 3] = 0.8f
            values[offset + 4] = 1f
            values[offset + 5] = 0.8f
        }
        return values
    }

    private fun quad(out: MutableList<Float>, x: Float, y: Float, hw: Float, hh: Float, r: Float, g: Float, b: Float, a: Float) {
        val l = x - hw; val right = x + hw; val bottom = y - hh; val top = y + hh
        append(out, l, bottom, r, g, b, a); append(out, right, bottom, r, g, b, a); append(out, right, top, r, g, b, a)
        append(out, l, bottom, r, g, b, a); append(out, right, top, r, g, b, a); append(out, l, top, r, g, b, a)
    }

    private fun append(out: MutableList<Float>, x: Float, y: Float, r: Float, g: Float, b: Float, a: Float) {
        out.add(x); out.add(y); out.add(r); out.add(g); out.add(b); out.add(a)
    }

    private const val PI = 3.14159265f
}
