package com.vagabondstudio.app.graphics

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenePreviewGeometryBuilderTest {
    private fun scene(nodes: List<SceneNode>) = SceneDocument(
        id = "preview-test", name = "Preview test", width = 1080, height = 1920, nodes = nodes
    )

    @Test
    fun everyNodeTypeProducesGeometry() {
        val document = scene(
            SceneNodeType.values().mapIndexed { index, type ->
                SceneNode("node-$index", type)
            }
        )
        val geometry = ScenePreviewGeometryBuilder.build(document)
        assertEquals(36, geometry.triangles.size / 6) // flower 18 + water 6 + ice 12
        assertEquals(77, geometry.points.size / 6) // emitter 20 + glyph grid 25 + point cloud 32
    }

    @Test
    fun hiddenNodesDoNotProducePreviewGeometry() {
        val document = scene(
            listOf(
                SceneNode("visible", SceneNodeType.FLOWER),
                SceneNode("hidden", SceneNodeType.WATER_SURFACE, visible = false)
            )
        )
        val geometry = ScenePreviewGeometryBuilder.build(document)
        assertEquals(18, geometry.triangles.size / 6)
        assertTrue(geometry.points.isEmpty())
    }

    @Test
    fun positionScaleAndRotationAffectGeneratedVertices() {
        val base = ScenePreviewGeometryBuilder.build(
            scene(listOf(SceneNode("flower", SceneNodeType.FLOWER)))
        ).triangles
        val moved = ScenePreviewGeometryBuilder.build(
            scene(listOf(SceneNode("flower", SceneNodeType.FLOWER, x = 180f, y = -90f, scale = 1.8f, rotationRadians = 0.5f)))
        ).triangles
        assertFalse(base.contentEquals(moved))
        assertTrue(moved.any { it < 0f })
    }

    @Test
    fun colorAndOpacityArePassedIntoVertexData() {
        val geometry = ScenePreviewGeometryBuilder.build(
            scene(
                listOf(
                    SceneNode(
                        "rose", SceneNodeType.FLOWER,
                        opacity = 0.4f, red = 0.9f, green = 0.2f, blue = 0.5f
                    )
                )
            )
        )
        assertEquals(0.9f, geometry.triangles[2], 0.0001f)
        assertEquals(0.2f, geometry.triangles[3], 0.0001f)
        assertEquals(0.5f, geometry.triangles[4], 0.0001f)
        assertEquals(0.4f, geometry.triangles[5], 0.0001f)
    }

    @Test
    fun largeSceneGeometryRespectsPerBufferVertexBudget() {
        val document = scene(
            (0 until SceneDocument.MAX_NODES).map { index ->
                SceneNode("flower-$index", SceneNodeType.FLOWER)
            }
        )
        val geometry = ScenePreviewGeometryBuilder.build(document)
        assertEquals(
            ScenePreviewGeometryBuilder.MAX_VERTICES_PER_BUFFER,
            geometry.triangles.size / 6
        )
        assertTrue(geometry.points.isEmpty())
    }

    @Test
    fun invalidSceneIsRejectedBeforeGeometryGeneration() {
        val invalid = scene(listOf(SceneNode("bad", SceneNodeType.FLOWER, red = 2f)))
        assertFalse(runCatching { ScenePreviewGeometryBuilder.build(invalid) }.isSuccess)
    }
}
