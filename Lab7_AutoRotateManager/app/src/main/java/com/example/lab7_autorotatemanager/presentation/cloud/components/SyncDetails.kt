package com.example.lab7_autorotatemanager.presentation.cloud.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.cloud.CloudState
import com.example.lab7_autorotatemanager.presentation.common.components.LogLines
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Counters, last upload, error text, last JSON payload and the sync log. */
@Composable
fun SyncDetails(state: CloudState) {
    val small = MaterialTheme.typography.bodySmall
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Пристрій: ${state.deviceId} · мережа: ${if (state.online) "онлайн" else "офлайн"}", style = small)
        Text("Надіслано: ${state.sentCount} · у черзі (Pending): ${state.pendingCount}", style = small)
        state.lastSuccessTime?.let { Text("Останній запис: $it, key ${state.lastRecordKey}", style = small) }
        state.lastError?.let { Text("Помилка: $it", style = small, color = MaterialTheme.colorScheme.error) }
        state.lastPayloadJson?.let { Text(it, style = MonoSmall) }
        LogLines(state.recent, emptyText = "")
    }
}

@PreviewLightDark
@Composable
private fun SyncDetailsPreview() = PreviewSurface {
    SyncDetails(
        CloudState(
            deviceId = "AR-1A2B3C4D", sentCount = 42, pendingCount = 0, lastSuccessTime = "12:00:01",
            lastRecordKey = "-Nx1abc", lastPayloadJson = "{\"tilt\":12.5,\"activity\":\"STILL\"}",
            recent = listOf("12:00:01  ✓ 200 OK (авто): надіслано 1")
        )
    )
}
