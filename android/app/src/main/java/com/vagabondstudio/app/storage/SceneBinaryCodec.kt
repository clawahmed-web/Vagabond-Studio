package com.vagabondstudio.app.storage

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.MessageDigest

/**
 * Bounded, versioned binary scene format.
 *
 * The payload is length-prefixed and SHA-256 checked before any scene object is created.
 * This deliberately avoids executing imported code or loading arbitrary object graphs.
 */
object SceneBinaryCodec {
    private const val MAGIC = 0x56475331 // VGS1
    private const val FORMAT_VERSION = 1
    private const val DIGEST_BYTES = 32
    private const val HEADER_BYTES = 4 + 2 + 4 + DIGEST_BYTES
    const val MAX_FILE_BYTES = 8 * 1024 * 1024
    private const val MAX_STRING_BYTES = 4 * 1024
    private const val MAX_NODES = SceneDocument.MAX_NODES

    fun encode(scene: SceneDocument): ByteArray {
        val errors = scene.validate()
        require(errors.isEmpty()) { "Invalid scene: ${errors.joinToString("; ")}" }

        val estimatedPayloadBytes = 24L +
            encodedStringSize(scene.id) + encodedStringSize(scene.name) +
            scene.nodes.sumOf { node ->
                encodedStringSize(node.id) + encodedStringSize(node.type.name) + 22L +
                    (node.parentId?.let(::encodedStringSize) ?: 0L)
            }
        require(estimatedPayloadBytes + HEADER_BYTES <= MAX_FILE_BYTES) {
            "Scene file exceeds the maximum size"
        }

        val payloadBytes = ByteArrayOutputStream(estimatedPayloadBytes.toInt())
        DataOutputStream(payloadBytes).use { output ->
            output.writeInt(scene.schemaVersion)
            writeString(output, scene.id)
            writeString(output, scene.name)
            output.writeInt(scene.width)
            output.writeInt(scene.height)
            output.writeInt(scene.nodes.size)
            scene.nodes.forEach { node ->
                writeString(output, node.id)
                writeString(output, node.type.name)
                output.writeBoolean(node.parentId != null)
                node.parentId?.let { writeString(output, it) }
                output.writeFloat(node.x)
                output.writeFloat(node.y)
                output.writeFloat(node.scale)
                output.writeFloat(node.rotationRadians)
                output.writeFloat(node.opacity)
                output.writeBoolean(node.visible)
            }
        }

        val payload = payloadBytes.toByteArray()
        val totalSize = HEADER_BYTES.toLong() + payload.size
        require(totalSize <= MAX_FILE_BYTES) { "Scene file exceeds the maximum size" }
        val digest = MessageDigest.getInstance("SHA-256").digest(payload)

        val fileBytes = ByteArrayOutputStream(totalSize.toInt())
        DataOutputStream(fileBytes).use { output ->
            output.writeInt(MAGIC)
            output.writeShort(FORMAT_VERSION)
            output.writeInt(payload.size)
            output.write(digest)
            output.write(payload)
        }
        return fileBytes.toByteArray()
    }

    fun decode(bytes: ByteArray): SceneDocument {
        require(bytes.size in HEADER_BYTES..MAX_FILE_BYTES) { "Scene file size is invalid" }
        val input = DataInputStream(ByteArrayInputStream(bytes))
        require(input.readInt() == MAGIC) { "Unrecognized scene file" }
        require(input.readUnsignedShort() == FORMAT_VERSION) { "Unsupported file format version" }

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

        val payloadInput = DataInputStream(ByteArrayInputStream(payload))
        val schemaVersion = payloadInput.readInt()
        val id = readString(payloadInput)
        val name = readString(payloadInput)
        val width = payloadInput.readInt()
        val height = payloadInput.readInt()
        val nodeCount = payloadInput.readInt()
        require(nodeCount in 0..MAX_NODES) { "Scene node count is outside the supported range" }

        val nodes = ArrayList<SceneNode>(nodeCount)
        repeat(nodeCount) {
            val nodeId = readString(payloadInput)
            val typeName = readString(payloadInput)
            val type = SceneNodeType.values().firstOrNull { it.name == typeName }
                ?: throw IllegalArgumentException("Unknown scene node type")
            val parentId = if (payloadInput.readBoolean()) readString(payloadInput) else null
            nodes += SceneNode(
                id = nodeId,
                type = type,
                parentId = parentId,
                x = payloadInput.readFloat(),
                y = payloadInput.readFloat(),
                scale = payloadInput.readFloat(),
                rotationRadians = payloadInput.readFloat(),
                opacity = payloadInput.readFloat(),
                visible = payloadInput.readBoolean()
            )
        }
        require(payloadInput.available() == 0) { "Unexpected trailing scene payload" }

        val scene = SceneDocument(
            schemaVersion = schemaVersion,
            id = id,
            name = name,
            width = width,
            height = height,
            nodes = nodes
        )
        val errors = scene.validate()
        require(errors.isEmpty()) { "Decoded scene is invalid: ${errors.joinToString("; ")}" }
        return scene
    }

    private fun encodedStringSize(value: String): Long {
        val size = value.toByteArray(Charsets.UTF_8).size
        require(size <= MAX_STRING_BYTES) { "Scene text field is too large" }
        return 4L + size
    }

    private fun writeString(output: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        require(bytes.size <= MAX_STRING_BYTES) { "Scene text field is too large" }
        output.writeInt(bytes.size)
        output.write(bytes)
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
