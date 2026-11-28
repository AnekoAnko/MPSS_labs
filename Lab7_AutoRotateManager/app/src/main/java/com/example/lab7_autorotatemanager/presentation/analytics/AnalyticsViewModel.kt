package com.example.lab7_autorotatemanager.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7_autorotatemanager.domain.logic.DecisionEngine
import com.example.lab7_autorotatemanager.domain.logic.RecordPolicy
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.repository.SystemStateRepository
import com.example.lab7_autorotatemanager.domain.usecase.history.ClearHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.GetPeriodStatsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.SaveReadingUseCase
import com.example.lab7_autorotatemanager.presentation.common.toUserMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Analytics tab: the only writer of sensor records. Decides which samples to store (RecordPolicy)
 * and saves them to Room; CloudViewModel uploads them.
 * Chart data comes back from Room as a Flow, so the chart updates after every insert.
 */
class AnalyticsViewModel(
    private val saveReading: SaveReadingUseCase,
    private val observeHistory: ObserveHistoryUseCase,
    private val getPeriodStats: GetPeriodStatsUseCase,
    private val clearHistory: ClearHistoryUseCase,
    private val hub: SensorHub,
    private val system: SystemStateRepository,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val policy = RecordPolicy()
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    /** Alarm state on the previous sample, used to detect the moment it turns on. */
    private var wasAlarm = false

    private val _state = MutableStateFlow(AnalyticsState())
    val state: StateFlow<AnalyticsState> = _state.asStateFlow()

    private val _events = Channel<AnalyticsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        // Room re-emits after every insert
        viewModelScope.launch { observeHistory.latest(CHART_POINTS).collect { p -> _state.update { it.copy(points = p) } } }
        viewModelScope.launch {
            observeHistory.triggers(HISTORY_SIZE).collect { list ->
                _state.update { s -> s.copy(history = list.map { TriggerItem(format(it.timestamp), it.tilt, it.orientation) }) }
            }
        }
        viewModelScope.launch {
            observeHistory.count().collect { n ->
                _state.update { it.copy(recordCount = n) }
                // recompute aggregates after each table change
                getPeriodStats(HOUR_MS)
                    .onSuccess { stats -> _state.update { it.copy(hourStats = stats) } }
                    .onFailure { e -> onError("Помилка підрахунку статистики", e) }
            }
        }
        viewModelScope.launch { system.threshold.collect { t -> _state.update { it.copy(threshold = t) } } }
        // running → fast recording
        viewModelScope.launch { system.aiActivity.collect { a -> setFastMode(a == ActivityClass.RUNNING) } }

        // Tilt from filtered accelerometer data
        viewModelScope.launch {
            hub.filtered.collect { s ->
                onSample(s.x, s.y, s.z, system.orientation.value, system.alarmActive.value)
            }
        }
    }

    // Single entry point for UI actions
    fun onAction(action: AnalyticsAction) {
        when (action) {
            is AnalyticsAction.SetRecording -> setRecording(action.enabled)
            AnalyticsAction.ClearHistory -> clearAll()
        }
    }

    private fun onSample(x: Float, y: Float, z: Float, orientation: String, alarmActive: Boolean) {
        val triggered = alarmActive && !wasAlarm   // rising edge: actuators just turned on
        wasAlarm = alarmActive
        if (!_state.value.recording) return

        val tilt = DecisionEngine.tiltDegrees(x, y, z)
        val now = clock()
        val reason = policy.check(tilt, now, force = triggered) ?: return
        val reading = SensorReading(
            x, y, z, tilt, orientation, actionTriggered = triggered,
            activity = system.aiActivity.value.name,   // store the ML state with the record
            timestamp = now
        )

        viewModelScope.launch {
            // Room only; CloudViewModel uploads the queue
            saveReading(reading)
                .onSuccess {
                    val value = "%.1f".format(tilt)
                    Timber.tag(TAG).d("INSERT $value° action=$triggered (${reason.label})")
                    _state.update {
                        it.copy(writes = it.writes + 1, lastWrite = "${format(now)} · $value° · ${reason.label}", error = null)
                    }
                }
                .onFailure { e -> onError("Помилка запису в БД", e) }
        }
    }

    private fun setFastMode(enabled: Boolean) {
        if (policy.fastMode == enabled) return
        policy.fastMode = enabled
        _state.update { it.copy(fastMode = enabled) }
        Timber.tag(TAG).d(
            if (enabled) "ШІ: «Біг» → прискорений запис (кожні ${RecordPolicy.FAST_INTERVAL_MS} мс)"
            else "ШІ: звичайний режим запису (Δ ≥ ${RecordPolicy.DEFAULT_MIN_DELTA}° або раз на ${RecordPolicy.DEFAULT_HEARTBEAT_MS / 1000} с)"
        )
    }

    private fun setRecording(enabled: Boolean) {
        _state.update { it.copy(recording = enabled) }
        if (enabled) policy.reset()   // next sample is stored immediately
        Timber.tag(TAG).d(if (enabled) "Запис у БД увімкнено" else "Запис у БД призупинено")
    }

    private fun clearAll() {
        viewModelScope.launch {
            clearHistory()
                .onSuccess {
                    policy.reset()
                    _state.update { it.copy(writes = 0, lastWrite = null, error = null) }
                    _events.send(AnalyticsEvent.ShowMessage("Історію очищено"))
                    Timber.tag(TAG).d("Історію очищено")
                }
                .onFailure { e -> onError("Помилка очищення БД", e) }
        }
    }

    private fun onError(message: String, e: Throwable) {
        Timber.tag(TAG).e(e, message)
        val text = e.toUserMessage()
        _state.update { it.copy(error = text) }
        _events.trySend(AnalyticsEvent.ShowMessage(text))
    }

    private fun format(timestamp: Long): String = timeFormat.format(Date(timestamp))

    companion object {
        const val TAG = "SensorDB"
        /** Limit chart points to keep rendering cheap. */
        const val CHART_POINTS = 50
        const val HISTORY_SIZE = 10
        const val HOUR_MS = 60 * 60 * 1000L
    }
}
