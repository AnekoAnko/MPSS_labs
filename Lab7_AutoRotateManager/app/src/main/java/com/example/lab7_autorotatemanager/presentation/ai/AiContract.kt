package com.example.lab7_autorotatemanager.presentation.ai

import com.example.lab7_autorotatemanager.domain.logic.SensorWindowBuffer
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ModelInfo
import com.example.lab7_autorotatemanager.domain.model.Prediction

// State: the AI Insights card.
data class AiState(
    val enabled: Boolean = true,
    val modelInfo: ModelInfo? = null,
    val modelError: String? = null,
    val bufferFill: Int = 0,
    val bufferSize: Int = SensorWindowBuffer.WINDOW_SIZE,
    /** Latest raw prediction (~4 per second). */
    val prediction: Prediction? = null,
    /** Confirmed class after smoothing; this one drives actions. */
    val stable: ActivityClass = ActivityClass.STILL,
    val inferenceCount: Int = 0,
    val avgInferenceMs: Float = 0f,
    val skippedWindows: Int = 0,
    val workerThread: String? = null,
    val history: List<String> = emptyList()
)

// Action: user intents.
sealed interface AiAction {
    data class SetEnabled(val enabled: Boolean) : AiAction
}

// Event: one-off messages.
sealed interface AiEvent {
    data class ShowMessage(val text: String) : AiEvent
}
