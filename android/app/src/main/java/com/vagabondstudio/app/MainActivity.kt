package com.vagabondstudio.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import com.vagabondstudio.app.editor.SceneEditOutcome
import com.vagabondstudio.app.editor.SceneEditorState
import com.vagabondstudio.app.graphics.StudioGlSurfaceView
import com.vagabondstudio.app.graphics.PreviewBackendController
import com.vagabondstudio.app.graphics.GlRuntimeCapabilities
import com.vagabondstudio.app.graphics.VulkanDiagnosticSurfaceView
import com.vagabondstudio.app.model.SceneBlendMode
import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import com.vagabondstudio.app.quality.QualityProfile
import com.vagabondstudio.app.quality.AndroidRuntimeTelemetry
import com.vagabondstudio.app.quality.QualityManager
import com.vagabondstudio.app.quality.QualityRequest
import com.vagabondstudio.app.quality.QualityHysteresis
import com.vagabondstudio.app.storage.ProjectCatalog
import com.vagabondstudio.app.storage.SceneProjectStore
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt
import com.vagabondstudio.app.quality.budget

class MainActivity : ComponentActivity() {
    private var previewView: PreviewBackendController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineStatus = loadNativeEngineStatus()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudioHome(
                        engineStatus = engineStatus,
                        projectStore = SceneProjectStore(File(filesDir, "projects")),
                        onPreviewCreated = { previewView = it },
                        onPreviewReleased = { released ->
                            if (previewView === released) previewView = null
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        previewView?.resumeRendering()
    }

    override fun onPause() {
        previewView?.pauseRendering()
        super.onPause()
    }

    private fun loadNativeEngineStatus(): String = try {
        System.loadLibrary("vagabond_engine")
        nativeEngineStatus()
    } catch (_: UnsatisfiedLinkError) {
        "Native engine unavailable"
    } catch (_: Exception) {
        "Native engine initialization pending"
    }
}

private external fun nativeEngineStatus(): String

@Composable
private fun StudioHome(
    engineStatus: String,
    projectStore: SceneProjectStore,
    onPreviewCreated: (PreviewBackendController) -> Unit,
    onPreviewReleased: (PreviewBackendController) -> Unit
) {
    var automaticQuality by remember { mutableStateOf(true) }
    var selectedProfile by remember { mutableStateOf(QualityProfile.BALANCED) }
    var graphicsStatus by remember { mutableStateOf("Starting OpenGL ES preview…") }
    var showVulkanSurfaceProbe by remember { mutableStateOf(false) }
    var vulkanSurfaceStatus by remember { mutableStateOf("Not tested; Vulkan renderer is not implemented.") }
    var averageFrameTimeMs by remember { mutableStateOf<Double?>(null) }
    var glCapabilities by remember { mutableStateOf<GlRuntimeCapabilities?>(null) }
    val context = LocalContext.current
    val runtimeTelemetry = remember(context) { AndroidRuntimeTelemetry(context) }
    var runtimeSnapshot by remember(context) { mutableStateOf(runtimeTelemetry.snapshot(null, null)) }
    LaunchedEffect(averageFrameTimeMs, glCapabilities) {
        while (true) {
            runtimeSnapshot = runtimeTelemetry.snapshot(glCapabilities, averageFrameTimeMs)
            delay(2_000)
        }
    }
    val sessionPreferences = remember(context) {
        context.getSharedPreferences("vagabond_session", Context.MODE_PRIVATE)
    }
    val storedSceneResult = remember {
        runCatching {
            val lastProjectId = sessionPreferences.getString("last_active_project_id", null)
            if (lastProjectId.isNullOrBlank()) {
                projectStore.load("local-draft")
            } else {
                projectStore.load(lastProjectId) ?: projectStore.load("local-draft")
            }
        }
    }
    var storageMessage by remember {
        mutableStateOf(
            storedSceneResult.exceptionOrNull()?.let { "Saved project could not be loaded: ${it.message}" }
                ?: if (storedSceneResult.getOrNull() != null) "Recovered saved project." else "No saved project yet."
        )
    }
    val initialScene = remember {
        storedSceneResult.getOrNull() ?: SceneDocument(
            id = "local-draft",
            name = "Untitled Scene",
            width = 1080,
            height = 1920
        )
    }
    var editorState by remember { mutableStateOf(SceneEditorState(initialScene)) }
    var activePreview by remember { mutableStateOf<PreviewBackendController?>(null) }
    LaunchedEffect(editorState.scene, activePreview) {
        activePreview?.updateScene(editorState.scene)
    }
    var editorMessage by remember { mutableStateOf("Add a layer to start building a scene.") }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var projectCatalog by remember {
        mutableStateOf(runCatching { projectStore.listProjects() }
            .getOrElse { ProjectCatalog(emptyList(), 0) })
    }
    var catalogMessage by remember { mutableStateOf("") }
    var nameDialogTarget by remember { mutableStateOf<Pair<SceneDocument, String>?>(null) }
    var nameDialogValue by remember { mutableStateOf("") }
    var deleteDialogTarget by remember { mutableStateOf<SceneDocument?>(null) }

    LaunchedEffect(editorState.scene.id) {
        sessionPreferences.edit()
            .putString("last_active_project_id", editorState.scene.id)
            .apply()
    }

    LaunchedEffect(editorState.scene) {
        // Debounce rapid inspector/undo changes so disk writes happen after the user pauses.
        delay(900)
        runCatching { projectStore.save(editorState.scene) }
            .onSuccess {
                storageMessage = "Autosaved locally."
                projectCatalog = runCatching { projectStore.listProjects() }
                    .getOrElse { ProjectCatalog(projectCatalog.projects, projectCatalog.corruptFiles) }
            }
            .onFailure {
                storageMessage = "Autosave unavailable: ${it.message ?: "storage error"}"
            }
    }

    fun refreshProjectCatalog() {
        runCatching { projectStore.listProjects() }
            .onSuccess {
                projectCatalog = it
                catalogMessage = if (it.corruptFiles > 0) {
                    "${it.projects.size} projects · ${it.corruptFiles} damaged file(s) preserved"
                } else {
                    "${it.projects.size} saved project(s)"
                }
            }
            .onFailure { catalogMessage = "Library scan failed: ${it.message}" }
    }

    var pendingExportBytes by remember { mutableStateOf<ByteArray?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val bytes = pendingExportBytes ?: throw IllegalStateException("No project archive is ready")
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(bytes)
                    output.flush()
                } ?: throw IllegalStateException("Unable to open the selected backup destination")
            }.onSuccess {
                catalogMessage = "Project backup exported successfully."
            }.onFailure {
                catalogMessage = "Export failed: ${it.message}"
            }
        }
        pendingExportBytes = null
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8 * 1024)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > 4 * 1024 * 1024 + 20) {
                            throw IllegalArgumentException("Backup file exceeds the 4 MiB limit")
                        }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                } ?: throw IllegalStateException("Unable to read the selected backup")
                projectStore.importProject(
                    archive = bytes,
                    newId = UUID.randomUUID().toString()
                )
            }.onSuccess { imported ->
                editorState = SceneEditorState(imported)
                selectedNodeId = null
                storageMessage = "Imported and opened ${imported.name}."
                catalogMessage = "Backup restored as a new independent project."
                refreshProjectCatalog()
            }.onFailure {
                catalogMessage = "Import failed: ${it.message}"
            }
        }
    }
    val qualityRequest = if (automaticQuality) QualityRequest.Automatic else QualityRequest.Manual(selectedProfile)
    val qualityHysteresis = remember { QualityHysteresis(QualityProfile.BALANCED) }
    var effectiveProfile by remember { mutableStateOf(QualityProfile.BALANCED) }
    LaunchedEffect(qualityRequest, runtimeSnapshot) {
        val candidate = QualityManager.recommend(qualityRequest, runtimeSnapshot)
        val emergency = runtimeSnapshot.thermalPressure == com.vagabondstudio.app.quality.ThermalPressure.SEVERE ||
            runtimeSnapshot.availableMemoryMb < 180
        effectiveProfile = if (automaticQuality) {
            qualityHysteresis.update(candidate, emergency)
        } else {
            qualityHysteresis.force(candidate)
        }
    }
    val budget = effectiveProfile.budget()
    LaunchedEffect(activePreview, budget.maxParticles, budget.simulationUpdatesPerSecond, budget.renderScale, budget.targetFramesPerSecond) {
        activePreview?.updateQualityBudget(budget.maxParticles, budget.simulationUpdatesPerSecond, budget.renderScale, budget.targetFramesPerSecond)
    }

    fun openProject(projectId: String) {
        runCatching { projectStore.load(projectId) }
            .onSuccess { scene ->
                if (scene == null) {
                    catalogMessage = "Project no longer exists."
                } else {
                    editorState = SceneEditorState(scene)
                    selectedNodeId = null
                    storageMessage = "Opened ${scene.name}."
                    catalogMessage = "Active project: ${scene.name}"
                }
            }
            .onFailure { catalogMessage = "Project could not be opened: ${it.message}" }
    }

    fun applyEdit(outcome: SceneEditOutcome) {
        when (outcome) {
            is SceneEditOutcome.Applied -> {
                editorState = outcome.state
                editorMessage = "Scene updated · ${editorState.scene.nodes.size} layers"
            }
            is SceneEditOutcome.Rejected -> {
                editorMessage = outcome.errors.firstOrNull() ?: "The edit was rejected."
            }
        }
    }

    fun adjustSelected(transform: (SceneNode) -> SceneNode) {
        val nodeId = selectedNodeId ?: return
        applyEdit(editorState.updateNode(nodeId, transform))
    }

    fun addLayer(type: SceneNodeType) {
        applyEdit(
            editorState.addNode(
                SceneNode(
                    id = UUID.randomUUID().toString(),
                    type = type
                )
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Vagabond Studio", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Procedural art workspace",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Live graphics preview", style = MaterialTheme.typography.titleMedium)
                Text(graphicsStatus, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { showVulkanSurfaceProbe = !showVulkanSurfaceProbe }) {
                    Text(if (showVulkanSurfaceProbe) "Hide Vulkan surface diagnostics" else "Test Vulkan Android surface")
                }
                Text(vulkanSurfaceStatus, style = MaterialTheme.typography.bodySmall)
                if (showVulkanSurfaceProbe) {
                    AndroidView(
                        modifier = Modifier.fillMaxWidth().height(96.dp),
                        factory = { context -> VulkanDiagnosticSurfaceView(context) { result, summary ->
                            vulkanSurfaceStatus = result?.let { probe -> "$summary · graphics queue #${probe.capabilities.graphicsQueueFamilyIndex} · present queue #${probe.capabilities.presentQueueFamilyIndex} · formats ${probe.formats.joinToString { format -> "${format.format}/${format.colorSpace}" }} · present modes ${probe.presentModes.joinToString { mode -> mode.name }}" } ?: summary
                        } },
                        onRelease = { it.releaseDiagnostic() }
                    )
                }
                AndroidView(
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    factory = { context ->
                        StudioGlSurfaceView(
                            context = context,
                            onStatusChanged = { status -> graphicsStatus = status },
                            onPerformanceSample = { sample -> averageFrameTimeMs = sample },
                            onCapabilitiesChanged = { capabilities -> glCapabilities = capabilities }
                        ).also {
                            activePreview = it
                            onPreviewCreated(it)
                            it.onResume()
                        }
                    },
                    onRelease = { released ->
                        // Queue native cleanup while the GL thread is still active.
                        released.releasePreview()
                        released.onPause()
                        if (activePreview === released) activePreview = null
                        onPreviewReleased(released)
                    }
                )
                Text(
                    "Live scene preview. Visible editor layers are submitted to the OpenGL ES render thread.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Project library", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (projectCatalog.corruptFiles > 0) {
                        "${projectCatalog.projects.size} valid · ${projectCatalog.corruptFiles} damaged file(s) kept safe"
                    } else {
                        "${projectCatalog.projects.size} saved project(s)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            runCatching {
                                projectStore.save(editorState.scene)
                                pendingExportBytes = projectStore.exportProject(editorState.scene.id)
                                val safeName = editorState.scene.name
                                    .replace(Regex("[^A-Za-z0-9._-]+"), "_")
                                    .trim('_')
                                    .ifBlank { "vagabond-project" }
                                exportLauncher.launch("$safeName.vgs")
                            }.onFailure {
                                catalogMessage = "Export could not start: ${it.message}"
                                pendingExportBytes = null
                            }
                        }
                    ) { Text("Export backup") }
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = { importLauncher.launch(arrayOf("application/octet-stream", "*/*")) }
                    ) { Text("Import backup") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val fresh = SceneDocument(
                                id = UUID.randomUUID().toString(),
                                name = "Untitled Project",
                                width = 1080,
                                height = 1920
                            )
                            editorState = SceneEditorState(fresh)
                            selectedNodeId = null
                            storageMessage = "New project created. Autosave will add it to the library shortly."
                            catalogMessage = "Working on a new unsaved project."
                        }
                    ) { Text("New project") }
                    TextButton(onClick = { refreshProjectCatalog() }) { Text("Refresh") }
                }
                if (projectCatalog.projects.isEmpty()) {
                    Text("No valid saved projects yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    projectCatalog.projects.forEach { project ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (editorState.scene.id == project.id) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    project.name + if (editorState.scene.id == project.id) " · Active" else "",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    "${project.width} × ${project.height} · ${project.nodes.size} layers",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    TextButton(onClick = { openProject(project.id) }) { Text("Open") }
                                    TextButton(onClick = {
                                        nameDialogValue = project.name
                                        nameDialogTarget = project to "rename"
                                    }) { Text("Rename") }
                                    TextButton(onClick = {
                                        nameDialogValue = "${project.name} Copy"
                                        nameDialogTarget = project to "duplicate"
                                    }) { Text("Duplicate") }
                                    TextButton(onClick = { deleteDialogTarget = project }) { Text("Delete") }
                                }
                            }
                        }
                    }
                }
                Text(catalogMessage, style = MaterialTheme.typography.bodySmall)
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Scene editor · ${editorState.scene.name}", style = MaterialTheme.typography.titleMedium)
                Text("Add elements without writing code.", style = MaterialTheme.typography.bodySmall)

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(modifier = Modifier.weight(1f), onClick = { addLayer(SceneNodeType.FLOWER) }) {
                        Text("+ Flower")
                    }
                    TextButton(modifier = Modifier.weight(1f), onClick = { addLayer(SceneNodeType.WATER_SURFACE) }) {
                        Text("+ Water")
                    }
                    TextButton(modifier = Modifier.weight(1f), onClick = { addLayer(SceneNodeType.ICE_CRYSTAL) }) {
                        Text("+ Ice")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(modifier = Modifier.weight(1f), onClick = { addLayer(SceneNodeType.PARTICLE_EMITTER) }) {
                        Text("+ Particles")
                    }
                    TextButton(modifier = Modifier.weight(1f), onClick = { addLayer(SceneNodeType.IMAGE_GLYPH_FIELD) }) {
                        Text("+ Glyphs")
                    }
                    TextButton(modifier = Modifier.weight(1f), onClick = { addLayer(SceneNodeType.POINT_CLOUD) }) {
                        Text("+ Point cloud")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = editorState.canUndo,
                        onClick = { editorState = editorState.undo(); editorMessage = "Undo applied." }
                    ) { Text("Undo") }
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = editorState.canRedo,
                        onClick = { editorState = editorState.redo(); editorMessage = "Redo applied." }
                    ) { Text("Redo") }
                }

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        try {
                            projectStore.save(editorState.scene)
                            storageMessage = "Project saved locally."
                            refreshProjectCatalog()
                        } catch (failure: Exception) {
                            storageMessage = "Save failed: ${failure.message ?: "unknown storage error"}"
                        }
                    }
                ) { Text("Save Project") }
                Text(storageMessage, style = MaterialTheme.typography.bodySmall)
                Text("Layers (${editorState.scene.nodes.size})", style = MaterialTheme.typography.titleSmall)
                if (editorState.scene.nodes.isEmpty()) {
                    Text("No layers yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    editorState.scene.nodes.forEachIndexed { index, node ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${index + 1}. ${node.type.name.lowercase().replace('_', ' ')}",
                                modifier = Modifier.weight(1f).padding(top = 10.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(
                                onClick = { selectedNodeId = node.id }
                            ) { Text(if (selectedNodeId == node.id) "Selected" else "Select") }
                            TextButton(
                                onClick = {
                                    applyEdit(editorState.updateNode(node.id) { it.copy(visible = !it.visible) })
                                }
                            ) { Text(if (node.visible) "Hide" else "Show") }
                            TextButton(
                                enabled = index > 0,
                                onClick = {
                                    applyEdit(editorState.reorderNode(node.id, index - 1))
                                }
                            ) { Text("↑") }
                            TextButton(
                                enabled = index < editorState.scene.nodes.lastIndex,
                                onClick = {
                                    applyEdit(editorState.reorderNode(node.id, index + 1))
                                }
                            ) { Text("↓") }
                            TextButton(onClick = {
                                applyEdit(editorState.removeNode(node.id))
                                if (selectedNodeId == node.id) selectedNodeId = null
                            }) {
                                Text("Remove")
                            }
                        }
                    }
                }
                editorState.scene.nodes.firstOrNull { it.id == selectedNodeId }?.let { selected ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Properties · ${selected.type.name.lowercase().replace('_', ' ')}",
                                style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("X: ${selected.x.toInt()} px", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(x = it.x - 10f) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(x = it.x + 10f) } }) { Text("+") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Y: ${selected.y.toInt()} px", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(y = it.y - 10f) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(y = it.y + 10f) } }) { Text("+") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Scale: ${"%.2f".format(selected.scale)}", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(scale = (it.scale - 0.1f).coerceAtLeast(0.05f)) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(scale = (it.scale + 0.1f).coerceAtMost(10f)) } }) { Text("+") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Rotation: ${(selected.rotationRadians * 180f / Math.PI.toFloat()).toInt()}°",
                                    modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(rotationRadians = it.rotationRadians - Math.PI.toFloat() / 12f) } }) { Text("−15°") }
                                TextButton(onClick = { adjustSelected { it.copy(rotationRadians = it.rotationRadians + Math.PI.toFloat() / 12f) } }) { Text("+15°") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Opacity: ${(selected.opacity * 100).toInt()}%", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(opacity = (it.opacity - 0.1f).coerceAtLeast(0f)) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(opacity = (it.opacity + 0.1f).coerceAtMost(1f)) } }) { Text("+") }
                            }
                            Text("Layer color tint", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Red ${(selected.tintRed * 100).toInt()}%", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(tintRed = (it.tintRed - 0.1f).coerceAtLeast(0f)) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(tintRed = (it.tintRed + 0.1f).coerceAtMost(1f)) } }) { Text("+") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Green ${(selected.tintGreen * 100).toInt()}%", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(tintGreen = (it.tintGreen - 0.1f).coerceAtLeast(0f)) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(tintGreen = (it.tintGreen + 0.1f).coerceAtMost(1f)) } }) { Text("+") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Blue ${(selected.tintBlue * 100).toInt()}%", modifier = Modifier.weight(1f))
                                TextButton(onClick = { adjustSelected { it.copy(tintBlue = (it.tintBlue - 0.1f).coerceAtLeast(0f)) } }) { Text("−") }
                                TextButton(onClick = { adjustSelected { it.copy(tintBlue = (it.tintBlue + 0.1f).coerceAtMost(1f)) } }) { Text("+") }
                            }
                            when (selected.type) {
                                SceneNodeType.WATER_SURFACE -> {
                                    Text("Water wave amplitude: ${(selected.effectIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity - 0.05f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity + 0.05f).coerceAtMost(1f)) } }) { Text("+") }
                                        Text("Wave speed: ${"%.1f".format(selected.effectSpeed)}", modifier = Modifier.weight(1f))
                                        TextButton(onClick = { adjustSelected { it.copy(effectSpeed = (it.effectSpeed - 0.25f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(effectSpeed = (it.effectSpeed + 0.25f).coerceAtMost(4f)) } }) { Text("+") }
                                    }
                                }
                                SceneNodeType.PARTICLE_EMITTER -> {
                                    Text("Emission rate: ${selected.emissionRate.toInt()} particles/sec", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(emissionRate = (it.emissionRate - 10f).coerceAtLeast(0f)) } }) { Text("−10") }
                                        TextButton(onClick = { adjustSelected { it.copy(emissionRate = (it.emissionRate + 10f).coerceAtMost(20_000f)) } }) { Text("+10") }
                                    }
                                    Text("Lifetime: ${"%.2f".format(selected.lifetimeMin)}–${"%.2f".format(selected.lifetimeMax)} sec", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(lifetimeMin = (it.lifetimeMin - 0.1f).coerceAtLeast(0.02f), lifetimeMax = (it.lifetimeMax - 0.1f).coerceAtLeast(it.lifetimeMin - 0.1f).coerceAtLeast(0.02f)) } }) { Text("Shorter") }
                                        TextButton(onClick = { adjustSelected { it.copy(lifetimeMin = (it.lifetimeMin + 0.1f).coerceAtMost(it.lifetimeMax), lifetimeMax = (it.lifetimeMax + 0.1f).coerceAtMost(120f)) } }) { Text("Longer") }
                                    }
                                    Text("Speed: ${"%.2f".format(selected.speedMin)}–${"%.2f".format(selected.speedMax)}", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(speedMin = (it.speedMin - 0.05f).coerceAtLeast(0f), speedMax = (it.speedMax - 0.05f).coerceAtLeast(it.speedMin - 0.05f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(speedMin = (it.speedMin + 0.05f).coerceAtMost(it.speedMax), speedMax = (it.speedMax + 0.05f).coerceAtMost(100_000f)) } }) { Text("+") }
                                    }
                                    Text("Direction: ${(selected.directionRadians * 180f / Math.PI.toFloat()).toInt()}°", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(directionRadians = it.directionRadians - Math.PI.toFloat() / 12f) } }) { Text("−15°") }
                                        TextButton(onClick = { adjustSelected { it.copy(directionRadians = it.directionRadians + Math.PI.toFloat() / 12f) } }) { Text("+15°") }
                                    }
                                    Text("Spread: ${(selected.spreadRadians * 180f / Math.PI.toFloat()).toInt()}°", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(spreadRadians = (it.spreadRadians - Math.PI.toFloat() / 12f).coerceAtLeast(0f)) } }) { Text("−15°") }
                                        TextButton(onClick = { adjustSelected { it.copy(spreadRadians = (it.spreadRadians + Math.PI.toFloat() / 12f).coerceAtMost(2f * Math.PI.toFloat())) } }) { Text("+15°") }
                                    }
                                    Text("Particle size: ${(3f + selected.effectIntensity * 8f).toInt()} px", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity - 0.05f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity + 0.05f).coerceAtMost(1f)) } }) { Text("+") }
                                        Text("Pulse speed: ${"%.1f".format(selected.effectSpeed)}", modifier = Modifier.weight(1f))
                                        TextButton(onClick = { adjustSelected { it.copy(effectSpeed = (it.effectSpeed - 0.25f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(effectSpeed = (it.effectSpeed + 0.25f).coerceAtMost(4f)) } }) { Text("+") }
                                    }
                                }
                                SceneNodeType.ICE_CRYSTAL -> {
                                    val facets = (4f + selected.effectIntensity * 12f).roundToInt().coerceIn(4, 16)
                                    Text("Crystal facets: $facets", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity - 1f / 12f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity + 1f / 12f).coerceAtMost(1f)) } }) { Text("+") }
                                    }
                                }
                                SceneNodeType.POINT_CLOUD -> {
                                    val density = (((16f + selected.effectIntensity * 112f) / 16f).roundToInt() * 16).coerceIn(16, 128)
                                    Text("Point density: $density / 128", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity - 1f / 7f).coerceAtLeast(0f)) } }) { Text("−") }
                                        TextButton(onClick = { adjustSelected { it.copy(effectIntensity = (it.effectIntensity + 1f / 7f).coerceAtMost(1f)) } }) { Text("+") }
                                    }
                                }
                                else -> Unit
                            }
                            Text("Blend mode", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                SceneBlendMode.entries.forEach { blend ->
                                    TextButton(
                                        modifier = Modifier.weight(1f),
                                        onClick = { adjustSelected { it.copy(blendMode = blend) } }
                                    ) {
                                        Text(if (selected.blendMode == blend) "• ${blend.name.lowercase()}" else blend.name.lowercase())
                                    }
                                }
                            }
                        }
                    }
                }
                Text(editorMessage, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Edits are autosaved after a short pause. Saved projects recover on launch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Graphics quality", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { automaticQuality = true; selectedProfile = QualityProfile.BALANCED }
                    ) {
                        Text(if (automaticQuality) "Auto ✓" else "Auto")
                    }
                    Text(
                        if (automaticQuality) "Auto · " + effectiveProfile.name.lowercase().replaceFirstChar { it.uppercase() }
                        else "Manual · " + effectiveProfile.name.lowercase().replaceFirstChar { it.uppercase() },
                        modifier = Modifier.weight(2f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    QualityProfile.entries.forEach { profile ->
                        TextButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedProfile = profile
                                automaticQuality = false
                            }
                        ) {
                            Text(
                                if (!automaticQuality && selectedProfile == profile) {
                                    "• ${profile.name.lowercase().replaceFirstChar { it.uppercase() }}"
                                } else {
                                    profile.name.lowercase().replaceFirstChar { it.uppercase() }
                                }
                            )
                        }
                    }
                }
                Text(
                    "Active enforced preview budget: ≤${budget.maxParticles} particles · ${(budget.renderScale * 100).toInt()}% render scale · ${budget.targetFramesPerSecond} FPS",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Live: " + (averageFrameTimeMs?.let { String.format("%.1f ms / %d FPS", it, (1000.0 / it).toInt()) } ?: "collecting frame samples") +
                        " · ${runtimeSnapshot.availableMemoryMb} MB available · thermal ${runtimeSnapshot.thermalPressure.name.lowercase()}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Auto quality uses observed GLES limits, available memory, rolling GL frame time and Android thermal status. Manual profiles remain subject to emergency safety caps.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Engine status", style = MaterialTheme.typography.titleMedium)
                Text(engineStatus, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Scene persistence, live GLES scene submission and validated project backup/restore are implemented.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        nameDialogTarget?.let { (target, action) ->
            AlertDialog(
                onDismissRequest = { nameDialogTarget = null },
                title = { Text(if (action == "rename") "Rename project" else "Duplicate project") },
                text = {
                    OutlinedTextField(
                        value = nameDialogValue,
                        onValueChange = { nameDialogValue = it },
                        singleLine = true,
                        label = { Text("Project name") }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val requestedName = nameDialogValue.trim()
                        runCatching {
                            if (action == "rename") {
                                projectStore.rename(target.id, requestedName)
                            } else {
                                projectStore.duplicate(
                                    target.id,
                                    UUID.randomUUID().toString(),
                                    requestedName
                                )
                            }
                        }.onSuccess { result ->
                            if (action == "rename" && editorState.scene.id == target.id) {
                                editorState = SceneEditorState(result)
                            }
                            catalogMessage = if (action == "rename") "Project renamed." else "Independent copy created."
                            refreshProjectCatalog()
                        }.onFailure {
                            catalogMessage = "Project operation failed: ${it.message}"
                        }
                        nameDialogTarget = null
                    }) { Text(if (action == "rename") "Rename" else "Create copy") }
                },
                dismissButton = {
                    TextButton(onClick = { nameDialogTarget = null }) { Text("Cancel") }
                }
            )
        }
        deleteDialogTarget?.let { target ->
            AlertDialog(
                onDismissRequest = { deleteDialogTarget = null },
                title = { Text("Delete project?") },
                text = { Text("Delete \"${target.name}\"? This cannot be undone. Damaged projects cannot be deleted by this action.") },
                confirmButton = {
                    TextButton(onClick = {
                        runCatching { projectStore.delete(target.id) }
                            .onSuccess {
                                if (editorState.scene.id == target.id) {
                                    editorState = SceneEditorState(
                                        SceneDocument(
                                            id = UUID.randomUUID().toString(),
                                            name = "Untitled Project",
                                            width = 1080,
                                            height = 1920
                                        )
                                    )
                                    selectedNodeId = null
                                }
                                catalogMessage = "Project deleted."
                                refreshProjectCatalog()
                            }
                            .onFailure { catalogMessage = "Delete failed: ${it.message}" }
                        deleteDialogTarget = null
                    }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { deleteDialogTarget = null }) { Text("Cancel") }
                }
            )
        }

        Text(
            "Planned studios: Vagabond · Ice Flower · Koi Pond · Flame Lily · Higanbana",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
