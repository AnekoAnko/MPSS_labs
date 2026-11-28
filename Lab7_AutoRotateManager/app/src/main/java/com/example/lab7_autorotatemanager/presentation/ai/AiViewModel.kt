package com.example.lab7_autorotatemanager.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7_autorotatemanager.domain.device.IActivityClassifier
import com.example.lab7_autorotatemanager.domain.logic.PredictionSmoother
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.logic.SensorWindowBuffer
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.AiSnapshot
import com.example.lab7_autorotatemanager.domain.model.Prediction
import com.example.lab7_autorotatemanager.domain.repository.SystemStateRepository
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.presentation.common.toUserMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * On-device activity recognition.
 *
 * raw samples → SensorWindowBuffer (20 samples ≈ 1 s) → every 5 samples run the model
 * on Dispatchers.Default → PredictionSmoother → confirmed class → SystemStateRepository.
 * If a previous inference is still running the new window is skipped (backpressure).
 */
class AiViewModel(
    private val classifierFactory: () -> IActivityClassifier,
    private val hub: SensorHub,
    private val system: SystemStateRepository,
    private val observeSettings: ObserveSettingsUseCase,
    private val inferenceDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val buffer = SensorWindowBuffer()
    private val smoother = PredictionSmoother()
    private val busy = AtomicBoolean(false)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    @Volatile
    private var classifier: IActivityClassifier? = null
    private var totalMs = 0.0

    private val _state = MutableStateFlow(AiState())
    val state: StateFlow<AiState> = _state.asStateFlow()

    private val _events = Channel<AiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        // Load the model off the main thread
        viewModelScope.launch {
            try {
                val c = withContext(inferenceDispatcher) { classifierFactory() }
                classifier = c
                _state.update { it.copy(modelInfo = c.info, modelError = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "Не вдалося завантажити модель")
                _state.update { it.copy(modelError = "Модель не завантажено") }
                _events.send(AiEvent.ShowMessage(e.toUserMessage()))
            }
        }

        // Confidence threshold and confirmations come from the user settings
        viewModelScope.launch {
            observeSettings().collect { s ->
                smoother.minConfidence = s.aiMinConfidence
                smoother.confirmations = s.aiConfirmations
            }
        }

        // Raw values: the low-pass filter would remove the motion the model relies on
        viewModelScope.launch {
            hub.raw.collect { s -> onRawSample(s.x, s.y, s.z, s.timestampNs) }
        }
    }

    // Single entry point for UI actions
    fun onAction(action: AiAction) {
        when (action) {
            is AiAction.SetEnabled -> setEnabled(action.enabled)
        }
    }

    private fun onRawSample(x: Float, y: Float, z: Float, timestampNs: Long) {
        if (!_state.value.enabled) return
        val ready = buffer.add(x, y, z, timestampNs)
        if (_state.value.bufferFill != buffer.size) _state.update { it.copy(bufferFill = buffer.size) }
        if (!ready) return

        val model = classifier ?: return               // model is still loading
        if (!busy.compareAndSet(false, true)) {        // previous inference still running
            _state.update { it.copy(skippedWindows = it.skippedWindows + 1) }
            return
        }
        val window = buffer.toModelInput()             // snapshot of the window

        viewModelScope.launch {
            try {
                val (prediction, thread) = withContext(inferenceDispatcher) {
                    model.classify(window) to Thread.currentThread().name
                }
                onPrediction(prediction, thread)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "Помилка inference")
                _state.update { it.copy(modelError = e.toUserMessage()) }
            } finally {
                busy.set(false)
            }
        }
    }

    private fun onPrediction(prediction: Prediction, thread: String) {
        totalMs += prediction.inferenceMs
        val changed = smoother.update(prediction)
        val n = _state.value.inferenceCount + 1
        Timber.tag(TAG).d(
            "#$n ${prediction.format()} · ${"%.2f".format(prediction.inferenceMs)} мс · [$thread] · " +
                prediction.probabilities.joinToString(prefix = "[", postfix = "]") { "%.2f".format(it) }
        )
        _state.update {
            it.copy(
                prediction = prediction,
                stable = smoother.stable,
                inferenceCount = n,
                avgInferenceMs = (totalMs / n).toFloat(),
                workerThread = thread,
                history = if (changed == null) it.history else {
                    val line = "${timeFormat.format(Date(prediction.timestamp))}  ${it.stable.label} → ${changed.label} " +
                        "(${"%.0f".format(prediction.confidence * 100)}%)"
                    (it.history + line).takeLast(HISTORY_SIZE)
                }
            )
        }

        system.setAi(AiSnapshot(enabled = true, stable = smoother.stable, current = prediction.best, confidence = prediction.confidence))
        if (changed != null) {
            Timber.tag(TAG).i("Стабільна активність: ${changed.name} (${prediction.format()})")
            system.setAiActivity(changed)   // drives actuators (anomaly) and fast recording (running)
        }
    }

    private fun setEnabled(enabled: Boolean) {
        _state.update { it.copy(enabled = enabled) }
        if (!enabled) {
            buffer.clear()
            smoother.reset()
            system.setAiActivity(ActivityClass.STILL)      // reset ML side effects
            _state.update { it.copy(bufferFill = 0, prediction = null, stable = ActivityClass.STILL) }
        }
        system.setAi(AiSnapshot(enabled = enabled))
        Timber.tag(TAG).d(if (enabled) "Класифікацію увімкнено" else "Класифікацію вимкнено")
    }

    override fun onCleared() {
        classifier?.close()
    }

    companion object {
        const val TAG = "AI_Insights"
        const val HISTORY_SIZE = 6
    }
}
