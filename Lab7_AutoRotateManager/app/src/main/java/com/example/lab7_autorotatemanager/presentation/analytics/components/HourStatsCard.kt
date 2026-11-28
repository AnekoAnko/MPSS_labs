package com.example.lab7_autorotatemanager.presentation.analytics.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.PeriodStats
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.MonoMedium
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** SQL aggregates for the last hour. */
@Composable
fun HourStatsCard(stats: PeriodStats?) {
    SectionCard(title = "За останню годину", subtitle = "SQL: COUNT / MIN / MAX / AVG") {
        if (stats == null || stats.count == 0) {
            Text("Даних ще немає", style = MaterialTheme.typography.bodySmall)
        } else {
            Text(
                "Записів: ${stats.count} · спрацювань: ${stats.triggers ?: 0}\n" +
                    "min ${fmt(stats.minValue)}° · max ${fmt(stats.maxValue)}° · avg ${fmt(stats.avgValue)}°",
                style = MonoMedium
            )
        }
    }
}

private fun fmt(value: Float?): String = if (value == null) "—" else "%.1f".format(value)

@PreviewLightDark
@Composable
private fun HourStatsCardPreview() = PreviewSurface {
    HourStatsCard(PeriodStats(count = 240, minValue = 2.1f, maxValue = 96.4f, avgValue = 24.8f, triggers = 3))
}
