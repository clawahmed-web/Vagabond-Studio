package com.vagabondstudio.app.graphics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneGeometryTest {
    @Test
    fun generatedMeshesHaveExpectedVertexCounts() {
        assertEquals(SceneGeometry.PETAL_VERTEX_COUNT, SceneGeometry.flower().size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(SceneGeometry.WATER_VERTEX_COUNT, SceneGeometry.water().size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(SceneGeometry.ICE_VERTEX_COUNT, SceneGeometry.ice().size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(SceneGeometry.GLYPH_VERTEX_COUNT, SceneGeometry.glyphs().size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(SceneGeometry.POINT_CLOUD_COUNT, SceneGeometry.pointCloud().size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(SceneGeometry.PARTICLE_COUNT, SceneGeometry.particles().size / SceneGeometry.FLOATS_PER_VERTEX)
    }

    @Test
    fun iceFacetCountAndPointCloudDensityAreConfigurableAndBounded() {
        assertEquals(4 * 3, SceneGeometry.ice(4).size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(16 * 3, SceneGeometry.ice(16).size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(4 * 3, SceneGeometry.ice(1).size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(16, SceneGeometry.pointCloud(16).size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(128, SceneGeometry.pointCloud(128).size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(16, SceneGeometry.pointCloud(1).size / SceneGeometry.FLOATS_PER_VERTEX)
        assertEquals(128, SceneGeometry.pointCloud(200).size / SceneGeometry.FLOATS_PER_VERTEX)
    }

    @Test
    fun allGeometryValuesAreFiniteAndColorsStayNormalized() {
        val meshes = listOf(
            SceneGeometry.flower(), SceneGeometry.water(), SceneGeometry.ice(),
            SceneGeometry.glyphs(), SceneGeometry.pointCloud(), SceneGeometry.particles()
        )
        meshes.forEach { mesh ->
            assertEquals(0, mesh.size % SceneGeometry.FLOATS_PER_VERTEX)
            mesh.forEachIndexed { index, value ->
                assertTrue("Non-finite vertex component at $index", value.isFinite())
                if (index % SceneGeometry.FLOATS_PER_VERTEX >= 2) {
                    assertTrue("Color component below zero at $index", value >= 0f)
                    assertTrue("Color component above one at $index", value <= 1f)
                }
            }
        }
    }

    @Test
    fun pointCloudIsDeterministicAndWithinPreviewBounds() {
        val first = SceneGeometry.pointCloud()
        val second = SceneGeometry.pointCloud()
        assertTrue(first.contentEquals(second))
        for (index in first.indices step SceneGeometry.FLOATS_PER_VERTEX) {
            assertTrue(first[index] in -1f..1f)
            assertTrue(first[index + 1] in -1f..1f)
        }
    }
}
