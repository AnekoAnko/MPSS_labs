package com.example.lab7_autorotatemanager.presentation.analytics.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.logic.RecordPolicy
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsAction
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsState
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.StatusChip
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Recording switch, policy description, counters and the last DB error. */
@Composable
fun RecordingCard(state: AnalyticsState, onAction: (AnalyticsAction) -> Unit) {
    SectionCard(
        title = "Локальна БД · Room",
        subtitle = if (state.fastMode) "ШІ: «Біг» → прискорений запис кожні ${RecordPolicy.FAST_INTERVAL_MS} мс"
        else "Запис: Δ ≥ ${RecordPolicy.DEFAULT_MIN_DELTA.toInt()}° або кожні ${RecordPolicy.DEFAULT_HEARTBEAT_MS / 1000} с",
        trailing = { Switch(checked = state.recording, onCheckedChange = { onAction(AnalyticsAction.SetRecording(it)) }) }
    ) {
        if (state.fastMode) StatusChip("прискорений запис", AppTheme.status.warning)
        Text("Записів у таблиці sensor_records: ${state.recordCount}")
        Text("Записано за сесію: ${state.writes}")
        state.lastWrite?.let { Text("Останній: $it", style = MonoSmall) }
        state.error?.let { Text("Помилка БД: $it", color = MaterialTheme.colorScheme.error) }
    }
}

@PreviewLightDark
@Composable
private fun RecordingCardPreview() = PreviewSurface {
    RecordingCard(AnalyticsState(fastMode = true, recordCount = 512, writes = 40, lastWrite = "12:00:01 · 35.2° · біг"), onAction = {})
}
