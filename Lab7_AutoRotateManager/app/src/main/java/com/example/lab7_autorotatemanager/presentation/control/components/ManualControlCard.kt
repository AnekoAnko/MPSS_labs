package com.example.lab7_autorotatemanager.presentation.control.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.control.ControlAction
import com.example.lab7_autorotatemanager.presentation.control.ControlState
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Manual switches for the floodlight, siren and virtual lamp plus "all off". */
@Composable
fun ManualControlCard(s: ControlState, onAction: (ControlAction) -> Unit) {
    SectionCard(title = "Manual Control") {
        ActuatorRow(
            title = "Прожектор (ліхтарик)",
            status = s.flashlight,
            note = if (s.hasFlash) "CameraManager.setTorchMode" else "немає спалаху → імітація",
            onToggle = { onAction(ControlAction.SetFlashlight(it)) }
        )
        ActuatorRow(
            title = "Сирена (вібрація + звук)",
            status = s.siren,
            note = if (s.hasVibrator) "VibratorManager + ToneGenerator" else "немає вібромотора → лише звук",
            onToggle = { onAction(ControlAction.SetSiren(it)) }
        )
        ActuatorRow(
            title = "Віртуальна лампа",
            status = s.lamp,
            note = "стан лише в UI та у Firebase",
            onToggle = { onAction(ControlAction.SetLamp(it)) }
        )
        OutlinedButton(onClick = { onAction(ControlAction.AllOff) }, modifier = Modifier.fillMaxWidth()) {
            Text("Вимкнути все")
        }
    }
}

@PreviewLightDark
@Composable
private fun ManualControlCardPreview() = PreviewSurface {
    ManualControlCard(ControlState(hasFlash = false, hasVibrator = true), onAction = {})
}
