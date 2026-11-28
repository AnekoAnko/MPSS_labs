package com.example.lab7_autorotatemanager.presentation.ai.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.presentation.ai.AiState
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import com.example.lab7_autorotatemanager.presentation.theme.color

/** Headline: model status, or the current prediction with the confirmed class. */
@Composable
fun PredictionSummary(state: AiState) {
    val prediction = state.prediction
    val small = MaterialTheme.typography.bodySmall
    when {
        state.modelError != null -> Text("Помилка моделі: ${state.modelError}", color = MaterialTheme.colorScheme.error)
        !state.enabled -> Text("Класифікацію вимкнено", style = small)
        state.modelInfo == null -> Text("Завантаження моделі…", style = small)
        prediction == null -> Text("Накопичення вікна: ${state.bufferFill}/${state.bufferSize} вимірів…", style = small)
        else -> {
            Text(
                "Current Activity: ${prediction.format()}",
                style = MaterialTheme.typography.titleLarge,
                color = prediction.best.color()
            )
            Text("Прогноз: ${prediction.best.label} · підтверджено: ${state.stable.label}", style = small)
        }
    }
    // Side effects of the confirmed class
    when (state.stable) {
        ActivityClass.RUNNING -> Text("→ запис у БД прискорено", color = ActivityClass.RUNNING.color(), style = small)
        ActivityClass.ANOMALY -> Text("→ сирена + прожектор", color = ActivityClass.ANOMALY.color(), style = small)
        else -> Unit
    }
}

@PreviewLightDark
@Composable
private fun PredictionSummaryPreview() = PreviewSurface {
    Column {
        PredictionSummary(AiPreviewData.running)
    }
}
