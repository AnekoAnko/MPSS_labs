package com.example.lab7_autorotatemanager.presentation.control.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.logic.DecisionEngine
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.control.ControlAction
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Automatic rule "IF tilt > threshold": current tilt, threshold slider, hysteresis and hold time. */
@Composable
fun DecisionEngineCard(
    autoEnabled: Boolean,
    tilt: Float,
    threshold: Float,
    hysteresis: Float,
    holdMs: Long,
    onAction: (ControlAction) -> Unit
) {
    val over = tilt > threshold
    SectionCard(
        title = "DecisionEngine (авто)",
        subtitle = "IF нахил > ${"%.0f".format(threshold)}° THEN сирена + прожектор",
        trailing = { Switch(checked = autoEnabled, onCheckedChange = { onAction(ControlAction.SetAutoEnabled(it)) }) }
    ) {
        Text("Нахил від вертикалі: ${"%.1f".format(tilt)}°", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(
            progress = { (tilt / 180f).coerceIn(0f, 1f) },
            color = if (over) AppTheme.status.critical else AppTheme.status.ok,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Поріг ${"%.0f".format(threshold)}° · гістерезис ${"%.0f".format(hysteresis)}° · витримка $holdMs мс",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = threshold,
            onValueChange = { onAction(ControlAction.SetThreshold(it)) },
            valueRange = DecisionEngine.MIN_THRESHOLD..DecisionEngine.MAX_THRESHOLD
        )
    }
}

@PreviewLightDark
@Composable
private fun DecisionEngineCardPreview() = PreviewSurface {
    DecisionEngineCard(autoEnabled = true, tilt = 72f, threshold = 60f, hysteresis = 10f, holdMs = 300, onAction = {})
}
