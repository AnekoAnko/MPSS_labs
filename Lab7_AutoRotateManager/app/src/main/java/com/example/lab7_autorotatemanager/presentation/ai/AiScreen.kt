package com.example.lab7_autorotatemanager.presentation.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.presentation.ai.components.AiPreviewData
import com.example.lab7_autorotatemanager.presentation.ai.components.InferenceStats
import com.example.lab7_autorotatemanager.presentation.ai.components.PredictionSummary
import com.example.lab7_autorotatemanager.presentation.ai.components.ProbabilityBar
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** AI Insights card: renders state, sends actions, shows events. */
@Composable
fun AiScreen(vm: AiViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is AiEvent.ShowMessage -> launch { snackbar.showSnackbar(event.text) }
            }
        }
    }

    AiContent(state = state, onAction = vm::onAction)
}

/** Live prediction: class, probabilities, inference time. */
@Composable
fun AiContent(state: AiState, onAction: (AiAction) -> Unit) {
    SectionCard(
        title = "AI Insights",
        subtitle = "On-device · TensorFlow Lite · без мережі",
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        trailing = { Switch(checked = state.enabled, onCheckedChange = { onAction(AiAction.SetEnabled(it)) }) }
    ) {
        PredictionSummary(state)
        ActivityClass.entries.forEach { cls ->
            ProbabilityBar(cls, state.prediction?.probabilities?.getOrNull(cls.ordinal) ?: 0f)
        }
        InferenceStats(state)
    }
}

@PreviewLightDark
@Composable
private fun AiContentPreview() = PreviewSurface {
    AiContent(AiPreviewData.running, onAction = {})
}
