package com.vagabondstudio.app.storage

import com.vagabondstudio.app.model.SceneBlendMode
import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import java.io.IOException
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.MessageDigest
import java.util.zip.CRC32
import java.nio.file.Files
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneProjectStoreTest {
    private val directory = Files.createTempDirectory("vagabond-project-store").toFile()

    @After
    fun cleanUp() {
        directory.deleteRecursively()
    }

    @Test
    fun savesAndRestoresSceneIncludingHierarchyAndUnicode() {
        val store = SceneProjectStore(directory)
        val original = SceneDocument(
            id = "local-draft",
            name = "زهرة / Flower",
            width = 1080,
            height = 1920,
            nodes = listOf(
                SceneNode(
                    id = "root",
                    type = SceneNodeType.FLOWER,
                    x = 0.25f,
                    y = -0.5f,
                    scale = 1.25f
                ),
                SceneNode(
                    id = "particles",
                    type = SceneNodeType.PARTICLE_EMITTER,
                    parentId = "root",
                    opacity = 0.75f,
                    visible = false,
                    tintRed = 0.25f,
                    tintGreen = 0.5f,
                    tintBlue = 0.9f,
                    blendMode = SceneBlendMode.MULTIPLY,
                    effectIntensity = 0.8f,
                    effectSpeed = 2.5f,
                    emissionRate = 240f,
                    lifetimeMin = 0.4f,
                    lifetimeMax = 3.2f,
                    speedMin = 0.05f,
                    speedMax = 0.9f,
                    directionRadians = 1.2f,
                    spreadRadians = 2.4f
                )
            )
        )

        store.save(original)

        assertEquals(original, store.load("local-draft"))
    }

    @Test
    fun missingProjectReturnsNull() {
        assertNull(SceneProjectStore(directory).load("not-created"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidSceneIsNotPersisted() {
        SceneProjectStore(directory).save(
            SceneDocument(id = "bad", name = "Invalid", width = 0, height = 100)
        )
    }

    @Test
    fun legacyFormatV1LoadsWithDefaultWhiteTint() {
        val sceneId = "legacy-v1"
        val payloadBytes = ByteArrayOutputStream()
        DataOutputStream(payloadBytes).use { output ->
            output.writeUTF(sceneId)
            output.writeUTF("Legacy project")
            output.writeInt(320)
            output.writeInt(480)
            output.writeInt(1)
            output.writeUTF("legacy-node")
            output.writeInt(SceneNodeType.FLOWER.ordinal)
            output.writeBoolean(false)
            output.writeFloat(12f)
            output.writeFloat(-8f)
            output.writeFloat(1.25f)
            output.writeFloat(0.5f)
            output.writeFloat(0.8f)
            output.writeBoolean(true)
        }
        val payload = payloadBytes.toByteArray()
        val checksum = CRC32().apply { update(payload) }.value
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sceneId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        val legacyFile = java.io.File(directory, "$digest.vgs")
        DataOutputStream(legacyFile.outputStream()).use { output ->
            output.writeInt(0x56475343)
            output.writeInt(1)
            output.writeInt(payload.size)
            output.writeLong(checksum)
            output.write(payload)
        }

        val restored = SceneProjectStore(directory).load(sceneId)
        val node = restored!!.nodes.single()
        assertEquals(1f, node.tintRed)
        assertEquals(1f, node.tintGreen)
        assertEquals(1f, node.tintBlue)
        assertEquals(12f, node.x)
        assertEquals(SceneBlendMode.NORMAL, node.blendMode)
    }

    @Test
    fun legacyFormatV2LoadsTintAndDefaultsBlendModeToNormal() {
        val sceneId = "legacy-v2"
        val payloadBytes = ByteArrayOutputStream()
        DataOutputStream(payloadBytes).use { output ->
            output.writeUTF(sceneId)
            output.writeUTF("Tinted legacy project")
            output.writeInt(320)
            output.writeInt(480)
            output.writeInt(1)
            output.writeUTF("legacy-node")
            output.writeInt(SceneNodeType.FLOWER.ordinal)
            output.writeBoolean(false)
            output.writeFloat(12f)
            output.writeFloat(-8f)
            output.writeFloat(1.25f)
            output.writeFloat(0.5f)
            output.writeFloat(0.8f)
            output.writeBoolean(true)
            output.writeFloat(0.2f)
            output.writeFloat(0.4f)
            output.writeFloat(0.8f)
        }
        val payload = payloadBytes.toByteArray()
        val checksum = CRC32().apply { update(payload) }.value
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sceneId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        val legacyFile = java.io.File(directory, "$digest.vgs")
        DataOutputStream(legacyFile.outputStream()).use { output ->
            output.writeInt(0x56475343)
            output.writeInt(2)
            output.writeInt(payload.size)
            output.writeLong(checksum)
            output.write(payload)
        }

        val node = SceneProjectStore(directory).load(sceneId)!!.nodes.single()
        assertEquals(0.2f, node.tintRed)
        assertEquals(0.4f, node.tintGreen)
        assertEquals(0.8f, node.tintBlue)
        assertEquals(SceneBlendMode.NORMAL, node.blendMode)
    }

    @Test
    fun legacyFormatV3LoadsWithDefaultEffectParameters() {
        val sceneId = "legacy-v3"
        val payloadBytes = ByteArrayOutputStream()
        DataOutputStream(payloadBytes).use { output ->
            output.writeUTF(sceneId); output.writeUTF("Blend legacy project")
            output.writeInt(320); output.writeInt(480); output.writeInt(1)
            output.writeUTF("legacy-node"); output.writeInt(SceneNodeType.FLOWER.ordinal)
            output.writeBoolean(false)
            output.writeFloat(12f); output.writeFloat(-8f); output.writeFloat(1.25f)
            output.writeFloat(0.5f); output.writeFloat(0.8f); output.writeBoolean(true)
            output.writeFloat(0.2f); output.writeFloat(0.4f); output.writeFloat(0.8f)
            output.writeInt(SceneBlendMode.ADDITIVE.ordinal)
        }
        val payload = payloadBytes.toByteArray()
        val checksum = CRC32().apply { update(payload) }.value
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sceneId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        val legacyFile = java.io.File(directory, "$digest.vgs")
        DataOutputStream(legacyFile.outputStream()).use { output ->
            output.writeInt(0x56475343); output.writeInt(3)
            output.writeInt(payload.size); output.writeLong(checksum); output.write(payload)
        }
        val node = SceneProjectStore(directory).load(sceneId)!!.nodes.single()
        assertEquals(SceneBlendMode.ADDITIVE, node.blendMode)
        assertEquals(0.5f, node.effectIntensity)
        assertEquals(1f, node.effectSpeed)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidEffectParametersAreRejectedBeforePersistence() {
        SceneProjectStore(directory).save(
            SceneDocument(id = "bad-effect", name = "Bad effect", width = 64, height = 64,
                nodes = listOf(SceneNode("node", SceneNodeType.WATER_SURFACE, effectIntensity = 1.1f)))
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTintIsRejectedBeforePersistence() {
        SceneProjectStore(directory).save(
            SceneDocument(
                id = "bad-tint",
                name = "Bad tint",
                width = 64,
                height = 64,
                nodes = listOf(
                    SceneNode("node", SceneNodeType.FLOWER, tintRed = 1.1f)
                )
            )
        )
    }

    @Test
    fun everyTintChannelRejectsNonFiniteAndOutOfRangeValues() {
        val invalidTints = listOf(
            Triple(Float.NaN, 1f, 1f),
            Triple(1f, Float.POSITIVE_INFINITY, 1f),
            Triple(1f, 1f, -0.01f),
            Triple(1.01f, 1f, 1f)
        )
        invalidTints.forEachIndexed { index, tint ->
            val scene = SceneDocument(
                id = "invalid-tint-$index",
                name = "Invalid tint",
                width = 64,
                height = 64,
                nodes = listOf(
                    SceneNode(
                        id = "node",
                        type = SceneNodeType.FLOWER,
                        tintRed = tint.first,
                        tintGreen = tint.second,
                        tintBlue = tint.third
                    )
                )
            )
            val failure = runCatching { SceneProjectStore(directory).save(scene) }.exceptionOrNull()
            assertTrue("Invalid tint tuple $tint must be rejected", failure is IllegalArgumentException)
        }
    }

    @Test(expected = IOException::class)
    fun oversizedSceneMetadataIsRejectedBeforeWriting() {
        val oversized = SceneDocument(
            id = "oversized",
            name = "x".repeat(513),
            width = 64,
            height = 64
        )
        SceneProjectStore(directory).save(oversized)
    }

    @Test
    fun savingOverCorruptProjectIsRejectedAndOriginalBytesArePreserved() {
        val store = SceneProjectStore(directory)
        val original = SceneDocument(id = "protected", name = "Original", width = 64, height = 64)
        store.save(original)
        val file = directory.listFiles()?.singleOrNull()
            ?: throw AssertionError("Expected exactly one stored project")
        val corrupted = file.readBytes().also { bytes ->
            bytes[bytes.lastIndex] = (bytes.last().toInt() xor 0x01).toByte()
        }
        file.writeBytes(corrupted)

        val replacement = original.copy(name = "Replacement")
        val failure = runCatching { store.save(replacement) }.exceptionOrNull()

        assertTrue("Corrupt project replacement must fail", failure is IOException)
        assertTrue("Corrupt source bytes must remain untouched", file.readBytes().contentEquals(corrupted))
    }


    @Test
    fun legacyFormatV4LoadsWithDefaultEmitterConfiguration() {
        val sceneId = "legacy-v4"
        val payloadBytes = ByteArrayOutputStream()
        DataOutputStream(payloadBytes).use { output ->
            output.writeUTF(sceneId); output.writeUTF("Effect legacy project")
            output.writeInt(320); output.writeInt(480); output.writeInt(1)
            output.writeUTF("legacy-emitter"); output.writeInt(SceneNodeType.PARTICLE_EMITTER.ordinal)
            output.writeBoolean(false)
            output.writeFloat(0f); output.writeFloat(0f); output.writeFloat(1f)
            output.writeFloat(0f); output.writeFloat(1f); output.writeBoolean(true)
            output.writeFloat(1f); output.writeFloat(1f); output.writeFloat(1f)
            output.writeInt(SceneBlendMode.NORMAL.ordinal)
            output.writeFloat(0.5f); output.writeFloat(1f)
        }
        val payload = payloadBytes.toByteArray()
        val checksum = CRC32().apply { update(payload) }.value
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sceneId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        val legacyFile = java.io.File(directory, "$digest.vgs")
        DataOutputStream(legacyFile.outputStream()).use { output ->
            output.writeInt(0x56475343); output.writeInt(4)
            output.writeInt(payload.size); output.writeLong(checksum); output.write(payload)
        }

        val node = SceneProjectStore(directory).load(sceneId)!!.nodes.single()
        assertEquals(90f, node.emissionRate)
        assertEquals(0.8f, node.lifetimeMin)
        assertEquals(2.4f, node.lifetimeMax)
        assertEquals(0.12f, node.speedMin)
        assertEquals(0.48f, node.speedMax)
        assertEquals(-1.5707964f, node.directionRadians)
        assertEquals(6.2831855f, node.spreadRadians)
    }

    @Test
    fun invalidParticleEmitterRangesAreRejectedBeforePersistence() {
        val invalid = listOf(
            SceneNode("rate", SceneNodeType.PARTICLE_EMITTER, emissionRate = 20_001f),
            SceneNode("life", SceneNodeType.PARTICLE_EMITTER, lifetimeMin = 3f, lifetimeMax = 2f),
            SceneNode("speed", SceneNodeType.PARTICLE_EMITTER, speedMin = 2f, speedMax = 1f),
            SceneNode("spread", SceneNodeType.PARTICLE_EMITTER, spreadRadians = 7f),
            SceneNode("direction", SceneNodeType.PARTICLE_EMITTER, directionRadians = Float.NaN)
        )
        invalid.forEachIndexed { index, node ->
            val scene = SceneDocument(
                id = "invalid-emitter-$index",
                name = "Invalid emitter",
                width = 64,
                height = 64,
                nodes = listOf(node)
            )
            val failure = runCatching { SceneProjectStore(directory).save(scene) }.exceptionOrNull()
            assertTrue("Invalid emitter configuration $index must be rejected", failure is IllegalArgumentException)
        }
    }

    @Test(expected = IOException::class)
    fun checksumMismatchIsRejected() {
        val store = SceneProjectStore(directory)
        store.save(SceneDocument(id = "checksum", name = "Checksum", width = 64, height = 64))
        val file = directory.listFiles()?.singleOrNull()
            ?: throw AssertionError("Expected exactly one stored project")
        val bytes = file.readBytes()
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 0x01).toByte()
        file.writeBytes(bytes)

        store.load("checksum")
    }

    @Test
    fun catalogListsValidProjectsAndReportsCorruptFilesWithoutDeletingThem() {
        val store = SceneProjectStore(directory)
        store.save(SceneDocument(id = "catalog-a", name = "Beta", width = 64, height = 64))
        store.save(SceneDocument(id = "catalog-b", name = "Alpha", width = 64, height = 64))
        val corrupt = java.io.File(directory, "unrecognized.vgs").apply { writeBytes(byteArrayOf(1, 2, 3)) }

        val catalog = store.listProjects()

        assertEquals(listOf("Alpha", "Beta"), catalog.projects.map { it.name })
        assertEquals(1, catalog.corruptFiles)
        assertTrue("Catalog must not delete damaged files", corrupt.exists())
    }

    @Test
    fun renameDuplicateAndDeleteOperateOnIndependentProjects() {
        val store = SceneProjectStore(directory)
        val original = SceneDocument(
            id = "source",
            name = "Original",
            width = 640,
            height = 480,
            nodes = listOf(SceneNode("flower", SceneNodeType.FLOWER, x = 12f))
        )
        store.save(original)

        val renamed = store.rename("source", "Renamed")
        val duplicate = store.duplicate("source", "source-copy", "Independent copy")
        val editedCopy = duplicate.copy(nodes = duplicate.nodes.map { it.copy(x = 99f) })
        store.save(editedCopy)

        assertEquals("Renamed", store.load("source")?.name)
        assertEquals(12f, store.load("source")!!.nodes.single().x)
        assertEquals(99f, store.load("source-copy")!!.nodes.single().x)
        assertEquals("Independent copy", store.load("source-copy")?.name)
        assertTrue(store.delete("source-copy"))
        assertNull(store.load("source-copy"))
        assertEquals(renamed, store.load("source"))
    }

    @Test
    fun exportAndImportRoundTripCreatesIndependentProject() {
        val store = SceneProjectStore(directory)
        val original = SceneDocument(
            id = "export-source",
            name = "Export Me",
            width = 720,
            height = 1280,
            nodes = listOf(
                SceneNode(
                    id = "emitter",
                    type = SceneNodeType.PARTICLE_EMITTER,
                    emissionRate = 333f,
                    lifetimeMin = 0.3f,
                    lifetimeMax = 4.5f,
                    speedMin = 0.2f,
                    speedMax = 1.7f,
                    directionRadians = 0.7f,
                    spreadRadians = 1.4f
                )
            )
        )
        store.save(original)

        val archive = store.exportProject(original.id)
        val imported = store.importProject(archive, "restored-copy", "Restored copy")

        assertEquals("Restored copy", imported.name)
        assertEquals("restored-copy", imported.id)
        assertEquals(original.nodes, imported.nodes)
        assertEquals(original, store.load(original.id))
        assertEquals(imported, store.load(imported.id))
    }

    @Test
    fun invalidArchiveIsRejectedWithoutCreatingOrOverwritingProject() {
        val store = SceneProjectStore(directory)
        val original = SceneDocument(id = "existing", name = "Existing", width = 64, height = 64)
        store.save(original)
        val originalBytes = store.exportProject(original.id)
        val damagedArchive = originalBytes.copyOf().also {
            it[it.lastIndex] = (it.last().toInt() xor 0x40).toByte()
        }

        val corruptFailure = runCatching {
            store.importProject(damagedArchive, "new-import")
        }.exceptionOrNull()
        val collisionFailure = runCatching {
            store.importProject(originalBytes, "existing", "Overwrite attempt")
        }.exceptionOrNull()

        assertTrue("Checksum corruption must be rejected", corruptFailure is IOException)
        assertTrue("Existing IDs must never be overwritten", collisionFailure is IOException)
        assertFalse(store.load("new-import") != null)
        assertEquals(original, store.load("existing"))
        assertTrue(store.exportProject("existing").contentEquals(originalBytes))
    }

    @Test
    fun deleteRefusesToRemoveCorruptProjectAndPreservesOriginalBytes() {
        val store = SceneProjectStore(directory)
        store.save(SceneDocument(id = "keep-corrupt", name = "Keep", width = 64, height = 64))
        val file = directory.listFiles()?.singleOrNull() ?: throw AssertionError("Missing project file")
        val damaged = file.readBytes().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        file.writeBytes(damaged)

        val failure = runCatching { store.delete("keep-corrupt") }.exceptionOrNull()

        assertTrue("Corrupt project deletion must fail", failure is IOException)
        assertTrue(file.exists())
        assertTrue(file.readBytes().contentEquals(damaged))
    }

    @Test
    fun replacingProjectKeepsOnlyLatestValidSnapshot() {
        val store = SceneProjectStore(directory)
        val first = SceneDocument(id = "draft", name = "First", width = 100, height = 100)
        val second = first.copy(name = "Second")

        store.save(first)
        store.save(second)

        assertEquals("Second", store.load("draft")?.name)
        assertTrue(directory.listFiles()?.size == 1)
    }
}
