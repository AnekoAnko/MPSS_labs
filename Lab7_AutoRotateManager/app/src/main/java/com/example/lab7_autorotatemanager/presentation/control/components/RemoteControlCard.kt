package com.example.lab7_autorotatemanager.presentation.control.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.RemoteConnection
import com.example.lab7_autorotatemanager.domain.model.RemoteMode
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.StatusChip
import com.example.lab7_autorotatemanager.presentation.control.ControlState
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Cloud command channel: connection state, mode, last command and feedback status. */
@Composable
fun RemoteControlCard(s: ControlState) {
    val color = when (s.remoteConnection) {
        RemoteConnection.CONNECTED -> AppTheme.status.ok
        RemoteConnection.CONNECTING -> AppTheme.status.warning
        RemoteConnection.ERROR -> AppTheme.status.critical
        RemoteConnection.DISCONNECTED -> AppTheme.status.idle
    }
    val small = MaterialTheme.typography.bodySmall
    SectionCard(title = "Дистанційне керування", subtitle = "Режим: ${s.remoteMode.label}") {
        StatusChip(s.remoteConnection.label, color)
        s.remoteDetails?.let { Text(it, style = small) }
        s.lastCommandRaw?.let {
            Text("Остання команда (${s.lastCommandTime}):", style = small)
            Text(it, style = MonoSmall)
        }
        s.feedbackStatus?.let { Text("Зворотний зв'язок: $it", style = small) }
    }
}

@PreviewLightDark
@Composable
private fun RemoteControlCardPreview() = PreviewSurface {
    RemoteControlCard(
        ControlState(
            remoteMode = RemoteMode.SSE,
            remoteConnection = RemoteConnection.CONNECTED,
            remoteDetails = "SSE, слухач на control/",
            lastCommandRaw = "{\"led_status\":true}",
            lastCommandTime = "12:00:01",
            feedbackStatus = "✓ status/AR-1A2B3C4D оновлено"
        )
    )
}
