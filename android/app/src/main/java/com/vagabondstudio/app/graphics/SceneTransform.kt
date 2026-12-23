package com.vagabondstudio.app.graphics

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import kotlin.math.cos
import kotlin.math.sin

/**
 * Resolves a scene hierarchy into column-major 2D model matrices.
 * Resolving a complete frame is linear in node count and avoids rebuilding the ID map per layer.
 */
internal object SceneTransform {
    fun worldMatrix(scene: SceneDocument, node: SceneNode): FloatArray? {
        // A matching ID is not sufficient: callers must pass the actual node owned by this scene.
        if (scene.nodes.none { it === node }) return null
        return resolveWorldMatrices(scene)[node.id]
    }

    /**
     * Builds all visible world matrices in one pass over parent chains.
     * Results are memoized for the duration of this call; hidden or cyclic chains are omitted.
     */
    fun resolveWorldMatrices(scene: SceneDocument): Map<String, FloatArray> {
        val nodesById = scene.nodes.associateBy { it.id }
        val world = HashMap<String, FloatArray>(scene.nodes.size)
        val hidden = HashSet<String>()
        val invalid = HashSet<String>()

        for (start in scene.nodes) {
            if (start.id in world || start.id in hidden || start.id in invalid) continue

            val chain = ArrayList<SceneNode>()
            val visited = HashSet<String>()
            var current: SceneNode? = start
            var parentMatrix: FloatArray? = null
            var blocked = false
            var cycle = false

            while (current != null) {
                val id = current.id
                if (id in world) {
                    parentMatrix = world[id]
                    break
                }
                if (id in hidden || id in invalid || !current.visible) {
                    blocked = true
                    break
                }
                if (!visited.add(id)) {
                    cycle = true
                    break
                }
                chain.add(current)
                val parentId = current.parentId
                if (parentId == null) {
                    parentMatrix = identity()
                    break
                }
                current = nodesById[parentId]
                if (current == null) {
                    blocked = true
                    break
                }
            }

            if (blocked || cycle) {
                val target = if (cycle) invalid else hidden
                chain.forEach { target.add(it.id) }
                continue
            }

            for (index in chain.indices.reversed()) {
                val node = chain[index]
                val parent = parentMatrix ?: identity()
                val matrix = multiply(parent, localMatrix(scene, node))
                world[node.id] = matrix
                parentMatrix = matrix
            }
        }
        return world
    }

    private fun localMatrix(scene: SceneDocument, node: SceneNode): FloatArray {
        val scale = node.scale
        val cosine = cos(node.rotationRadians)
        val sine = sin(node.rotationRadians)
        val translateX = node.x / (scene.width / 2f)
        val translateY = node.y / (scene.height / 2f)
        return floatArrayOf(
            cosine * scale, sine * scale, 0f, 0f,
            -sine * scale, cosine * scale, 0f, 0f,
            0f, 0f, 1f, 0f,
            translateX, translateY, 0f, 1f
        )
    }

    /** Column-major 4x4 multiplication: left * right. */
    private fun multiply(left: FloatArray, right: FloatArray): FloatArray {
        val result = FloatArray(16)
        for (column in 0..3) {
            for (row in 0..3) {
                var value = 0f
                for (index in 0..3) {
                    value += left[index * 4 + row] * right[column * 4 + index]
                }
                result[column * 4 + row] = value
            }
        }
        return result
    }

    private fun identity() = floatArrayOf(
        1f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f,
        0f, 0f, 1f, 0f,
        0f, 0f, 0f, 1f
    )
}
