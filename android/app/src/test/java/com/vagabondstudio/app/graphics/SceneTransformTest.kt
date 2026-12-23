package com.vagabondstudio.app.graphics

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class SceneTransformTest {
    private fun scene(nodes: List<SceneNode>) = SceneDocument(
        id = "transform-test",
        name = "Transform test",
        width = 1000,
        height = 1000,
        nodes = nodes
    )

    @Test
    fun childTranslationIsComposedThroughParentScale() {
        val root = SceneNode(
            id = "root",
            type = SceneNodeType.FLOWER,
            x = 100f,
            scale = 2f
        )
        val child = SceneNode(
            id = "child",
            type = SceneNodeType.PARTICLE_EMITTER,
            parentId = "root",
            x = 50f
        )

        val matrix = SceneTransform.worldMatrix(scene(listOf(root, child)), child)

        assertNotNull(matrix)
        assertEquals(0.4f, matrix!![12], 0.0001f)
        assertEquals(0f, matrix[13], 0.0001f)
        assertEquals(2f, matrix[0], 0.0001f)
        assertEquals(2f, matrix[5], 0.0001f)
    }

    @Test
    fun childInheritsParentRotation() {
        val root = SceneNode(
            id = "root",
            type = SceneNodeType.FLOWER,
            rotationRadians = (Math.PI / 2.0).toFloat()
        )
        val child = SceneNode(
            id = "child",
            type = SceneNodeType.PARTICLE_EMITTER,
            parentId = "root",
            x = 100f
        )

        val matrix = SceneTransform.worldMatrix(scene(listOf(root, child)), child)

        assertNotNull(matrix)
        assertEquals(0f, matrix!![12], 0.0001f)
        assertEquals(0.2f, matrix[13], 0.0001f)
    }

    @Test
    fun hiddenAncestorSuppressesChildTransform() {
        val root = SceneNode(
            id = "root",
            type = SceneNodeType.FLOWER,
            visible = false
        )
        val child = SceneNode(
            id = "child",
            type = SceneNodeType.PARTICLE_EMITTER,
            parentId = "root"
        )

        assertNull(SceneTransform.worldMatrix(scene(listOf(root, child)), child))
    }
}
