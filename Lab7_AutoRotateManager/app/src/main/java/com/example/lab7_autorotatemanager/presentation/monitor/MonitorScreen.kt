package com.example.lab7_autorotatemanager.presentation.monitor

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.presentation.common.components.AlertBanner
import com.example.lab7_autorotatemanager.presentation.common.components.AlertLevel
import com.example.lab7_autorotatemanager.presentation.common.components.LabeledSwitch
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.monitor.components.AccelerometerCard
import com.example.lab7_autorotatemanager.presentation.monitor.components.OrientationCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/**
 * Sensor tab: renders state and sends actions.
 * [header] hosts cards from other modules (cloud sync, AI).
 */
@Composable
fun MonitorScreen(vm: MonitorViewModel, header: @Composable () -> Unit = {}) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // One-off events
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is MonitorEvent.RotateScreen -> context.findActivity()?.requestedOrientation = event.orientation.toRequestedOrientation()
            }
        }
    }

    MonitorContent(state = state, onAction = vm::onAction, header = header)
}

// Stateless content: state in, actions out.
@Composable
fun MonitorContent(
    state: MonitorState,
    onAction: (MonitorAction) -> Unit,
    header: @Composable () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!state.sensorAvailable) AlertBanner("Акселерометр недоступний на цьому пристрої", AlertLevel.WARNING)

        header()

        AccelerometerCard(state.x, state.y, state.z)
        OrientationCard(state.orientation, state.x, state.y, state.screenAngle)
        SectionCard(title = "Автоповорот") {
            LabeledSwitch(
                label = "Керувати поворотом екрана",
                checked = state.autoRotate,
                onCheckedChange = { onAction(MonitorAction.SetAutoRotate(it)) },
                supportingText = if (state.isRunning) "сенсор працює · 20 Гц" else "сенсор зупинено"
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MonitorContentPreview() = PreviewSurface {
    MonitorContent(
        state = MonitorState(x = 1.2f, y = 9.6f, z = 0.8f, screenAngle = 7f, isRunning = true),
        onAction = {}
    )
}

/** LocalContext may be an Activity wrapped in a ContextWrapper. */
private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
