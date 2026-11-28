package com.example.lab7_autorotatemanager.presentation.cloud

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.presentation.cloud.components.SyncDetails
import com.example.lab7_autorotatemanager.presentation.cloud.components.statusColor
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.StatusChip
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** Cloud sync card: renders state, sends actions, shows events. */
@Composable
fun CloudScreen(vm: CloudViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is CloudEvent.ShowMessage -> launch { snackbar.showSnackbar(event.text) }
            }
        }
    }

    CloudContent(state = state, onAction = vm::onAction)
}

/** Cloud sync card: status chip, switch, details and the manual send button. */
@Composable
fun CloudContent(state: CloudState, onAction: (CloudAction) -> Unit) {
    SectionCard(
        title = "Хмарна синхронізація",
        subtitle = "Firebase Realtime Database · offline-first",
        trailing = { Switch(checked = state.enabled, onCheckedChange = { onAction(CloudAction.SetEnabled(it)) }) }
    ) {
        StatusChip(state.status.label, state.status.statusColor())
        SyncDetails(state)
        OutlinedButton(onClick = { onAction(CloudAction.SendNow) }, enabled = state.enabled) { Text("Надіслати зараз") }
    }
}

@PreviewLightDark
@Composable
private fun CloudContentPreview() = PreviewSurface {
    CloudContent(CloudState(status = SyncStatus.PENDING, online = false, deviceId = "AR-1A2B3C4D", pendingCount = 7), onAction = {})
}
