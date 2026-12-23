package com.vagabondstudio.app.storage

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.zip.CRC32

/**
 * Versioned, bounded, app-private scene storage.
 *
 * Writes are staged in the same directory and atomically renamed into place. A failed write
 * therefore leaves the previous valid project untouched. The file name is derived from a
 * SHA-256 digest of the scene ID so imported IDs can never become paths.
 */
class SceneProjectStore(private val directory: File) {

    fun save(scene: SceneDocument) {
        val errors = scene.validate()
        require(errors.isEmpty()) { "Scene is invalid: ${errors.joinToString("; ")}" }
        validateStringSize(scene.id, MAX_SCENE_ID_BYTES, "Scene id")
        validateStringSize(scene.name, MAX_SCENE_NAME_BYTES, "Scene name")
        scene.nodes.forEach { node ->
            validateStringSize(node.id, MAX_NODE_ID_BYTES, "Node id")
            node.parentId?.let { validateStringSize(it, MAX_NODE_ID_BYTES, "Parent id") }
        }

        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Unable to create project storage directory")
        }
        if (!directory.isDirectory) throw IOException("Project storage path is not a directory")

        val payload = encodeScene(scene)
        if (payload.size > MAX_PAYLOAD_BYTES) throw IOException("Scene exceeds the storage size limit")

        val checksum = CRC32().apply { update(payload) }.value
        val destination = fileFor(scene.id)
        // Never replace an existing project unless its current contents are readable and valid.
        // This protects a recoverable/corrupt file from accidental overwrite by a later save call.
        if (destination.exists()) {
            load(scene.id) ?: throw IOException("Existing project disappeared before replacement")
        }
        val temporary = File.createTempFile(destination.name, ".pending", directory)

