package com.vagabondstudio.app.storage

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.MessageDigest

/** Bounded versioned project codec. V1 files remain readable; V2 adds editable node colors. */
object SceneBinaryCodec {
    private const val MAGIC = 0x56475331
    private const val FORMAT_VERSION = 2
    private const val LEGACY_FORMAT_VERSION = 1
    private const val DIGEST_BYTES = 32
    private const val HEADER_BYTES = 4 + 2 + 4 + DIGEST_BYTES
    const val MAX_FILE_BYTES = 8 * 1024 * 1024
    private const val MAX_STRING_BYTES = 4 * 1024
    private const val MAX_NODES = SceneDocument.MAX_NODES

    fun encode(scene: SceneDocument): ByteArray {
        require(scene.validate().isEmpty()) {
            "Invalid scene: ${scene.validate().joinToString("; ")}"
        }
        val estimated = 24L + encodedStringSize(scene.id) + encodedStringSize(scene.name) +
            scene.nodes.sumOf { node ->
                encodedStringSize(node.id) + encodedStringSize(node.type.name) + 38L +
                    (node.parentId?.let(::encodedStringSize) ?: 0L)
            }
        require(estimated + HEADER_BYTES <= MAX_FILE_BYTES) { "Scene file exceeds the maximum size" }

        val payloadBytes = ByteArrayOutputStream(estimated.toInt())
        DataOutputStream(payloadBytes).use { out ->
            out.writeInt(scene.schemaVersion)
            writeString(out, scene.id)
            writeString(out, scene.name)
            out.writeInt(scene.width)
            out.writeInt(scene.height)
            out.writeInt(scene.nodes.size)
            scene.nodes.forEach { node ->
                writeString(out, node.id)
                writeString(out, node.type.name)
                out.writeBoolean(node.parentId != null)
                node.parentId?.let { writeString(out, it) }
                out.writeFloat(node.x)
                out.writeFloat(node.y)
                out.writeFloat(node.scale)
                out.writeFloat(node.rotationRadians)
                out.writeFloat(node.opacity)
                out.writeBoolean(node.visible)
                out.writeFloat(node.red)
                out.writeFloat(node.green)
                out.writeFloat(node.blue)
            }
        }
        val payload = payloadBytes.toByteArray()
        val digest = MessageDigest.getInstance("SHA-256").digest(payload)
        val result = ByteArrayOutputStream(HEADER_BYTES + payload.size)
        DataOutputStream(result).use { out ->
            out.writeInt(MAGIC)
            out.writeShort(FORMAT_VERSION)
            out.writeInt(payload.size)
            out.write(digest)
            out.write(payload)
        }
        return result.toByteArray()
    }

    fun decode(bytes: ByteArray): SceneDocument {
        require(bytes.size in HEADER_BYTES..MAX_FILE_BYTES) { "Scene file size is invalid" }
        val input = DataInputStream(ByteArrayInputStream(bytes))
        require(input.readInt() == MAGIC) { "Unrecognized scene file" }
        val format = input.readUnsignedShort()
        require(format == LEGACY_FORMAT_VERSION || format == FORMAT_VERSION) {
            "Unsupported file format version"
        }
        val payloadSize = input.readInt()
        require(payloadSize >= 0 && payloadSize == bytes.size - HEADER_BYTES) {
            "Scene payload length is invalid"
        }
        val expectedDigest = ByteArray(DIGEST_BYTES)
        input.readFully(expectedDigest)
        val payload = ByteArray(payloadSize)
        input.readFully(payload)
        require(input.available() == 0) { "Unexpected trailing scene data" }
        val actualDigest = MessageDigest.getInstance("SHA-256").digest(payload)
        require(MessageDigest.isEqual(expectedDigest, actualDigest)) { "Scene file checksum failed" }

        val data = DataInputStream(ByteArrayInputStream(payload))
        val schema = data.readInt()
        val id = readString(data)
        val name = readString(data)
        val width = data.readInt()
        val height = data.readInt()
        val count = data.readInt()
        require(count in 0..MAX_NODES) { "Scene node count is outside the supported range" }
        val nodes = ArrayList<SceneNode>(count)
        repeat(count) {
            val nodeId = readString(data)
            val typeName = readString(data)
            val type = SceneNodeType.values().firstOrNull { it.name == typeName }
                ?: throw IllegalArgumentException("Unknown scene node type")
            val parent = if (data.readBoolean()) readString(data) else null
            val x = data.readFloat()
            val y = data.readFloat()
            val scale = data.readFloat()
            val rotation = data.readFloat()
            val opacity = data.readFloat()
            val visible = data.readBoolean()
            val red = if (format >= FORMAT_VERSION) data.readFloat() else 1f
            val green = if (format >= FORMAT_VERSION) data.readFloat() else 1f
            val blue = if (format >= FORMAT_VERSION) data.readFloat() else 1f
            nodes += SceneNode(
                id = nodeId, type = type, parentId = parent, x = x, y = y,
                scale = scale, rotationRadians = rotation, opacity = opacity,
                visible = visible, red = red, green = green, blue = blue
            )
        }
        require(data.available() == 0) { "Unexpected trailing scene payload" }
        val scene = SceneDocument(schema, id, name, width, height, nodes)
        require(scene.validate().isEmpty()) {
            "Decoded scene is invalid: ${scene.validate().joinToString("; ")}"
        }
        return scene
    }

    private fun encodedStringSize(value: String): Long {
        val size = value.toByteArray(Charsets.UTF_8).size
        require(size <= MAX_STRING_BYTES) { "Scene text field is too large" }
        return 4L + size
    }

    private fun writeString(out: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        require(bytes.size <= MAX_STRING_BYTES) { "Scene text field is too large" }
        out.writeInt(bytes.size)
        out.write(bytes)
    }

    private fun readString(input: DataInputStream): String {
        val size = input.readInt()
        require(size in 0..MAX_STRING_BYTES && size <= input.available()) {
            "Scene text field length is invalid"
        }
        val bytes = ByteArray(size)
        input.readFully(bytes)
        return bytes.toString(Charsets.UTF_8)
    }
}
