package com.example.lab7_autorotatemanager.presentation.ai.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.ai.AiState
import com.example.lab7_autorotatemanager.presentation.common.components.LogLines
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Diagnostics: window fill, inference count and time, worker thread, model file, class changes. */
@Composable
fun InferenceStats(state: AiState) {
    Column {
        Text(
            "Вікно ${state.bufferFill}/${state.bufferSize} · inference #${state.inferenceCount} · " +
                "${"%.2f".format(state.avgInferenceMs)} мс (сер.) · пропущено ${state.skippedWindows}",
            style = MonoSmall
        )
        state.workerThread?.let { Text("Потік inference: $it", style = MonoSmall) }
        state.modelInfo?.let {
            Text("${it.fileName} · ${"%.1f".format(it.sizeBytes / 1024f)} КБ · ${it.describe()}", style = MonoSmall)
        }
        LogLines(state.history, emptyText = "")
    }
}

@PreviewLightDark
@Composable
private fun InferenceStatsPreview() = PreviewSurface {
    InferenceStats(AiPreviewData.running)
}
