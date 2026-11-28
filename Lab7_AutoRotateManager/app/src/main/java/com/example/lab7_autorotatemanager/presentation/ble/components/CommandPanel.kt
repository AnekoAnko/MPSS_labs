package com.example.lab7_autorotatemanager.presentation.ble.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.ble.BleAction
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Hub status, preset commands and a free-text command field (visible while connected). */
@Composable
fun CommandPanel(lastStatus: String?, commandText: String, onAction: (BleAction) -> Unit) {
    SectionCard(title = "Команди хабу", subtitle = "Статус (Notify): ${lastStatus ?: "—"}") {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PRESETS.forEach { cmd ->
                OutlinedButton(onClick = { onAction(BleAction.SendCommand(cmd)) }) { Text(cmd, style = MaterialTheme.typography.labelMedium) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = commandText,
                onValueChange = { onAction(BleAction.CommandChanged(it)) },
                label = { Text("Команда / дані") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { onAction(BleAction.SendCommand()) }, enabled = commandText.isNotBlank()) { Text("Надіслати") }
        }
    }
}

private val PRESETS = listOf("PING", "RELAY:ON", "RELAY:OFF", "GET_STATUS")

@PreviewLightDark
@Composable
private fun CommandPanelPreview() = PreviewSurface {
    CommandPanel(lastStatus = "relay=OFF;alarm=OFF", commandText = "PING", onAction = {})
}
