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
    fun rejectsMissingParentReference() {
        val scene = SceneDocument(
            id = "scene-parent",
            name = "Missing parent",
            width = 640,
            height = 640,
            nodes = listOf(
                SceneNode(
                    id = "child",
                    type = SceneNodeType.FLOWER,
                    parentId = "does-not-exist"
                )
            )
        )
        assertTrue(scene.validate().any { it.contains("missing parent") })
    }

    @Test
    fun rejectsCyclicHierarchy() {
        val scene = SceneDocument(
            id = "scene-cycle",
            name = "Cycle",
            width = 640,
            height = 640,
            nodes = listOf(
                SceneNode(id = "a", type = SceneNodeType.FLOWER, parentId = "b"),
                SceneNode(id = "b", type = SceneNodeType.POINT_CLOUD, parentId = "a")
            )
        )
        assertTrue(scene.validate().any { it.contains("cycle") })
    }

    @Test
    fun validatesMaximumDepthHierarchyWithoutRecursiveTraversal() {
        val nodes = (0 until SceneDocument.MAX_NODES).map { index ->
            SceneNode(
                id = "node-$index",
                type = SceneNodeType.FLOWER,
                parentId = if (index == 0) null else "node-${index - 1}"
            )
        }
        val scene = SceneDocument(
            id = "deep-scene", name = "Deep hierarchy",
            width = 1080, height = 1920, nodes = nodes
        )
        assertTrue(scene.validate().isEmpty())
    }

    @Test
    fun rejectsUnsupportedSchemaAndOversizedDimensions() {
        val scene = SceneDocument(
            schemaVersion = 99,
            id = "scene-future",
            name = "Future schema",
            width = 9_000,
            height = 640
        )
        val errors = scene.validate()
        assertTrue(errors.any { it.contains("schema") })
        assertTrue(errors.any { it.contains("width") })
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
