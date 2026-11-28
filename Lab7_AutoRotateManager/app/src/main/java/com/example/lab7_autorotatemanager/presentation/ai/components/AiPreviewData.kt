package com.example.lab7_autorotatemanager.presentation.ai.components

import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ModelInfo
import com.example.lab7_autorotatemanager.domain.model.Prediction
import com.example.lab7_autorotatemanager.presentation.ai.AiState

/** Sample states for @Preview of the AI card. */
internal object AiPreviewData {
    private val model = ModelInfo(
        fileName = "activity_classifier.tflite",
        sizeBytes = 14_564,
        inputShape = listOf(1, 20, 3),
        inputType = "FLOAT32",
        outputShape = listOf(1, 4),
        outputType = "FLOAT32",
        labels = ActivityClass.entries.map { it.english }
    )

    val running = AiState(
        modelInfo = model,
        bufferFill = 20,
        prediction = Prediction(floatArrayOf(0.02f, 0.10f, 0.85f, 0.03f), inferenceMs = 0.15f, timestamp = 0L),
        stable = ActivityClass.RUNNING,
        inferenceCount = 128,
        avgInferenceMs = 0.16f,
        workerThread = "DefaultDispatcher-worker-2",
        history = listOf("12:00:03  Ходьба → Біг (85%)")
    )
}
