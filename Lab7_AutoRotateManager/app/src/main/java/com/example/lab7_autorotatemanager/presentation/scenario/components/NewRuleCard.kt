package com.example.lab7_autorotatemanager.presentation.scenario.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.presentation.common.components.DropdownPicker
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.scenario.RuleDraft
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioAction
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Form "IF metric comparison threshold THEN action" with validation and hold time. */
@Composable
fun NewRuleCard(draft: RuleDraft, error: String?, maxHoldMs: Long, onAction: (ScenarioAction) -> Unit) {
    SectionCard(title = "Нове правило") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Якщо")
            DropdownPicker(draft.metric.label, Metric.entries.map { it.label + ", " + it.unit }, onSelect = {
                onAction(ScenarioAction.DraftMetric(Metric.entries[it]))
            })
            DropdownPicker(draft.comparison.symbol, Comparison.entries.map { it.symbol }, onSelect = {
                onAction(ScenarioAction.DraftComparison(Comparison.entries[it]))
            })
        }
        OutlinedTextField(
            value = draft.threshold,
            onValueChange = { onAction(ScenarioAction.DraftThreshold(it)) },
            label = { Text("Поріг") },
            suffix = { Text(draft.metric.unit) },
            singleLine = true,
            isError = error != null,
            supportingText = {
                Text(error ?: "Допустимо ${draft.metric.min.toInt()}…${draft.metric.max.toInt()} ${draft.metric.unit}")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("тоді")
            DropdownPicker(draft.action.label, ActuatorType.entries.map { it.label }, onSelect = {
                onAction(ScenarioAction.DraftAction(ActuatorType.entries[it]))
            })
        }
        Text("Витримка: ${draft.holdMs} мс", style = MaterialTheme.typography.bodySmall)
        Slider(
            value = draft.holdMs.toFloat(),
            onValueChange = { onAction(ScenarioAction.DraftHold((it / 100f).toLong() * 100)) },
            valueRange = 0f..maxHoldMs.toFloat()
        )
        Button(onClick = { onAction(ScenarioAction.AddRule) }, enabled = error == null) { Text("Додати правило") }
    }
}

@PreviewLightDark
@Composable
private fun NewRuleCardPreview() = PreviewSurface {
    NewRuleCard(RuleDraft(threshold = "50"), error = "Для X допустимо -40…40 м/с²", maxHoldMs = 2_000, onAction = {})
}
