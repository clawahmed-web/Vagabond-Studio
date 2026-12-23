package com.vagabondstudio.app.editor

import com.vagabondstudio.app.model.SceneBlendMode
import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneEditorStateTest {
    private fun emptyScene() = SceneDocument(
        id = "editor-scene",
        name = "Editor test",
        width = 1080,
        height = 1920
    )

    @Test
    fun addNodeCanBeUndoneAndRedone() {
        val initial = SceneEditorState(emptyScene())
        val result = initial.addNode(SceneNode("flower-1", SceneNodeType.FLOWER))
        assertTrue(result is SceneEditOutcome.Applied)

        val edited = (result as SceneEditOutcome.Applied).state
        assertEquals(1, edited.scene.nodes.size)
        assertTrue(edited.canUndo)

        val undone = edited.undo()
        assertTrue(undone.scene.nodes.isEmpty())
        assertTrue(undone.canRedo)

        val redone = undone.redo()
        assertEquals("flower-1", redone.scene.nodes.single().id)
    }

    @Test
    fun duplicateNodeIsRejectedWithoutChangingState() {
        val initial = SceneEditorState(emptyScene())
        val first = (initial.addNode(
            SceneNode("node-1", SceneNodeType.FLOWER)
        ) as SceneEditOutcome.Applied).state

        val result = first.addNode(SceneNode("node-1", SceneNodeType.POINT_CLOUD))
        assertTrue(result is SceneEditOutcome.Rejected)
        assertEquals(1, first.scene.nodes.size)
    }

    @Test
    fun nodeIdsCannotBeChangedByUpdate() {
        val initial = (SceneEditorState(emptyScene()).addNode(
            SceneNode("stable-id", SceneNodeType.FLOWER)
        ) as SceneEditOutcome.Applied).state

        val result = initial.updateNode("stable-id") { it.copy(id = "new-id") }
        assertTrue(result is SceneEditOutcome.Rejected)
        assertEquals("stable-id", initial.scene.nodes.single().id)
    }

    @Test
    fun removingParentAlsoRemovesDescendants() {
        val scene = emptyScene().copy(
            nodes = listOf(
                SceneNode("grandchild", SceneNodeType.IMAGE_GLYPH_FIELD, parentId = "child"),
                SceneNode("child", SceneNodeType.POINT_CLOUD, parentId = "root"),
                SceneNode("root", SceneNodeType.FLOWER),
                SceneNode("unrelated", SceneNodeType.WATER_SURFACE)
            )
        )
        val result = SceneEditorState(scene).removeNode("root")
        assertTrue(result is SceneEditOutcome.Applied)
        val remaining = (result as SceneEditOutcome.Applied).state.scene.nodes.map { it.id }
        assertEquals(listOf("unrelated"), remaining)
    }

    @Test
    fun reorderChangesLayerOrderAndCanBeUndone() {
        val scene = emptyScene().copy(
            nodes = listOf(
                SceneNode("a", SceneNodeType.FLOWER),
                SceneNode("b", SceneNodeType.ICE_CRYSTAL),
                SceneNode("c", SceneNodeType.POINT_CLOUD)
            )
        )
        val initial = SceneEditorState(scene)
        val result = initial.reorderNode("c", 0)
        assertTrue(result is SceneEditOutcome.Applied)
        val edited = (result as SceneEditOutcome.Applied).state
        assertEquals(listOf("c", "a", "b"), edited.scene.nodes.map { it.id })
        assertEquals(listOf("a", "b", "c"), edited.undo().scene.nodes.map { it.id })
    }

    @Test
    fun transformAndOpacityPropertiesUpdateAndRejectInvalidValues() {
        val initial = (SceneEditorState(emptyScene()).addNode(
            SceneNode("editable", SceneNodeType.FLOWER)
        ) as SceneEditOutcome.Applied).state

        val transformed = initial.updateNode("editable") {
            it.copy(x = 120f, y = -80f, scale = 1.5f, rotationRadians = 0.75f, opacity = 0.4f)
        }
        assertTrue(transformed is SceneEditOutcome.Applied)
        val transformedState = (transformed as SceneEditOutcome.Applied).state
        val node = transformedState.scene.nodes.single()
        assertEquals(120f, node.x)
        assertEquals(-80f, node.y)
        assertEquals(1.5f, node.scale)
        assertEquals(0.75f, node.rotationRadians)
        assertEquals(0.4f, node.opacity)

        val invalid = transformedState.updateNode("editable") { it.copy(scale = 0f) }
        assertTrue(invalid is SceneEditOutcome.Rejected)
        assertEquals(1.5f, node.scale)
    }

    @Test
    fun layerTintCanBeEditedAndUndoRestoresPreviousColor() {
        val initial = (SceneEditorState(emptyScene()).addNode(
            SceneNode("tint-node", SceneNodeType.ICE_CRYSTAL)
        ) as SceneEditOutcome.Applied).state

        val tinted = initial.updateNode("tint-node") {
            it.copy(tintRed = 0.2f, tintGreen = 0.6f, tintBlue = 0.9f, blendMode = SceneBlendMode.ADDITIVE, effectIntensity = 0.9f, effectSpeed = 3f)
        }
        assertTrue(tinted is SceneEditOutcome.Applied)
        val tintedState = (tinted as SceneEditOutcome.Applied).state
        val node = tintedState.scene.nodes.single()
        assertEquals(0.2f, node.tintRed)
        assertEquals(0.6f, node.tintGreen)
        assertEquals(0.9f, node.tintBlue)
        assertEquals(SceneBlendMode.ADDITIVE, node.blendMode)
        assertEquals(0.9f, node.effectIntensity)
        assertEquals(3f, node.effectSpeed)

        val restored = tintedState.undo().scene.nodes.single()
        assertEquals(1f, restored.tintRed)
        assertEquals(1f, restored.tintGreen)
        assertEquals(1f, restored.tintBlue)
        assertEquals(SceneBlendMode.NORMAL, restored.blendMode)
        assertEquals(0.5f, restored.effectIntensity)
        assertEquals(1f, restored.effectSpeed)
    }

    @Test
    fun newEditClearsRedoHistory() {
        val initial = SceneEditorState(emptyScene())
        val first = (initial.addNode(
            SceneNode("one", SceneNodeType.FLOWER)
        ) as SceneEditOutcome.Applied).state
        val undone = first.undo()
        assertTrue(undone.canRedo)

        val next = (undone.addNode(
            SceneNode("two", SceneNodeType.ICE_CRYSTAL)
        ) as SceneEditOutcome.Applied).state
        assertFalse(next.canRedo)
        assertEquals(listOf("two"), next.scene.nodes.map { it.id })
    }
}
