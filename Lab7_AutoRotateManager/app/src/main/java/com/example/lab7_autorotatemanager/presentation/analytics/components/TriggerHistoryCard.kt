package com.example.lab7_autorotatemanager.presentation.analytics.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.analytics.TriggerItem
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.MonoMedium
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Alarm triggers stored in Room, newest first. */
@Composable
fun TriggerHistoryCard(history: List<TriggerItem>, threshold: Float) {
    SectionCard(title = "Історія спрацювань", subtitle = "система безпеки") {
        if (history.isEmpty()) {
            Text("Спрацювань ще не було (нахиліть пристрій понад ${threshold.toInt()}°)", style = MaterialTheme.typography.bodySmall)
        }
        history.forEach { r ->
            Text("${r.time}  ${"%.1f".format(r.value)}°  ${r.orientation}", style = MonoMedium, color = AppTheme.status.critical)
        }
    }
}

@PreviewLightDark
@Composable
private fun TriggerHistoryCardPreview() = PreviewSurface {
    TriggerHistoryCard(listOf(TriggerItem("12:00:05", 95.2f, "PORTRAIT")), threshold = 60f)
}
