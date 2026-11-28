package com.example.lab7_autorotatemanager.presentation.scenario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7_autorotatemanager.domain.logic.FieldCheck
import com.example.lab7_autorotatemanager.domain.logic.InputValidator
import com.example.lab7_autorotatemanager.domain.logic.MedianNoiseFilter
import com.example.lab7_autorotatemanager.domain.logic.ScenarioEngine
import com.example.lab7_autorotatemanager.domain.logic.ScenarioTransition
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.NoiseLevel
import com.example.lab7_autorotatemanager.domain.model.RequestSource
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.repository.SystemStateRepository
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ManageRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ObserveRulesUseCase
import com.example.lab7_autorotatemanager.presentation.common.toUserMessage
import kotlinx.coroutines.CancellationException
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
 * Smart scenarios, e.g. "IF X > 10 THEN vibrate".
 * raw samples → MedianNoiseFilter → ScenarioEngine → ActuatorRequest on the shared bus.
 * Rules are stored in Room; this ViewModel never touches hardware itself.
 */
class ScenarioViewModel(
    private val hub: SensorHub,
    private val observeRules: ObserveRulesUseCase,
    private val manageRules: ManageRulesUseCase,
    private val system: SystemStateRepository,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val filter = MedianNoiseFilter(NoiseLevel.MEDIUM.window)
    private val engine = ScenarioEngine()
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    private var rules: List<ScenarioRule> = emptyList()
    private var sampleCount = 0

    private val _state = MutableStateFlow(ScenarioState())
    val state: StateFlow<ScenarioState> = _state.asStateFlow()

    private val _events = Channel<ScenarioEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeRules.ensureDefaults()
                .onFailure { e -> Timber.tag(TAG).e(e, "Не вдалося створити правила за замовчуванням") }
        }
        // Rules from Room → state
        viewModelScope.launch {
            observeRules().collect { list ->
                rules = list
                publishRules()
            }
        }
        // Raw values; noise filtering is done here so its level is configurable
        viewModelScope.launch {
            hub.raw.collect { s -> onSample(s.x, s.y, s.z) }
        }
    }

    // Single entry point for UI actions
    fun onAction(action: ScenarioAction) {
        when (action) {
            is ScenarioAction.SetEnabled -> setEnabled(action.enabled)
            is ScenarioAction.SetNoise -> setNoise(action.level)
            is ScenarioAction.ToggleRule -> viewModelScope.launch {
                manageRules.setEnabled(action.id, action.enabled).onFailure { e -> onError("Не вдалося змінити правило", e) }
            }
            is ScenarioAction.DeleteRule -> viewModelScope.launch {
                manageRules.delete(action.id).onFailure { e -> onError("Не вдалося видалити правило", e) }
            }
            is ScenarioAction.DraftMetric -> updateDraft { it.copy(metric = action.metric) }
            is ScenarioAction.DraftComparison -> updateDraft { it.copy(comparison = action.comparison) }
            is ScenarioAction.DraftThreshold ->
                // Longer input is ignored, so the field can't grow without limit
                if (action.text.length <= InputValidator.MAX_LENGTH) updateDraft { it.copy(threshold = action.text) }
            is ScenarioAction.DraftAction -> _state.update { it.copy(draft = it.draft.copy(action = action.action)) }
            is ScenarioAction.DraftHold -> _state.update { it.copy(draft = it.draft.copy(holdMs = action.ms.coerceIn(0, MAX_HOLD_MS))) }
            ScenarioAction.AddRule -> addRule()
        }
    }

    private fun onSample(rawX: Float, rawY: Float, rawZ: Float) {
        val (x, y, z) = filter.apply(rawX, rawY, rawZ)
        // Update the UI ~5 times per second
        if (++sampleCount % UI_EVERY == 0) {
            _state.update {
                it.copy(x = x, y = y, z = z, dynamic = Metric.DYNAMIC.of(x, y, z), tilt = Metric.TILT.of(x, y, z))
            }
        }
        if (!_state.value.enabled) return
        val transitions = engine.evaluate(rules, x, y, z, clock())
        if (transitions.isNotEmpty()) applyTransitions(transitions)
    }

    private fun applyTransitions(transitions: List<ScenarioTransition>) {
        for (t in transitions) {
            val rule = t.rule
            val reason = rule.describe()
            system.request(ActuatorRequest(rule.action, on = t.active, source = RequestSource.SCENARIO, reason = reason))
            if (t.active) {
                log("СПРАЦЮВАЛО: $reason (значення ${"%.1f".format(t.value)})")
                _state.update { it.copy(firedCount = it.firedCount + 1) }
            } else {
                log("Знято: ${rule.describe()}")
            }
        }
        publishRules()
    }

    private fun setEnabled(enabled: Boolean) {
        _state.update { it.copy(enabled = enabled) }
        if (!enabled) applyTransitions(engine.releaseAll())
        log(if (enabled) "Smart-сценарії увімкнено" else "Smart-сценарії вимкнено")
    }

    private fun setNoise(level: NoiseLevel) {
        filter.window = level.window
        _state.update { it.copy(noise = level) }
        log("Шумопоглинання: ${level.label}")
    }

    /** Updates the form and re-checks the threshold, so the error is shown while typing. */
    private fun updateDraft(change: (RuleDraft) -> RuleDraft) {
        _state.update { s ->
            val draft = change(s.draft)
            val check = InputValidator.checkRuleThreshold(draft.metric, draft.comparison, draft.threshold)
            s.copy(draft = draft, draftError = (check as? FieldCheck.Invalid)?.message)
        }
    }

    private fun addRule() {
        val d = _state.value.draft
        val threshold = when (val check = InputValidator.checkRuleThreshold(d.metric, d.comparison, d.threshold)) {
            is FieldCheck.Valid -> check.value
            is FieldCheck.Invalid -> {
                _state.update { it.copy(draftError = check.message) }
                return
            }
        }
        val rule = ScenarioRule(metric = d.metric, comparison = d.comparison, threshold = threshold, action = d.action, holdMs = d.holdMs)
        viewModelScope.launch {
            manageRules.add(rule)
                .onSuccess {
                    _events.send(ScenarioEvent.ShowMessage("Додано: ${rule.describe()}"))
                    log("Нове правило: ${rule.describe()}")
                }
                .onFailure { e -> onError("Не вдалося зберегти правило", e) }
        }
    }

    private fun onError(message: String, e: Throwable) {
        Timber.tag(TAG).e(e, message)
        _events.trySend(ScenarioEvent.ShowMessage(e.toUserMessage()))
    }

    private fun publishRules() {
        val active = engine.activeIds
        _state.update { s -> s.copy(rules = rules.map { RuleItem(it, it.id in active) }) }
    }

    private fun log(message: String) {
        Timber.tag(TAG).d(message)
        val line = "${timeFormat.format(Date(clock()))}  $message"
        _state.update { it.copy(log = (it.log + line).takeLast(LOG_SIZE)) }
    }

    companion object {
        const val TAG = "SmartScenario"
        const val LOG_SIZE = 8
        const val UI_EVERY = 4
        const val MAX_HOLD_MS = 2_000L
    }
}
