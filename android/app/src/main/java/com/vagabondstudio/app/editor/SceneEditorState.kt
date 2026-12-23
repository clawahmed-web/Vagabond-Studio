package com.vagabondstudio.app.editor

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import java.util.ArrayDeque

sealed interface SceneEditOutcome {
    data class Applied(val state: SceneEditorState) : SceneEditOutcome
    data class Rejected(val errors: List<String>) : SceneEditOutcome
}

/**
 * Immutable scene-editing state with bounded snapshot undo/redo.
 * This domain layer does not depend on Compose and can be used by UI, import and tests.
 */
data class SceneEditorState(
    val scene: SceneDocument,
    private val undoHistory: List<SceneDocument> = emptyList(),
    private val redoHistory: List<SceneDocument> = emptyList()
) {
    val canUndo: Boolean get() = undoHistory.isNotEmpty()
    val canRedo: Boolean get() = redoHistory.isNotEmpty()

    fun addNode(node: SceneNode): SceneEditOutcome =
        applyCandidate(scene.copy(nodes = scene.nodes + node))

    fun updateNode(nodeId: String, transform: (SceneNode) -> SceneNode): SceneEditOutcome {
        if (scene.nodes.none { it.id == nodeId }) {
            return SceneEditOutcome.Rejected(listOf("Node does not exist"))
        }
        val original = scene.nodes.first { it.id == nodeId }
        val transformed = transform(original)
        if (transformed.id != original.id) {
            return SceneEditOutcome.Rejected(listOf("Node ids are immutable"))
        }
        val updated = scene.nodes.map { node ->
            if (node.id == nodeId) transformed else node
        }
        return applyCandidate(scene.copy(nodes = updated))
    }

    /**
     * Removing a parent also removes all descendants so the document never keeps dangling links.
     */
    fun removeNode(nodeId: String): SceneEditOutcome {
        if (scene.nodes.none { it.id == nodeId }) {
            return SceneEditOutcome.Rejected(listOf("Node does not exist"))
        }

        val childrenByParent = scene.nodes
            .mapNotNull { node -> node.parentId?.let { parentId -> parentId to node } }
            .groupBy({ it.first }, { it.second })
        val removedIds = mutableSetOf(nodeId)
        val pending = ArrayDeque<String>()
        pending.addLast(nodeId)

        while (pending.isNotEmpty()) {
            val parentId = pending.removeFirst()
            childrenByParent[parentId].orEmpty().forEach { child ->
                if (removedIds.add(child.id)) pending.addLast(child.id)
            }
        }

        return applyCandidate(scene.copy(nodes = scene.nodes.filterNot { it.id in removedIds }))
    }

    fun reorderNode(nodeId: String, destinationIndex: Int): SceneEditOutcome {
        val sourceIndex = scene.nodes.indexOfFirst { it.id == nodeId }
        if (sourceIndex < 0) return SceneEditOutcome.Rejected(listOf("Node does not exist"))
        if (destinationIndex !in scene.nodes.indices) {
            return SceneEditOutcome.Rejected(listOf("Destination index is outside the layer list"))
        }
        if (sourceIndex == destinationIndex) return SceneEditOutcome.Applied(this)

        val reordered = scene.nodes.toMutableList()
        val node = reordered.removeAt(sourceIndex)
        reordered.add(destinationIndex, node)
        return applyCandidate(scene.copy(nodes = reordered))
    }

    fun undo(): SceneEditorState {
        if (undoHistory.isEmpty()) return this
        val previous = undoHistory.last()
        return copy(
            scene = previous,
            undoHistory = undoHistory.dropLast(1),
            redoHistory = (redoHistory + scene).takeLast(MAX_HISTORY)
        )
    }

    fun redo(): SceneEditorState {
        if (redoHistory.isEmpty()) return this
        val next = redoHistory.last()
        return copy(
            scene = next,
            undoHistory = (undoHistory + scene).takeLast(MAX_HISTORY),
            redoHistory = redoHistory.dropLast(1)
        )
    }

    private fun applyCandidate(candidate: SceneDocument): SceneEditOutcome {
        val errors = candidate.validate()
        if (errors.isNotEmpty()) return SceneEditOutcome.Rejected(errors)
        return SceneEditOutcome.Applied(
            copy(
                scene = candidate,
                undoHistory = (undoHistory + scene).takeLast(MAX_HISTORY),
                redoHistory = emptyList()
            )
        )
    }

    companion object {
        const val MAX_HISTORY = 50
    }
}
