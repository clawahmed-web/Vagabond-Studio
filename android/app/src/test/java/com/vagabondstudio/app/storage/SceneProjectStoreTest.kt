package com.vagabondstudio.app.storage

import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SceneProjectStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun scene(
        name: String = "Ice Garden",
        x: Float = 12.5f
    ) = SceneDocument(
        id = "ice-garden_01",
        name = name,
        width = 1080,
        height = 1920,
        nodes = listOf(
            SceneNode(
                id = "flower-root",
                type = SceneNodeType.FLOWER,
                x = x,
                y = -4.25f,
                scale = 1.4f,
                rotationRadians = 0.75f,
                opacity = 0.8f,
                red = 0.93f,
                green = 0.27f,
                blue = 0.61f
            ),
            SceneNode(
                id = "sparkles",
                type = SceneNodeType.PARTICLE_EMITTER,
                parentId = "flower-root",
                visible = false
            )
        )
    )

    @Test
    fun codecRoundTripsAllSceneFields() {
        val original = scene()
        assertEquals(original, SceneBinaryCodec.decode(SceneBinaryCodec.encode(original)))
    }

    @Test
    fun codecReadsLegacyV1FilesWithDefaultWhiteNodeColor() {
        val payloadBytes = ByteArrayOutputStream()
        DataOutputStream(payloadBytes).use { out ->
            out.writeInt(1)
            writeLegacyString(out, "legacy-project")
            writeLegacyString(out, "Old scene")
            out.writeInt(800)
            out.writeInt(600)
            out.writeInt(1)
            writeLegacyString(out, "legacy-node")
            writeLegacyString(out, SceneNodeType.FLOWER.name)
            out.writeBoolean(false)
            out.writeFloat(0f)
            out.writeFloat(0f)
            out.writeFloat(1f)
            out.writeFloat(0f)
            out.writeFloat(1f)
            out.writeBoolean(true)
        }
        val payload = payloadBytes.toByteArray()
        val fileBytes = ByteArrayOutputStream()
        DataOutputStream(fileBytes).use { out ->
            out.writeInt(0x56475331)
            out.writeShort(1)
            out.writeInt(payload.size)
            out.write(MessageDigest.getInstance("SHA-256").digest(payload))
            out.write(payload)
        }
        val loaded = SceneBinaryCodec.decode(fileBytes.toByteArray())
        assertEquals("legacy-project", loaded.id)
        assertEquals(1f, loaded.nodes.single().red)
        assertEquals(1f, loaded.nodes.single().green)
        assertEquals(1f, loaded.nodes.single().blue)
    }

    private fun writeLegacyString(out: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        out.writeInt(bytes.size)
        out.write(bytes)
    }

    @Test
    fun codecRejectsCorruptedPayloadChecksum() {
        val bytes = SceneBinaryCodec.encode(scene())
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 0x01).toByte()
        assertFalse(runCatching { SceneBinaryCodec.decode(bytes) }.isSuccess)
    }

    @Test
    fun codecRejectsUnknownMagicAndOversizedInput() {
        val bytes = SceneBinaryCodec.encode(scene())
        bytes[0] = 0
        assertFalse(runCatching { SceneBinaryCodec.decode(bytes) }.isSuccess)
        assertFalse(
            runCatching {
                SceneBinaryCodec.decode(ByteArray(SceneBinaryCodec.MAX_FILE_BYTES + 1))
            }.isSuccess
        )
    }

    @Test
    fun codecRejectsUnsupportedFormatVersionAndInvalidPayloadLength() {
        val versionBytes = SceneBinaryCodec.encode(scene())
        versionBytes[5] = 3
        assertFalse(runCatching { SceneBinaryCodec.decode(versionBytes) }.isSuccess)

        val lengthBytes = SceneBinaryCodec.encode(scene())
        lengthBytes[9] = (lengthBytes[9].toInt() + 1).toByte()
        assertFalse(runCatching { SceneBinaryCodec.decode(lengthBytes) }.isSuccess)
    }

    @Test
    fun codecRejectsOversizedTextAndInvalidHierarchy() {
        val oversized = scene().copy(id = "x".repeat(4_097))
        assertFalse(runCatching { SceneBinaryCodec.encode(oversized) }.isSuccess)

        val cyclic = scene().copy(
            nodes = listOf(
                SceneNode("a", SceneNodeType.FLOWER, parentId = "b"),
                SceneNode("b", SceneNodeType.POINT_CLOUD, parentId = "a")
            )
        )
        assertFalse(runCatching { SceneBinaryCodec.encode(cyclic) }.isSuccess)
    }

    @Test
    fun codecRejectsInvalidSceneBeforeWriting() {
        val invalid = scene().copy(width = 0)
        assertFalse(runCatching { SceneBinaryCodec.encode(invalid) }.isSuccess)
    }

    @Test
    fun storeSavesLoadsListsAndDeletesProjects() {
        val store = SceneProjectStore(temporaryFolder.newFolder("projects"))
        val original = scene()
        store.save(original)

        assertEquals(original, store.load(original.id))
        assertEquals(listOf(original.id), store.listProjectIds())
        assertTrue(store.delete(original.id))
        assertNull(store.load(original.id))
        assertTrue(store.listProjectIds().isEmpty())
    }

    @Test
    fun saveKeepsPreviousVersionAsRecoveryBackup() {
        val store = SceneProjectStore(temporaryFolder.newFolder("backup"))
        val first = scene(name = "First save")
        val second = scene(name = "Second save", x = 24f)
        store.save(first)
        store.save(second)

        val primary = temporaryFolder.root.resolve("backup/${first.id}.vgs")
        primary.writeBytes(byteArrayOf(1, 2, 3))

        assertEquals(first, store.load(first.id))
        assertEquals(first.name, store.load(first.id)?.name)
    }

    @Test
    fun loadReturnsNullForMissingProject() {
        val store = SceneProjectStore(temporaryFolder.newFolder("missing"))
        assertNull(store.load("not-here"))
    }

    @Test
    fun projectIdsCannotEscapeTheStoreDirectory() {
        val store = SceneProjectStore(temporaryFolder.newFolder("safe"))
        assertFalse(runCatching { store.load("../outside") }.isSuccess)
        assertFalse(runCatching { store.delete("../outside") }.isSuccess)
        assertFalse(runCatching { store.save(scene().copy(id = "../outside")) }.isSuccess)
    }

    @Test
    fun invalidBackupIsNotReportedAsRecovered() {
        val directory = temporaryFolder.newFolder("bad-backup")
        val store = SceneProjectStore(directory)
        val id = scene().id
        directory.resolve("$id.vgs.bak").writeBytes(byteArrayOf(4, 5, 6))
        assertFalse(runCatching { store.load(id) }.isSuccess)
    }
}
