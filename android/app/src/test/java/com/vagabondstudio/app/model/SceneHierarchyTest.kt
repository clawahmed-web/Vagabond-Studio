package com.vagabondstudio.app.model

import org.junit.Assert.assertTrue
import org.junit.Test

class SceneHierarchyTest {
    @Test
    fun acceptsValidParentChildHierarchy() {
        val scene = SceneDocument(
            id = "hierarchy",
            name = "Hierarchy",
            width = 720,
            height = 1280,
            nodes = listOf(
                SceneNode(id = "root", type = SceneNodeType.FLOWER),
                SceneNode(id = "petal", type = SceneNodeType.FLOWER, parentId = "root")
            )
        )
        assertTrue(scene.validate().isEmpty())
    }

    @Test
    fun rejectsMissingParent() {
        val scene = SceneDocument(
            id = "missing-parent",
            name = "Missing parent",
            width = 720,
            height = 1280,
            nodes = listOf(
                SceneNode(id = "child", type = SceneNodeType.POINT_CLOUD, parentId = "unknown")
            )
        )
        assertTrue(scene.validate().any { it.contains("parent") })
    }

    @Test
    fun rejectsParentCycles() {
        val scene = SceneDocument(
            id = "cycle",
            name = "Cycle",
            width = 720,
            height = 1280,
            nodes = listOf(
                SceneNode(id = "a", type = SceneNodeType.FLOWER, parentId = "b"),
                SceneNode(id = "b", type = SceneNodeType.FLOWER, parentId = "a")
            )
        )
        assertTrue(scene.validate().any { it.contains("cycle") })
    }
}
