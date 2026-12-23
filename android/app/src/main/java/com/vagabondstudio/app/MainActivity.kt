package com.vagabondstudio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vagabondstudio.app.editor.SceneEditOutcome
import com.vagabondstudio.app.editor.SceneEditorState
import com.vagabondstudio.app.graphics.StudioGlSurfaceView
import com.vagabondstudio.app.model.SceneDocument
import com.vagabondstudio.app.model.SceneNode
import com.vagabondstudio.app.model.SceneNodeType
import com.vagabondstudio.app.storage.SceneProjectStore
import com.vagabondstudio.app.quality.QualityProfile
import com.vagabondstudio.app.quality.budget
import java.io.File
import java.util.UUID

class MainActivity : ComponentActivity() {
    private var previewView: StudioGlSurfaceView? = null
    private lateinit var projectStore: SceneProjectStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineStatus = loadNativeEngineStatus()
        projectStore = SceneProjectStore(File(filesDir, "projects"))
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudioHome(
                        engineStatus = engineStatus,
                        projectStore = projectStore,
                        onPreviewCreated = { previewView = it }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        previewView?.onResume()
    }

    override fun onPause() {
        previewView?.onPause()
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
    onPreviewCreated: (StudioGlSurfaceView) -> Unit
) {
    var automaticQuality by remember { mutableStateOf(true) }
    var selectedProfile by remember { mutableStateOf(QualityProfile.BALANCED) }
    var graphicsStatus by remember { mutableStateOf("Starting OpenGL ES preview…") }
    var previewSurface by remember { mutableStateOf<StudioGlSurfaceView?>(null) }
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    val initialScene = remember(projectStore) {
        projectStore.listProjectIds().firstOrNull()
            ?.let { runCatching { projectStore.load(it) }.getOrNull() }
            ?: SceneDocument(
                id = "project-${UUID.randomUUID()}",
                name = "Untitled Scene",
                width = 1080,
                height = 1920
            )
    }
    var editorState by remember { mutableStateOf(SceneEditorState(initialScene)) }
    var editorMessage by remember {
        mutableStateOf(if (initialScene.nodes.isEmpty()) "New project · add a layer to begin." else "Restored ${initialScene.name}")
    }
    val budget = selectedProfile.budget()
    val selectedNode = editorState.scene.nodes.firstOrNull { it.id == selectedNodeId }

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

    fun addLayer(type: SceneNodeType) {
        val color = when (type) {
            SceneNodeType.FLOWER -> Triple(0.98f, 0.34f, 0.66f)
            SceneNodeType.WATER_SURFACE -> Triple(0.18f, 0.72f, 0.96f)
            SceneNodeType.ICE_CRYSTAL -> Triple(0.48f, 0.84f, 1f)
            SceneNodeType.PARTICLE_EMITTER -> Triple(1f, 0.76f, 0.24f)
            SceneNodeType.IMAGE_GLYPH_FIELD -> Triple(0.76f, 0.58f, 1f)
            SceneNodeType.POINT_CLOUD -> Triple(0.92f, 0.95f, 1f)
        }
        val node = SceneNode(
            id = UUID.randomUUID().toString(), type = type,
            red = color.first, green = color.second, blue = color.third
        )
        applyEdit(editorState.addNode(node))
        selectedNodeId = node.id
    }

    fun updateSelected(transform: (SceneNode) -> SceneNode) {
        val id = selectedNodeId ?: return
        applyEdit(editorState.updateNode(id, transform))
    }

    LaunchedEffect(editorState.scene, previewSurface) {
        previewSurface?.submitScene(editorState.scene)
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
                AndroidView(
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    factory = { context ->
                        StudioGlSurfaceView(context) { status -> graphicsStatus = status }.also {
                            previewSurface = it
                            onPreviewCreated(it)
                            it.onResume()
                        }
                    }
                )
                Text(
                    "Live preview is generated from the selected scene layers and their editable properties.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Scene editor · ${editorState.scene.name}", style = MaterialTheme.typography.titleMedium)
                Text("Add elements without writing code.", style = MaterialTheme.typography.bodySmall)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            runCatching { projectStore.save(editorState.scene) }
                                .onSuccess { editorMessage = "Saved locally · ${editorState.scene.name}" }
                                .onFailure { error ->
                                    editorMessage = "Save failed · ${error.message ?: "storage error"}"
                                }
                        }
                    ) { Text("Save project") }
                    TextButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            runCatching { projectStore.load(editorState.scene.id) }
                                .onSuccess { loaded ->
                                    if (loaded == null) {
                                        editorMessage = "No saved version for this project."
                                    } else {
                                        editorState = SceneEditorState(loaded)
                                        editorMessage = "Project restored · ${loaded.name}"
                                    }
                                }
                                .onFailure { error ->
                                    editorMessage = "Restore failed · ${error.message ?: "file error"}"
                                }
                        }
                    ) { Text("Restore saved") }
                }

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

                Text("Layers (${editorState.scene.nodes.size})", style = MaterialTheme.typography.titleSmall)
                if (editorState.scene.nodes.isEmpty()) {
                    Text("No layers yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    editorState.scene.nodes.forEachIndexed { index, node ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            TextButton(
                                modifier = Modifier.weight(1f),
                                onClick = { selectedNodeId = node.id }
                            ) {
                                Text(
                                    "${if (selectedNodeId == node.id) "● " else ""}${index + 1}. ${node.type.name.lowercase().replace('_', ' ')}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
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
                            TextButton(onClick = { applyEdit(editorState.removeNode(node.id)) }) {
                                Text("Remove")
                            }
                        }
                    }
                }
                selectedNode?.let { node ->
                    Text("Properties · ${node.type.name.lowercase().replace('_', ' ')}", style = MaterialTheme.typography.titleSmall)
                    Text("Position X · ${node.x.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Slider(value = node.x.coerceIn(-500f, 500f), onValueChange = { value -> updateSelected { it.copy(x = value) } }, valueRange = -500f..500f)
                    Text("Position Y · ${node.y.toInt()}", style = MaterialTheme.typography.bodySmall)
                    Slider(value = node.y.coerceIn(-500f, 500f), onValueChange = { value -> updateSelected { it.copy(y = value) } }, valueRange = -500f..500f)
                    Text("Scale · ${"%.2f".format(node.scale)}", style = MaterialTheme.typography.bodySmall)
                    Slider(value = node.scale.coerceIn(0.1f, 4f), onValueChange = { value -> updateSelected { it.copy(scale = value) } }, valueRange = 0.1f..4f)
                    Text("Rotation · ${Math.toDegrees(node.rotationRadians.toDouble()).toInt()}°", style = MaterialTheme.typography.bodySmall)
                    Slider(value = node.rotationRadians.coerceIn(-3.14f, 3.14f), onValueChange = { value -> updateSelected { it.copy(rotationRadians = value) } }, valueRange = -3.14f..3.14f)
                    Text("Opacity · ${(node.opacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(value = node.opacity, onValueChange = { value -> updateSelected { it.copy(opacity = value) } }, valueRange = 0f..1f)
                    Text("Color presets", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { updateSelected { it.copy(red = 0.98f, green = 0.30f, blue = 0.58f) } }) { Text("Rose") }
                        TextButton(onClick = { updateSelected { it.copy(red = 0.10f, green = 0.78f, blue = 0.95f) } }) { Text("Aqua") }
                        TextButton(onClick = { updateSelected { it.copy(red = 0.60f, green = 0.78f, blue = 1f) } }) { Text("Ice") }
                        TextButton(onClick = { updateSelected { it.copy(red = 1f, green = 0.72f, blue = 0.18f) } }) { Text("Gold") }
                    }
                } ?: Text("Select a layer to edit its properties.", style = MaterialTheme.typography.bodySmall)

                Text(editorMessage, style = MaterialTheme.typography.bodySmall)
                Text(
                    "Local save uses a versioned, checksummed project file with a last-known-good recovery copy.",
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
                        if (automaticQuality) "Startup Balanced profile"
                        else "Manual profile selected",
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
                    "${budget.maxParticles} particle budget · ${(budget.renderScale * 100).toInt()}% render scale · ${budget.targetFramesPerSecond} FPS target",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Budgets are provisional. Live device telemetry and automatic adaptation are not connected yet.",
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
                    "Scene persistence, renderer binding and export are the next milestones.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text(
            "Planned studios: Vagabond · Ice Flower · Koi Pond · Flame Lily · Higanbana",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
