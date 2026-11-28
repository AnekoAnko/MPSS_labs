package com.example.lab7_autorotatemanager.data.local.mapper

import com.example.lab7_autorotatemanager.data.local.entity.ScenarioRecord
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule

fun ScenarioRule.toRecord() = ScenarioRecord(
    id = id,
    metric = metric.name,
    comparison = comparison.name,
    threshold = threshold,
    action = action.name,
    enabled = enabled,
    holdMs = holdMs
)

/** Unknown values (e.g. after an enum change) are skipped instead of crashing. */
fun ScenarioRecord.toRule(): ScenarioRule? = try {
    ScenarioRule(
        id = id,
        metric = Metric.valueOf(metric),
        comparison = Comparison.valueOf(comparison),
        threshold = threshold,
        action = ActuatorType.valueOf(action),
        enabled = enabled,
        holdMs = holdMs
    )
} catch (e: IllegalArgumentException) {
    null
}
