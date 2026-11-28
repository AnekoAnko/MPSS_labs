package com.example.lab7_autorotatemanager.presentation.ble.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Scan button with progress and a Stop button while scanning. */
@Composable
fun ScanControls(isScanning: Boolean, canScan: Boolean, onScan: () -> Unit, onStop: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onScan, enabled = !isScanning && canScan) { Text("Пошук пристроїв") }
            if (isScanning) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                TextButton(onClick = onStop) { Text("Стоп") }
            }
        }
        if (isScanning) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text("Сканування ефіру…", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@PreviewLightDark
@Composable
private fun ScanControlsPreview() = PreviewSurface {
    ScanControls(isScanning = true, canScan = true, onScan = {}, onStop = {})
}
