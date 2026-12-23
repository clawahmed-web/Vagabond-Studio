package com.vagabondstudio.app.graphics

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** CPU-side, deterministic geometry builder shared by preview and host unit tests. */
data class ScenePreviewGeometry(
    val triangles: FloatArray,
    val points: FloatArray
)

object ScenePreviewGeometryBuilder {
    private const val STRIDE = 6
    /** Keep each direct GL buffer near 2.4 MB, even for maximum-size imported scenes. */
    const val MAX_VERTICES_PER_BUFFER = 50_001

    fun build(scene: SceneDocument): ScenePreviewGeometry {
        require(scene.validate().isEmpty()) { "Cannot render an invalid scene" }
        val triangles = ArrayList<Float>()
        val points = ArrayList<Float>()

        scene.nodes.filter { it.visible }.forEach { node ->
            when (node.type) {
                SceneNodeType.FLOWER -> appendFlower(triangles, node, scene)
                SceneNodeType.WATER_SURFACE -> appendWater(triangles, node, scene)
                SceneNodeType.ICE_CRYSTAL -> appendIce(triangles, node, scene)
                SceneNodeType.PARTICLE_EMITTER -> appendRadialPoints(points, node, scene, 20, 0.11f)
                SceneNodeType.IMAGE_GLYPH_FIELD -> appendGridPoints(points, node, scene, 5, 5)
                SceneNodeType.POINT_CLOUD -> appendCloudPoints(points, node, scene, 32)
            }
        }
        return ScenePreviewGeometry(triangles.toFloatArray(), points.toFloatArray())
    }

    private fun appendFlower(target: MutableList<Float>, node: SceneNode, scene: SceneDocument) {
        repeat(6) { petal ->
            val angle = petal * (2.0 * PI / 6.0)
            val half = 0.24
            appendTriangle(
                target, node, scene,
                0f, 0f,
                (cos(angle - half) * 0.16).toFloat(), (sin(angle - half) * 0.16).toFloat(),
                (cos(angle + half) * 0.16).toFloat(), (sin(angle + half) * 0.16).toFloat()
            )
        }
    }

    private fun appendWater(target: MutableList<Float>, node: SceneNode, scene: SceneDocument) {
        appendTriangle(target, node, scene, -0.22f, -0.06f, 0.22f, -0.06f, 0.22f, 0.06f)
        appendTriangle(target, node, scene, -0.22f, -0.06f, 0.22f, 0.06f, -0.22f, 0.06f)
    }

    private fun appendIce(target: MutableList<Float>, node: SceneNode, scene: SceneDocument) {
        appendTriangle(target, node, scene, 0f, 0.22f, 0.12f, 0f, 0f, -0.22f)
        appendTriangle(target, node, scene, 0f, 0.22f, 0f, -0.22f, -0.12f, 0f)
        appendTriangle(target, node, scene, -0.12f, 0f, 0f, -0.22f, 0.12f, 0f)
        appendTriangle(target, node, scene, -0.12f, 0f, 0.12f, 0f, 0f, 0.22f)
    }

    private fun appendRadialPoints(
        target: MutableList<Float>, node: SceneNode, scene: SceneDocument, count: Int, radius: Float
    ) {
        repeat(count) { index ->
            val angle = index * (2.0 * PI / count)
            appendPoint(
                target, node, scene,
                (cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat()
            )
        }
    }

    private fun appendGridPoints(
        target: MutableList<Float>, node: SceneNode, scene: SceneDocument, columns: Int, rows: Int
    ) {
        for (y in 0 until rows) for (x in 0 until columns) {
            val localX = (x - (columns - 1) / 2f) * 0.055f
            val localY = (y - (rows - 1) / 2f) * 0.055f
            appendPoint(target, node, scene, localX, localY)
        }
    }

    private fun appendCloudPoints(
        target: MutableList<Float>, node: SceneNode, scene: SceneDocument, count: Int
    ) {
        repeat(count) { index ->
            val angle = index * 2.399963229728653
            val radius = 0.20 * kotlin.math.sqrt((index + 0.5) / count.toDouble())
            appendPoint(
                target, node, scene,
                (cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat()
            )
        }
    }

    private fun appendTriangle(
        target: MutableList<Float>, node: SceneNode, scene: SceneDocument,
        ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float
    ) {
        appendVertex(target, node, scene, ax, ay)
        appendVertex(target, node, scene, bx, by)
        appendVertex(target, node, scene, cx, cy)
    }

    private fun appendPoint(
        target: MutableList<Float>, node: SceneNode, scene: SceneDocument, x: Float, y: Float
    ) = appendVertex(target, node, scene, x, y)

    private fun appendVertex(
        target: MutableList<Float>, node: SceneNode, scene: SceneDocument, localX: Float, localY: Float
    ) {
        if (target.size + STRIDE > MAX_VERTICES_PER_BUFFER * STRIDE) return
        val cosine = cos(node.rotationRadians)
        val sine = sin(node.rotationRadians)
        val rotatedX = (localX * cosine - localY * sine) * node.scale
        val rotatedY = (localX * sine + localY * cosine) * node.scale
        val x = (node.x / scene.width * 2f) + rotatedX
        val y = -(node.y / scene.height * 2f) + rotatedY
        target += x.coerceIn(-4f, 4f)
        target += y.coerceIn(-4f, 4f)
        target += node.red
        target += node.green
        target += node.blue
        target += node.opacity
    }
}
