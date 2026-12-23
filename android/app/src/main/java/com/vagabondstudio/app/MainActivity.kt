package com.vagabondstudio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineStatus = rememberEngineStatus()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudioHome(engineStatus = engineStatus)
                }
            }
        }
    }
}

private fun rememberEngineStatus(): String {
    return try {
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
private fun StudioHome(engineStatus: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Vagabond Studio", style = MaterialTheme.typography.headlineLarge)
        Text("A native creative workspace for procedural scenes.")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Foundation build", style = MaterialTheme.typography.titleMedium)
                Text("Project setup is in progress. Scene editing and export are not implemented yet.")
                Text("Engine: $engineStatus", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Planned studios: Vagabond · Ice Flower · Koi Pond · Flame Lily · Higanbana")
    }
}
