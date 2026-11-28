package com.example.lab7_autorotatemanager.presentation.control

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.common.components.AlertBanner
import com.example.lab7_autorotatemanager.presentation.common.components.AlertLevel
import com.example.lab7_autorotatemanager.presentation.common.components.LogLines
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.control.components.DecisionEngineCard
import com.example.lab7_autorotatemanager.presentation.control.components.ManualControlCard
import com.example.lab7_autorotatemanager.presentation.control.components.RemoteControlCard
import com.example.lab7_autorotatemanager.presentation.control.components.VirtualLampCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** Control tab: renders state, sends actions, shows events. */
@Composable
fun ControlScreen(vm: ControlViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is ControlEvent.ShowMessage -> launch { snackbar.showSnackbar(event.text) }
            }
        }
    }

    ControlContent(s = state, onAction = vm::onAction)
}

/** DecisionEngine, virtual lamp, manual control, cloud commands, log. */
@Composable
fun ControlContent(s: ControlState, onAction: (ControlAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (s.alarmActive) {
            AlertBanner("ТРИВОГА: нахил ${"%.0f".format(s.tilt)}° > ${"%.0f".format(s.threshold)}°", AlertLevel.CRITICAL)
        }
        if (s.aiAlarm) AlertBanner("ТРИВОГА (ШІ): розпізнано аномальну вібрацію", AlertLevel.CRITICAL)

        DecisionEngineCard(s.autoEnabled, s.tilt, s.threshold, s.hysteresis, s.holdMs, onAction)
        VirtualLampCard(s.lamp)
        ManualControlCard(s, onAction)
        RemoteControlCard(s)
        SectionCard(title = "Журнал подій", subtitle = "Logcat: Control") {
            LogLines(s.log)
        }
    }
}

@PreviewLightDark
@Composable
private fun ControlContentPreview() = PreviewSurface {
    ControlContent(
        ControlState(tilt = 75f, alarmActive = true, log = listOf("12:00:01  ТРИВОГА: нахил 75° > поріг 60°")),
        onAction = {}
    )
}
