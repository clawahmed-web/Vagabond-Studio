package com.vagabondstudio.app.graphics

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import kotlin.math.cos
import kotlin.math.sin

/**
 * Resolves validated scene hierarchy into column-major 2D model matrices.
 * Returns null when the node is missing or it/one of its ancestors is hidden.
 */
internal object SceneTransform {
    fun worldMatrix(scene: SceneDocument, node: SceneNode): FloatArray? {
        val nodesById = scene.nodes.associateBy { it.id }
        if (nodesById[node.id] != node) return null

        val chain = ArrayList<SceneNode>()
        val visited = HashSet<String>()
        var current: SceneNode? = node
        while (current != null) {
            if (!visited.add(current.id) || !current.visible) return null
            chain.add(current)
            current = current.parentId?.let(nodesById::get)
        }

        var result = identity()
        for (index in chain.indices.reversed()) {
            result = multiply(result, localMatrix(scene, chain[index]))
        }
        return result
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
