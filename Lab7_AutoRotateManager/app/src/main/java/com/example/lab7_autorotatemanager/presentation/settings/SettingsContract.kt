package com.example.lab7_autorotatemanager.presentation.settings

import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.ThemeMode

/** One text field of the form: raw text and its validation error. */
data class FieldState(val text: String, val error: String? = null)

// State: the Settings tab.
data class SettingsState(
    /** Values currently stored. */
    val saved: AppSettings = AppSettings(),
    /** Form contents, one entry per field. */
    val fields: Map<SettingField, FieldState> = SettingField.entries.associateWith { FieldState(AppSettings().valueOf(it).toString()) },
    val isSaving: Boolean = false
) {
    val hasErrors: Boolean get() = fields.values.any { it.error != null }
    /** Form differs from the stored values. */
    val isDirty: Boolean get() = fields.any { (f, s) -> s.text.trim() != saved.valueOf(f).toString() }
    val canSave: Boolean get() = isDirty && !hasErrors && !isSaving
}

// Action: user intents.
sealed interface SettingsAction {
    data class Edit(val field: SettingField, val text: String) : SettingsAction
    data object Save : SettingsAction
    /** Revert the form to the stored values. */
    data object Discard : SettingsAction
    data object ResetDefaults : SettingsAction
    /** Applied and saved immediately. */
    data class SetTheme(val mode: ThemeMode) : SettingsAction
    /** Quick toggle from the top bar: dark ↔ light, based on what is shown now. */
    data class ToggleTheme(val darkNow: Boolean) : SettingsAction
}

// Event: one-off messages.
sealed interface SettingsEvent {
    data class ShowMessage(val text: String) : SettingsEvent
}
