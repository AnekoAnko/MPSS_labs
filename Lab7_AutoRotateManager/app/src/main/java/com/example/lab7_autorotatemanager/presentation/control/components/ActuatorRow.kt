package com.example.lab7_autorotatemanager.presentation.control.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.common.components.StatusDot
import com.example.lab7_autorotatemanager.presentation.control.ActuatorStatus
import com.example.lab7_autorotatemanager.presentation.control.ControlSource
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** One actuator: state dot, name, hardware note, who changed it last, switch. */
@Composable
fun ActuatorRow(title: String, status: ActuatorStatus, note: String, onToggle: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StatusDot(if (status.on) AppTheme.status.warning else AppTheme.status.idle, size = 12.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            status.changedAt?.let {
                Text("$it · ${status.source.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }
        Switch(checked = status.on, onCheckedChange = onToggle)
    }
}

@PreviewLightDark
@Composable
private fun ActuatorRowPreview() = PreviewSurface {
    ActuatorRow("Сирена (вібрація + звук)", ActuatorStatus(on = true, source = ControlSource.AUTO, changedAt = "12:00:01"), "VibratorManager + ToneGenerator", onToggle = {})
}
