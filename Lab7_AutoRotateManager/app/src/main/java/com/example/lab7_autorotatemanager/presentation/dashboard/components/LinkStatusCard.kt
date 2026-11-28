package com.example.lab7_autorotatemanager.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.common.components.StatusDot
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Compact link card (cloud or BLE hub): colored dot + a few status lines. */
@Composable
fun LinkStatusCard(title: String, ok: Boolean, warn: Boolean, lines: List<String>, modifier: Modifier = Modifier) {
    val color = when {
        !ok -> AppTheme.status.critical
        warn -> AppTheme.status.warning
        else -> AppTheme.status.ok
    }
    ElevatedCard(modifier, colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusDot(color)
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            lines.forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LinkStatusCardPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LinkStatusCard("Хмара", ok = true, warn = true, lines = listOf("онлайн", "у черзі: 3"), modifier = Modifier.weight(1f))
        LinkStatusCard("BLE-хаб", ok = false, warn = false, lines = listOf("Disconnected"), modifier = Modifier.weight(1f).fillMaxWidth())
    }
}
