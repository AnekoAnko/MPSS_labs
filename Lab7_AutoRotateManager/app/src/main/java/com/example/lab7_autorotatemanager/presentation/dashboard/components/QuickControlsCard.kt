package com.example.lab7_autorotatemanager.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.ActuatorSnapshot
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.presentation.common.components.LabeledSwitch
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardAction
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Switches for every actuator; commands go to the shared request bus. */
@Composable
fun QuickControlsCard(actuators: ActuatorSnapshot, onAction: (DashboardAction) -> Unit) {
    SectionCard(title = "Швидке керування") {
        LabeledSwitch("Прожектор", actuators.flashlight, { onAction(DashboardAction.Toggle(ActuatorType.FLASHLIGHT, it)) })
        LabeledSwitch("Сирена", actuators.siren, { onAction(DashboardAction.Toggle(ActuatorType.SIREN, it)) })
        LabeledSwitch("Лампа (реле)", actuators.lamp, { onAction(DashboardAction.Toggle(ActuatorType.LAMP, it)) })
        LabeledSwitch("Реле BLE-хаба", actuators.hubRelay, { onAction(DashboardAction.Toggle(ActuatorType.HUB_RELAY, it)) })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onAction(DashboardAction.Toggle(ActuatorType.VIBRATION, true)) }) { Text("Вібро-імпульс") }
            OutlinedButton(onClick = { onAction(DashboardAction.AllOff) }) { Text("Вимкнути все") }
        }
    }
}

@PreviewLightDark
@Composable
private fun QuickControlsCardPreview() = PreviewSurface {
    QuickControlsCard(ActuatorSnapshot(flashlight = true, siren = false, lamp = true), onAction = {})
}
