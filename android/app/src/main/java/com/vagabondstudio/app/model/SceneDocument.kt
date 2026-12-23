package com.vagabondstudio.app.model

/**
 * Minimal versioned scene document for the first native editor milestones.
 * Rendering components will be added through schema migrations, not arbitrary scripts.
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
        if (nodes.map { it.id }.toSet().size != nodes.size) add("Scene node ids must be unique")
        nodes.forEachIndexed { index, node ->
            if (node.id.isBlank()) add("Node $index has a blank id")
            if (node.opacity !in 0f..1f) add("Node $index opacity must be between 0 and 1")
            if (!node.x.isFinite() || !node.y.isFinite() || !node.scale.isFinite()) {
                add("Node $index contains a non-finite transform")
            }
            if (node.scale <= 0f) add("Node $index scale must be positive")
        }
    }
}

data class SceneNode(
    val id: String,
    val type: SceneNodeType,
    val x: Float = 0f,
    val y: Float = 0f,
    val scale: Float = 1f,
    val opacity: Float = 1f,
    val visible: Boolean = true
)

enum class SceneNodeType {
    PARTICLE_EMITTER,
    FLOWER,
    WATER_SURFACE,
    ICE_CRYSTAL,
    IMAGE_GLYPH_FIELD,
    POINT_CLOUD
}
