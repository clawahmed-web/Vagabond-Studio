package com.vagabondstudio.app.storage

import com.vagabondstudio.app.model.SceneDocument
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Local-only project store. Writes are staged, synced and atomically promoted where supported.
 * A last-known-good backup is retained so a torn/corrupted primary can be recovered.
 */
class SceneProjectStore(private val rootDirectory: File) {
    init {
        if (!rootDirectory.exists() && !rootDirectory.mkdirs()) {
            throw IOException("Unable to create project directory")
        }
        if (!rootDirectory.isDirectory) throw IOException("Project path is not a directory")
    }

    @Synchronized
    fun save(scene: SceneDocument) {
        val bytes = SceneBinaryCodec.encode(scene)
        val primary = projectFile(scene.id)
        val backup = backupFile(scene.id)
        val temporary = temporaryFile(scene.id)

        try {
            FileOutputStream(temporary).use { stream ->
                stream.write(bytes)
                stream.fd.sync()
            }

            if (primary.exists()) {
                val primaryIsValid = runCatching {
                    SceneBinaryCodec.decode(readBounded(primary))
                }.isSuccess
                val backupIsValid = backup.isFile && runCatching {
                    SceneBinaryCodec.decode(readBounded(backup))
                }.isSuccess
                if (primaryIsValid || !backupIsValid) {
                    Files.copy(primary.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING)
                }
            }
            promote(temporary, primary)
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    @Synchronized
    fun load(projectId: String): SceneDocument? {
        val primary = projectFile(projectId)
        if (primary.isFile) {
            try {
                return SceneBinaryCodec.decode(readBounded(primary))
            } catch (_: Exception) {
                // Try the last-known-good copy below; never silently return corrupt bytes.
            }
        }

        val backup = backupFile(projectId)
        if (!backup.isFile) return null
        val recovered = SceneBinaryCodec.decode(readBounded(backup))
        val temporary = temporaryFile(projectId)
        try {
            Files.copy(backup.toPath(), temporary.toPath(), StandardCopyOption.REPLACE_EXISTING)
            promote(temporary, primary)
        } finally {
            if (temporary.exists()) temporary.delete()
        }
        return recovered
    }

    @Synchronized
    fun listProjectIds(): List<String> =
        rootDirectory.listFiles()
            .orEmpty()
            .asSequence()
            .filter { it.isFile && it.name.endsWith(EXTENSION) }
            .map { it.name.removeSuffix(EXTENSION) }
            .filter { ID_PATTERN.matches(it) }
            .sortedByDescending { id -> File(rootDirectory, id + EXTENSION).lastModified() }
            .toList()

    @Synchronized
    fun delete(projectId: String): Boolean {
        val primary = projectFile(projectId)
        val backup = backupFile(projectId)
        val primaryDeleted = !primary.exists() || primary.delete()
        val backupDeleted = !backup.exists() || backup.delete()
        return primaryDeleted && backupDeleted
    }

    private fun readBounded(file: File): ByteArray {
        val length = file.length()
        require(length in 1..SceneBinaryCodec.MAX_FILE_BYTES.toLong()) {
            "Scene file size is invalid"
        }
        return file.readBytes()
    }

    private fun promote(source: File, destination: File) {
        try {
            Files.move(
                source.toPath(),
                destination.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun projectFile(id: String) = File(rootDirectory, safeId(id) + EXTENSION)
    private fun backupFile(id: String) = File(rootDirectory, safeId(id) + BACKUP_SUFFIX)
    private fun temporaryFile(id: String) = File(rootDirectory, safeId(id) + TEMP_SUFFIX)

    private fun safeId(id: String): String {
        require(ID_PATTERN.matches(id)) { "Project id contains unsupported characters" }
        return id
    }

    companion object {
        private const val EXTENSION = ".vgs"
        private const val BACKUP_SUFFIX = ".vgs.bak"
        private const val TEMP_SUFFIX = ".vgs.tmp"
        private val ID_PATTERN = Regex("[A-Za-z0-9_-]{1,80}")
    }
}
