package com.vagabondstudio.app.model

/**
 * Versioned scene document for the first editor milestones.
 * Imported documents must pass validation before they reach the renderer.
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
            if (listOf(node.tintRed, node.tintGreen, node.tintBlue).any { !it.isFinite() || it !in 0f..1f }) {
                add("Node $index tint channels must be between 0 and 1")
            }
            if (!node.effectIntensity.isFinite() || node.effectIntensity !in 0f..1f) {
                add("Node $index effect intensity must be between 0 and 1")
            }
            if (!node.effectSpeed.isFinite() || node.effectSpeed !in 0f..4f) {
                add("Node $index effect speed must be between 0 and 4")
            }
            if (!node.emissionRate.isFinite() || node.emissionRate !in 0f..20_000f) {
                add("Node $index emission rate must be between 0 and 20000")
            }
            if (!node.lifetimeMin.isFinite() || node.lifetimeMin !in 0.02f..120f ||
                !node.lifetimeMax.isFinite() || node.lifetimeMax !in node.lifetimeMin..120f
            ) add("Node $index particle lifetime range is invalid")
            if (!node.speedMin.isFinite() || node.speedMin !in 0f..100_000f ||
                !node.speedMax.isFinite() || node.speedMax !in node.speedMin..100_000f
            ) add("Node $index particle speed range is invalid")
            if (!node.directionRadians.isFinite() ||
                !node.spreadRadians.isFinite() || node.spreadRadians !in 0f..6.2831855f
            ) add("Node $index particle direction or spread is invalid")
            if (!node.x.isFinite() || !node.y.isFinite() ||
                !node.scale.isFinite() || !node.rotationRadians.isFinite()
            ) {
                add("Node $index contains a non-finite transform")
            }
            if (node.scale <= 0f) add("Node $index scale must be positive")
            if (node.parentId != null && node.parentId !in nodeById) {
                add("Node $index references a missing parent")
            }
        }

        // Walk each parent chain. The visited set makes malformed cyclic imports bounded.
        nodes.forEach { start ->
            val visited = mutableSetOf<String>()
            var current: SceneNode? = start
            while (true) {
                val node = current ?: break
                val parentId = node.parentId ?: break
                if (!visited.add(node.id)) {
                    add("Scene hierarchy contains a cycle")
                    break
                }
                current = nodeById[parentId]
            }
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
    val tintRed: Float = 1f,
    val tintGreen: Float = 1f,
    val tintBlue: Float = 1f,
    val blendMode: SceneBlendMode = SceneBlendMode.NORMAL,
    val effectIntensity: Float = 0.5f,
    val effectSpeed: Float = 1f,
    val emissionRate: Float = 90f,
    val lifetimeMin: Float = 0.8f,
    val lifetimeMax: Float = 2.4f,
    val speedMin: Float = 0.12f,
    val speedMax: Float = 0.48f,
    val directionRadians: Float = -1.5707964f,
    val spreadRadians: Float = 6.2831855f
)

enum class SceneBlendMode {
    NORMAL,
    MULTIPLY,
    ADDITIVE
}

enum class SceneNodeType {
    PARTICLE_EMITTER,
    FLOWER,
    WATER_SURFACE,
    ICE_CRYSTAL,
    IMAGE_GLYPH_FIELD,
    POINT_CLOUD
}
