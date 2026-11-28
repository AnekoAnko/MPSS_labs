package com.example.lab7_autorotatemanager.presentation.scenario.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.NoiseLevel
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Median filter window: 1 (off), 3, 5, 9 samples. */
@Composable
fun NoiseSelector(selected: NoiseLevel, onSelect: (NoiseLevel) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Шумопоглинання (медіанний фільтр)", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            NoiseLevel.entries.forEach { level ->
                FilterChip(
                    selected = level == selected,
                    onClick = { onSelect(level) },
                    label = { Text(level.window.toString()) }
                )
            }
        }
        Text(
            "Зараз: ${selected.label}. 1 — без фільтра (для тесту «Хибне спрацювання»).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@PreviewLightDark
@Composable
private fun NoiseSelectorPreview() = PreviewSurface {
    NoiseSelector(NoiseLevel.MEDIUM, onSelect = {})
}
