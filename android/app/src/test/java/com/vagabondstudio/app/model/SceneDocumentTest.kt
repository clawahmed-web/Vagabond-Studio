package com.vagabondstudio.app.model

import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class SceneDocumentTest {
    @Test
    fun acceptsValidEmptyScene() {
        val scene = SceneDocument(
            id = "scene-1",
            name = "Untitled",
            width = 1080,
            height = 1920
        )
        assertTrue(scene.validate().isEmpty())
    }

    @Test
    fun rejectsDuplicateNodeIds() {
        val node = SceneNode(id = "same", type = SceneNodeType.POINT_CLOUD)
        val scene = SceneDocument(
            id = "scene-2",
            name = "Duplicate IDs",
            width = 1080,
            height = 1920,
            nodes = listOf(node, node)
        )
        assertTrue(scene.validate().any { it.contains("unique") })
    }

    @Test
    fun rejectsNonFiniteAndInvalidOpacity() {
        val scene = SceneDocument(
            id = "scene-3",
            name = "Invalid transforms",
            width = 1080,
            height = 1920,
            nodes = listOf(
                SceneNode(
                    id = "node-1",
                    type = SceneNodeType.FLOWER,
                    x = Float.NaN,
                    opacity = 1.5f
                )
            )
        )
        val errors = scene.validate()
        assertFalse(errors.isEmpty())
        assertTrue(errors.any { it.contains("non-finite") })
        assertTrue(errors.any { it.contains("opacity") })
    }
}
