package com.example.lab7_autorotatemanager.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7_autorotatemanager.domain.logic.FieldCheck
import com.example.lab7_autorotatemanager.domain.logic.InputValidator
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.UpdateSettingsUseCase
import com.example.lab7_autorotatemanager.presentation.common.toUserMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Settings form. Every keystroke is validated (range, number format, cross-field rules),
 * so the Save button is enabled only for values the app can safely use.
 */
class SettingsViewModel(
    private val observeSettings: ObserveSettingsUseCase,
    private val updateSettings: UpdateSettingsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeSettings().collect { saved ->
                // Refill the form only if the user has no unsaved edits
                _state.update { s -> if (s.isDirty) s.copy(saved = saved) else formOf(saved) }
            }
        }
    }

    // Single entry point for UI actions
    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.Edit -> edit(action.field, action.text)
            SettingsAction.Save -> save()
            SettingsAction.Discard -> _state.update { formOf(it.saved) }
            SettingsAction.ResetDefaults -> resetDefaults()
            is SettingsAction.SetTheme -> setTheme(action.mode)
            is SettingsAction.ToggleTheme -> setTheme(if (action.darkNow) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    private fun edit(field: SettingField, text: String) {
        if (text.length > InputValidator.MAX_LENGTH) return   // ignore overlong input
        _state.update { s -> s.copy(fields = validate(s.fields + (field to FieldState(text)), s.saved)) }
    }

    private fun save() {
        val s = _state.value
        val (settings, errors) = InputValidator.checkAll(s.fields.mapValues { it.value.text }, s.saved)
        if (settings == null) {
            _state.update { it.copy(fields = withErrors(it.fields, errors)) }
            _events.trySend(SettingsEvent.ShowMessage("Виправте поля з помилками"))
            return
        }
        persist(settings, "Налаштування збережено")
    }

    private fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            updateSettings.setTheme(mode).onFailure { e ->
                Timber.tag(TAG).e(e, "Не вдалося змінити тему")
                _events.send(SettingsEvent.ShowMessage(e.toUserMessage()))
            }
        }
    }

    private fun resetDefaults() = persist("Стандартні значення відновлено") { updateSettings.resetToDefaults() }

    private fun persist(settings: AppSettings, okMessage: String) = persist(okMessage) { updateSettings(settings) }

    private fun persist(okMessage: String, save: suspend () -> Result<AppSettings>) {
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            save()
                .onSuccess { saved ->
                    _state.update { formOf(saved) }
                    _events.send(SettingsEvent.ShowMessage(okMessage))
                }
                .onFailure { e ->
                    Timber.tag(TAG).e(e, "Не вдалося зберегти налаштування")
                    _state.update { it.copy(isSaving = false) }
                    _events.send(SettingsEvent.ShowMessage(e.toUserMessage()))
                }
        }
    }

    /** Per-field check first; cross-field rules only when every field is a valid number. */
    private fun validate(fields: Map<SettingField, FieldState>, base: AppSettings): Map<SettingField, FieldState> {
        var parsed = base
        val checked = fields.mapValues { (field, fs) ->
            when (val c = InputValidator.checkSetting(field, fs.text)) {
                is FieldCheck.Valid -> { parsed = parsed.with(field, c.value); fs.copy(error = null) }
                is FieldCheck.Invalid -> fs.copy(error = c.message)
            }
        }
        if (checked.values.any { it.error != null }) return checked
        return withErrors(checked, InputValidator.crossCheck(parsed))
    }

    private fun withErrors(fields: Map<SettingField, FieldState>, errors: Map<SettingField, String>) =
        fields.mapValues { (f, fs) -> fs.copy(error = errors[f] ?: fs.error) }

    private fun formOf(saved: AppSettings) = SettingsState(
        saved = saved,
        fields = SettingField.entries.associateWith { FieldState(saved.valueOf(it).toString()) }
    )

    companion object {
        const val TAG = "Settings"
    }
}
