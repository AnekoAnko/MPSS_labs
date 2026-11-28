package com.example.lab7_autorotatemanager.presentation.ble

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.ble.BleConnectionState
import com.example.lab7_autorotatemanager.domain.ble.BleDevice
import com.example.lab7_autorotatemanager.domain.ble.BleProfile
import com.example.lab7_autorotatemanager.presentation.ble.components.CommandPanel
import com.example.lab7_autorotatemanager.presentation.ble.components.ConnectionIndicator
import com.example.lab7_autorotatemanager.presentation.ble.components.DeviceItem
import com.example.lab7_autorotatemanager.presentation.ble.components.ScanControls
import com.example.lab7_autorotatemanager.presentation.ble.components.Terminal
import com.example.lab7_autorotatemanager.presentation.common.components.LabeledSwitch
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** BLE hub tab: renders state, sends actions, handles events (permission request). */
@Composable
fun BleScreen(vm: BleViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()

    // System permission dialog; the result goes back to the ViewModel as an action
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> vm.onAction(BleAction.PermissionsResult(result.values.all { it })) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is BleEvent.RequestPermissions -> permissionLauncher.launch(event.permissions)
            }
        }
    }

    BleContent(state = state, onAction = vm::onAction)
}

/** Scan, device list, status, commands, terminal. */
@Composable
fun BleContent(state: BleState, onAction: (BleAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ConnectionIndicator(state.connectionState, state.connectedDevice?.name)

        SectionCard(title = "Пристрої поруч", subtitle = "Знайдено: ${state.devices.size}") {
            ScanControls(
                isScanning = state.isScanning,
                canScan = state.connectionState == BleConnectionState.DISCONNECTED,
                onScan = { onAction(BleAction.ScanClick) },
                onStop = { onAction(BleAction.StopScan) }
            )
            if (state.devices.isEmpty() && !state.isScanning) {
                Text("Натисніть «Пошук пристроїв»", style = MaterialTheme.typography.bodySmall)
            }
            state.devices.forEach { device ->
                DeviceItem(
                    device = device,
                    isCurrent = device.address == state.connectedDevice?.address,
                    connectionState = state.connectionState,
                    onConnect = { onAction(BleAction.Connect(device)) },
                    onDisconnect = { onAction(BleAction.Disconnect) }
                )
            }
        }

        if (state.connectionState.isLinkUp) CommandPanel(state.lastStatus, state.commandText, onAction)

        SectionCard(
            title = "Термінал обміну",
            subtitle = "Logcat: BLE_MOCK",
            trailing = { TextButton(onClick = { onAction(BleAction.ClearLog) }) { Text("Очистити") } }
        ) {
            LabeledSwitch(
                label = "Імітувати перешкоди в ефірі",
                checked = state.interference,
                onCheckedChange = { onAction(BleAction.SetInterference(it)) },
                supportingText = "втрати пакетів 30 %, обриви зв'язку"
            )
            Terminal(state.log)
        }
    }
}

@PreviewLightDark
@Composable
private fun BleContentPreview() = PreviewSurface {
    BleContent(
        BleState(
            devices = listOf(BleDevice(BleProfile.DEVICE_NAME, BleProfile.DEVICE_ADDRESS, -58, true, listOf(BleProfile.SERVICE_AR_HUB))),
            connectionState = BleConnectionState.CONNECTED,
            connectedDevice = BleDevice(BleProfile.DEVICE_NAME, BleProfile.DEVICE_ADDRESS, -58, true),
            lastStatus = "relay=OFF"
        ),
        onAction = {}
    )
}