        try {
            FileOutputStream(temporary).use { fileOutput ->
                val output = DataOutputStream(fileOutput)
                output.writeInt(MAGIC)
                output.writeInt(FORMAT_VERSION)
                output.writeInt(payload.size)
                output.writeLong(checksum)
                output.write(payload)
                output.flush()
                fileOutput.fd.sync()
            }

            try {
                Files.move(
                    temporary.toPath(),
                    destination.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                )
            } catch (unsupported: AtomicMoveNotSupportedException) {
                throw IOException("Storage does not support atomic project replacement", unsupported)
            }
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    /**
     * Returns null only when the requested project does not exist.
     * Corrupt, unsupported or invalid files fail explicitly rather than being silently ignored.
     */
    fun load(sceneId: String): SceneDocument? {
        require(sceneId.isNotBlank()) { "Scene id must not be blank" }
        val source = fileFor(sceneId)
        if (!source.exists()) return null
        if (!source.isFile || source.length() !in HEADER_BYTES.toLong()..(MAX_FILE_BYTES).toLong()) {
            throw IOException("Project file size or type is invalid")
        }

        var storedVersion = FORMAT_VERSION
        val payload = FileInputStream(source).use { fileInput ->
            DataInputStream(fileInput).use { input ->
                if (input.readInt() != MAGIC) throw IOException("Project file signature is invalid")
                storedVersion = input.readInt()
                if (storedVersion !in MIN_SUPPORTED_FORMAT_VERSION..FORMAT_VERSION) {
                    throw IOException("Unsupported project format version: $storedVersion")
                }
                val payloadLength = input.readInt()
                if (payloadLength !in 1..MAX_PAYLOAD_BYTES || payloadLength != source.length().toInt() - HEADER_BYTES) {
                    throw IOException("Project payload length is invalid")
                }
                val expectedChecksum = input.readLong()
                val bytes = ByteArray(payloadLength)
                input.readFully(bytes)
                if (input.read() != -1) throw IOException("Unexpected trailing project data")
                val actualChecksum = CRC32().apply { update(bytes) }.value
                if (actualChecksum != expectedChecksum) throw IOException("Project checksum verification failed")
                bytes
            }
        }

        val scene = decodeScene(payload, storedVersion)
        if (scene.id != sceneId) throw IOException("Project identity does not match the requested scene")
        val errors = scene.validate()
        if (errors.isNotEmpty()) throw IOException("Stored project is invalid: ${errors.joinToString("; ")}")
        return scene
    }

    private fun validateStringSize(value: String, maximumBytes: Int, label: String) {
        if (value.toByteArray(Charsets.UTF_8).size > maximumBytes) {
            throw IOException("$label exceeds the storage limit")
        }
    }

    private fun fileFor(sceneId: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sceneId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        return File(directory, "$digest.vgs")
    }

    private fun encodeScene(scene: SceneDocument): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeUTF(scene.id)
            output.writeUTF(scene.name)
            output.writeInt(scene.width)
            output.writeInt(scene.height)
            output.writeInt(scene.nodes.size)
            scene.nodes.forEach { node ->
                output.writeUTF(node.id)
                output.writeInt(node.type.ordinal)
                output.writeBoolean(node.parentId != null)
                node.parentId?.let(output::writeUTF)
                output.writeFloat(node.x)
                output.writeFloat(node.y)
                output.writeFloat(node.scale)
                output.writeFloat(node.rotationRadians)
                output.writeFloat(node.opacity)
                output.writeBoolean(node.visible)
                output.writeFloat(node.tintRed)
                output.writeFloat(node.tintGreen)
                output.writeFloat(node.tintBlue)
                output.writeInt(node.blendMode.ordinal)
                output.writeFloat(node.effectIntensity)
                output.writeFloat(node.effectSpeed)
                output.writeFloat(node.emissionRate)
                output.writeFloat(node.lifetimeMin)
                output.writeFloat(node.lifetimeMax)
                output.writeFloat(node.speedMin)
                output.writeFloat(node.speedMax)
                output.writeFloat(node.directionRadians)
                output.writeFloat(node.spreadRadians)
            }
        }
        return bytes.toByteArray()
    }

    private fun decodeScene(payload: ByteArray, formatVersion: Int): SceneDocument {
        try {
            DataInputStream(ByteArrayInputStream(payload)).use { input ->
                val id = input.readUTF()
                val name = input.readUTF()
                val width = input.readInt()
                val height = input.readInt()
                val nodeCount = input.readInt()
                if (nodeCount !in 0..SceneDocument.MAX_NODES) {
                    throw IOException("Stored scene node count is invalid")
                }

                val nodes = ArrayList<SceneNode>(nodeCount)
                repeat(nodeCount) {
                    val nodeId = input.readUTF()
                    val typeIndex = input.readInt()
                    val type = SceneNodeType.entries.getOrNull(typeIndex)
                        ?: throw IOException("Stored scene contains an unknown node type")
                    val parentId = if (input.readBoolean()) input.readUTF() else null
                    val x = input.readFloat()
                    val y = input.readFloat()
                    val scale = input.readFloat()
                    val rotation = input.readFloat()
                    val opacity = input.readFloat()
                    val visible = input.readBoolean()
                    val tintRed = if (formatVersion >= 2) input.readFloat() else 1f
                    val tintGreen = if (formatVersion >= 2) input.readFloat() else 1f
                    val tintBlue = if (formatVersion >= 2) input.readFloat() else 1f
                    val blendModeIndex = if (formatVersion >= 3) input.readInt() else 0
                    val blendMode = com.vagabondstudio.app.model.SceneBlendMode.entries.getOrNull(blendModeIndex)
                        ?: throw IOException("Stored scene contains an unknown blend mode")
                    val effectIntensity = if (formatVersion >= 4) input.readFloat() else 0.5f
                    val effectSpeed = if (formatVersion >= 4) input.readFloat() else 1f
                    val emissionRate = if (formatVersion >= 5) input.readFloat() else 90f
                    val lifetimeMin = if (formatVersion >= 5) input.readFloat() else 0.8f
                    val lifetimeMax = if (formatVersion >= 5) input.readFloat() else 2.4f
                    val speedMin = if (formatVersion >= 5) input.readFloat() else 0.12f
                    val speedMax = if (formatVersion >= 5) input.readFloat() else 0.48f
                    val directionRadians = if (formatVersion >= 5) input.readFloat() else -1.5707964f
                    val spreadRadians = if (formatVersion >= 5) input.readFloat() else 6.2831855f
                    nodes += SceneNode(
                        id = nodeId,
                        type = type,
                        parentId = parentId,
                        x = x,
                        y = y,
                        scale = scale,
                        rotationRadians = rotation,
                        opacity = opacity,
                        visible = visible,
                        tintRed = tintRed,
                        tintGreen = tintGreen,
                        tintBlue = tintBlue,
                        blendMode = blendMode,
                        effectIntensity = effectIntensity,
                        effectSpeed = effectSpeed,
                        emissionRate = emissionRate,
                        lifetimeMin = lifetimeMin,
                        lifetimeMax = lifetimeMax,
                        speedMin = speedMin,
                        speedMax = speedMax,
                        directionRadians = directionRadians,
                        spreadRadians = spreadRadians
                    )
                }
                if (input.read() != -1) throw IOException("Unexpected data inside project payload")
                return SceneDocument(
                    schemaVersion = SceneDocument.CURRENT_SCHEMA_VERSION,
                    id = id,
                    name = name,
                    width = width,
                    height = height,
                    nodes = nodes
                )
            }
        } catch (failure: IOException) {
            throw failure
        } catch (failure: Exception) {
            throw IOException("Unable to decode project data", failure)
        }
    }

    companion object {
        private const val MAGIC = 0x56475343 // VGSC
        private const val FORMAT_VERSION = 5
        private const val MIN_SUPPORTED_FORMAT_VERSION = 1
        private const val HEADER_BYTES = 20
        private const val MAX_PAYLOAD_BYTES = 4 * 1024 * 1024
        private const val MAX_SCENE_ID_BYTES = 256
        private const val MAX_SCENE_NAME_BYTES = 512
        private const val MAX_NODE_ID_BYTES = 128
        private const val MAX_FILE_BYTES = HEADER_BYTES + MAX_PAYLOAD_BYTES
    }
}
