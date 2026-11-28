package com.example.lab7_autorotatemanager.presentation.dashboard.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.dashboard.RecordItem
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Last records from Room: time, tilt, activity, trigger and sync marks. */
@Composable
fun RecentRecordsCard(records: List<RecordItem>, total: Int) {
    SectionCard(title = "Останні записи", subtitle = "Room · усього $total") {
        if (records.isEmpty()) Text("Записів ще немає", style = MaterialTheme.typography.bodySmall)
        records.forEach { r ->
            Text(
                "${r.time}  ${"%5.1f".format(r.tilt)}°  ${r.activity.take(7).padEnd(7)}  " +
                    (if (r.triggered) "⚠ " else "  ") + if (r.synced) "☁" else "⏳",
                style = MonoSmall,
                color = if (r.triggered) AppTheme.status.critical else Color.Unspecified
            )
        }
        Text(
            "☁ — у хмарі, ⏳ — чекає синхронізації, ⚠ — спрацювання",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@PreviewLightDark
@Composable
private fun RecentRecordsCardPreview() = PreviewSurface {
    RecentRecordsCard(
        listOf(
            RecordItem("12:00:05", 95.2f, "PORTRAIT", "ANOMALY", triggered = true, synced = false),
            RecordItem("12:00:00", 12.4f, "PORTRAIT", "STILL", triggered = false, synced = true)
        ),
        total = 120
    )
}
