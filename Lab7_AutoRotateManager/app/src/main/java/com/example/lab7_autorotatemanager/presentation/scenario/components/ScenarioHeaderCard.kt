package com.example.lab7_autorotatemanager.presentation.scenario.components

import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioAction
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioState
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Master switch, live values seen by the rules and the noise filter. */
@Composable
fun ScenarioHeaderCard(s: ScenarioState, onAction: (ScenarioAction) -> Unit) {
    SectionCard(
        title = "Smart-сценарії",
        subtitle = "IF умова THEN дія · спрацювань: ${s.firedCount}",
        trailing = { Switch(checked = s.enabled, onCheckedChange = { onAction(ScenarioAction.SetEnabled(it)) }) }
    ) {
        Text(
            "X=${"%.1f".format(s.x)}  Y=${"%.1f".format(s.y)}  Z=${"%.1f".format(s.z)}  " +
                "|a|−g=${"%.1f".format(s.dynamic)}  нахил=${"%.0f".format(s.tilt)}°",
            style = MonoSmall
        )
        NoiseSelector(s.noise) { onAction(ScenarioAction.SetNoise(it)) }
    }
}

@PreviewLightDark
@Composable
private fun ScenarioHeaderCardPreview() = PreviewSurface {
    ScenarioHeaderCard(ScenarioState(x = 0.3f, y = 9.7f, z = 0.5f, firedCount = 3), onAction = {})
}
