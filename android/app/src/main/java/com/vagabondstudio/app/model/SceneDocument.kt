package com.vagabondstudio.app.model

/**
 * Versioned scene document. Imported documents must pass validation before reaching the renderer.
 */
data class SceneDocument(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val id: String,
    val name: String,
    val width: Int,
    val height: Int,
    val nodes: List<SceneNode> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val MAX_NODES = 10_000
        const val MAX_DIMENSION = 8_192
        private const val VISITING: Byte = 1
        private const val VISITED: Byte = 2
    }

    fun validate(): List<String> = buildList {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) add("Unsupported scene schema version")
        if (id.isBlank()) add("Scene id must not be blank")
        if (name.isBlank()) add("Scene name must not be blank")
        if (width !in 1..MAX_DIMENSION) add("Scene width is outside the supported range")
        if (height !in 1..MAX_DIMENSION) add("Scene height is outside the supported range")
        if (nodes.size > MAX_NODES) add("Scene exceeds the node limit")

        val nodeById = nodes.associateBy { it.id }
        if (nodeById.size != nodes.size) add("Scene node ids must be unique")

        nodes.forEachIndexed { index, node ->
            if (node.id.isBlank()) add("Node $index has a blank id")
            if (node.opacity !in 0f..1f || !node.opacity.isFinite()) {
                add("Node $index opacity must be between 0 and 1")
            }
            if (!node.x.isFinite() || !node.y.isFinite() ||
                !node.scale.isFinite() || !node.rotationRadians.isFinite()
            ) add("Node $index contains a non-finite transform")
            if (node.scale !in 0.01f..100f) add("Node $index scale is outside the supported range")
            if (!node.red.isFinite() || node.red !in 0f..1f ||
                !node.green.isFinite() || node.green !in 0f..1f ||
                !node.blue.isFinite() || node.blue !in 0f..1f
            ) add("Node $index color channels must be between 0 and 1")
            if (node.parentId != null && node.parentId !in nodeById) {
                add("Node $index references a missing parent")
            }
        }

        // Each node has at most one parent. A tri-state walk visits every node at most
        // twice, avoiding the previous O(n²) repeated-parent-chain scan on deep scenes.
        val visitState = HashMap<String, Byte>(nodeById.size)
        nodes.forEach { start ->
            if (visitState[start.id] == VISITED) return@forEach
            val path = ArrayList<String>()
            var current: SceneNode? = start
            var cycleFound = false
            while (current != null) {
                when (visitState[current.id]) {
                    VISITING -> {
                        cycleFound = true
                        break
                    }
                    VISITED -> break
                    else -> {
                        visitState[current.id] = VISITING
                        path += current.id
                        current = current.parentId?.let(nodeById::get)
                    }
                }
            }
            path.forEach { visitState[it] = VISITED }
            if (cycleFound) add("Scene hierarchy contains a cycle")
        }
    }
}

data class SceneNode(
    val id: String,
    val type: SceneNodeType,
    val parentId: String? = null,
    val x: Float = 0f,
    val y: Float = 0f,
    val scale: Float = 1f,
    val rotationRadians: Float = 0f,
    val opacity: Float = 1f,
    val visible: Boolean = true,
    val red: Float = 1f,
    val green: Float = 1f,
    val blue: Float = 1f
)

enum class SceneNodeType {
    PARTICLE_EMITTER,
    FLOWER,
    WATER_SURFACE,
    ICE_CRYSTAL,
    IMAGE_GLYPH_FIELD,
    POINT_CLOUD
}
