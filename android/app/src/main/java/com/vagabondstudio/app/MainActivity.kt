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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vagabondstudio.app.graphics.StudioGlSurfaceView
import com.vagabondstudio.app.quality.QualityProfile
import com.vagabondstudio.app.quality.budget

class MainActivity : ComponentActivity() {
    private var previewView: StudioGlSurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineStatus = loadNativeEngineStatus()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudioHome(
                        engineStatus = engineStatus,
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
    onPreviewCreated: (StudioGlSurfaceView) -> Unit
) {
    var automaticQuality by remember { mutableStateOf(true) }
    var selectedProfile by remember { mutableStateOf(QualityProfile.BALANCED) }
    var graphicsStatus by remember { mutableStateOf("Starting OpenGL ES preview…") }
    val budget = selectedProfile.budget()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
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
                    modifier = Modifier.fillMaxWidth().height(270.dp),
                    factory = { context ->
                        StudioGlSurfaceView(context) { status -> graphicsStatus = status }.also {
                            onPreviewCreated(it)
                            it.onResume()
                        }
                    }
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
                        onClick = { automaticQuality = true }
                    ) {
                        Text(if (automaticQuality) "Auto ✓" else "Auto")
                    }
                    Text(
                        if (automaticQuality) "Automatic policy · Balanced startup profile"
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
                    "Scene editor, project saving and export are the next milestones.",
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
