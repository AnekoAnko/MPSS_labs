package com.example.lab7_autorotatemanager.presentation.ble.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.ble.BleConnectionState
import com.example.lab7_autorotatemanager.domain.ble.BleDevice
import com.example.lab7_autorotatemanager.domain.ble.BleProfile
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Found device: name, address, RSSI and the Connect / Disconnect button. */
@Composable
fun DeviceItem(
    device: BleDevice,
    isCurrent: Boolean,
    connectionState: BleConnectionState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    ElevatedCard(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleSmall)
                Text("${device.address} · RSSI ${device.rssi} dBm", style = MaterialTheme.typography.bodySmall)
                Text(
                    if (BleProfile.SERVICE_AR_HUB in device.serviceUuids) "Сервіс: AR Hub" else "Non-connectable",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            when {
                !device.connectable -> Unit
                isCurrent && connectionState != BleConnectionState.DISCONNECTED ->
                    OutlinedButton(onClick = onDisconnect) { Text("Відключити") }
                else -> Button(onClick = onConnect, enabled = connectionState == BleConnectionState.DISCONNECTED) {
                    Text("Підключити")
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DeviceItemPreview() = PreviewSurface {
    DeviceItem(
        device = BleDevice(BleProfile.DEVICE_NAME, BleProfile.DEVICE_ADDRESS, rssi = -58, connectable = true, serviceUuids = listOf(BleProfile.SERVICE_AR_HUB)),
        isCurrent = false,
        connectionState = BleConnectionState.DISCONNECTED,
        onConnect = {},
        onDisconnect = {}
    )
}
