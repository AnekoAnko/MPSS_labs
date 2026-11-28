package com.example.lab7_autorotatemanager.domain.device

import com.example.lab7_autorotatemanager.domain.model.ModelInfo
import com.example.lab7_autorotatemanager.domain.model.Prediction

/** ML abstraction so ViewModels don't depend on TensorFlow Lite (easy to fake in tests). */
interface IActivityClassifier : AutoCloseable {
    val info: ModelInfo
    fun classify(sensorWindow: FloatArray): Prediction
}
