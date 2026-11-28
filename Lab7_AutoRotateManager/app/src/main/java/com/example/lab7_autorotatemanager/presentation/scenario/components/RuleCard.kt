package com.example.lab7_autorotatemanager.presentation.scenario.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.presentation.common.components.StatusChip
import com.example.lab7_autorotatemanager.presentation.scenario.RuleItem
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Stored rule: text, hold time, active mark, enable switch, delete button. */
@Composable
fun RuleCard(item: RuleItem, onToggle: (Boolean) -> Unit, onDelete: () -> Unit) {
    val r = item.rule
    val status = AppTheme.status
    ElevatedCard(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (item.active) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(r.describe(), style = MaterialTheme.typography.titleSmall)
                Text("витримка ${r.holdMs} мс", style = MaterialTheme.typography.bodySmall)
                if (item.active) StatusChip("АКТИВНЕ", status.critical)
            }
            Switch(checked = r.enabled, onCheckedChange = onToggle)
            TextButton(onClick = onDelete) { Text("✕") }
        }
    }
}

@PreviewLightDark
@Composable
private fun RuleCardPreview() = PreviewSurface {
    RuleCard(
        RuleItem(ScenarioRule(id = 1, metric = Metric.X, comparison = Comparison.GREATER, threshold = 10f, action = ActuatorType.VIBRATION), active = true),
        onToggle = {},
        onDelete = {}
    )
}
