package com.example.lab7_autorotatemanager.presentation.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.presentation.analytics.components.ChartCard
import com.example.lab7_autorotatemanager.presentation.analytics.components.HourStatsCard
import com.example.lab7_autorotatemanager.presentation.analytics.components.RecordingCard
import com.example.lab7_autorotatemanager.presentation.analytics.components.TriggerHistoryCard
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** Analytics tab: chart from Room, hourly stats, trigger history. */
@Composable
fun AnalyticsScreen(vm: AnalyticsViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AnalyticsEvent.ShowMessage -> launch { snackbar.showSnackbar(event.text) }
            }
        }
    }

    AnalyticsContent(state = state, onAction = vm::onAction)
}

// Stateless content: state in, actions out.
@Composable
fun AnalyticsContent(state: AnalyticsState, onAction: (AnalyticsAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RecordingCard(state, onAction)
        ChartCard(state.points, state.threshold, AnalyticsViewModel.CHART_POINTS)
        HourStatsCard(state.hourStats)
        TriggerHistoryCard(state.history, state.threshold)
        OutlinedButton(onClick = { onAction(AnalyticsAction.ClearHistory) }, modifier = Modifier.fillMaxWidth()) {
            Text("Очистити історію")
        }
    }
}

@PreviewLightDark
@Composable
private fun AnalyticsContentPreview() = PreviewSurface {
    AnalyticsContent(AnalyticsState(recordCount = 120, writes = 12), onAction = {})
}
