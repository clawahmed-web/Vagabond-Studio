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
    @Test
    fun resolvingWholeSceneProducesMatricesForEveryVisibleNode() {
        val nodes = (0 until 2_000).map { index ->
            SceneNode(
                id = "node-$index",
                type = SceneNodeType.FLOWER,
                parentId = if (index == 0) null else "node-${index - 1}",
                x = if (index == 0) 10f else 0f
            )
        }
        val matrices = SceneTransform.resolveWorldMatrices(scene(nodes))
        assertEquals(2_000, matrices.size)
        assertEquals(0.02f, matrices["node-1999"]!![12], 0.0001f)
    }

    @Test
    fun foreignNodeWithMatchingIdDoesNotBorrowSceneMatrix() {
        val owned = SceneNode("same-id", SceneNodeType.FLOWER, x = 100f)
        val foreign = SceneNode("same-id", SceneNodeType.FLOWER, x = 400f)
        assertNull(SceneTransform.worldMatrix(scene(listOf(owned)), foreign))
    }

    @Test
    fun cyclicParentChainDoesNotProduceWorldMatrices() {
        val first = SceneNode("first", SceneNodeType.FLOWER, parentId = "second")
        val second = SceneNode("second", SceneNodeType.FLOWER, parentId = "first")
        val matrices = SceneTransform.resolveWorldMatrices(scene(listOf(first, second)))
        assertEquals(0, matrices.size)
        assertNull(SceneTransform.worldMatrix(scene(listOf(first, second)), first))
    }

    @Test
    fun missingParentDoesNotProduceWorldMatrix() {
        val orphan = SceneNode("orphan", SceneNodeType.FLOWER, parentId = "missing-parent")
        assertNull(SceneTransform.worldMatrix(scene(listOf(orphan)), orphan))
    }

    @Test
    fun missingNodeDoesNotProduceWorldMatrix() {
        val present = SceneNode("present", SceneNodeType.FLOWER)
        val absent = SceneNode("absent", SceneNodeType.FLOWER)
        assertNull(SceneTransform.worldMatrix(scene(listOf(present)), absent))
    }

}
