package com.example.lab7_autorotatemanager.presentation.dashboard.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.AiSnapshot
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import com.example.lab7_autorotatemanager.presentation.theme.color

/** Current ML state: big colored class name with confidence. */
@Composable
fun AiStateCard(ai: AiSnapshot, orientation: String) {
    SectionCard(title = "Поточний стан (TFLite)", subtitle = "Підтверджено: ${ai.stable.label} · орієнтація: $orientation") {
        val current = ai.current
        when {
            !ai.enabled -> Text("Класифікацію вимкнено (вкладка «Сенсор» → AI Insights)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            current == null -> Text("Накопичення вікна даних…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> Text(
                "${current.label} · ${"%.0f".format(ai.confidence * 100)}%",
                style = MaterialTheme.typography.headlineSmall,
                color = current.color()
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AiStateCardPreview() = PreviewSurface {
    AiStateCard(AiSnapshot(stable = ActivityClass.WALKING, current = ActivityClass.WALKING, confidence = 0.93f), "PORTRAIT")
}
