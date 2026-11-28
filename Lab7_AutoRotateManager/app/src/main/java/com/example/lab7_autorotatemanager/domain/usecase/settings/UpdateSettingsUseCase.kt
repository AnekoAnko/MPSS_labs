package com.example.lab7_autorotatemanager.domain.usecase.settings

import com.example.lab7_autorotatemanager.domain.logic.FieldCheck
import com.example.lab7_autorotatemanager.domain.logic.InputValidator
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.BusinessException
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.domain.repository.SettingsRepository
import com.example.lab7_autorotatemanager.domain.usecase.runCatchingNonCancel
import kotlinx.coroutines.flow.first

/**
 * Saves settings after checking every range and the cross-field rules again,
 * so invalid values can't get in from any caller (settings screen, slider, cloud command).
 */
class UpdateSettingsUseCase(private val repository: SettingsRepository) {

    suspend operator fun invoke(settings: AppSettings): Result<AppSettings> {
        val error = validate(settings)
        if (error != null) return Result.failure(BusinessException(error))
        return runCatchingNonCancel { repository.save(settings); settings }
    }

    /** Changes one field of the stored settings (slider on the Control tab, cloud command). */
    suspend fun update(field: SettingField, value: Int): Result<AppSettings> {
        val current = runCatchingNonCancel { repository.settings.first() }.getOrElse { return Result.failure(it) }
        return invoke(current.with(field, value))
    }

    /** Changes only the theme; applied at once, no Save button needed. */
    suspend fun setTheme(mode: ThemeMode): Result<AppSettings> {
        val current = runCatchingNonCancel { repository.settings.first() }.getOrElse { return Result.failure(it) }
        return invoke(current.copy(themeMode = mode))
    }

    /** Resets the numeric settings; the chosen theme is kept. */
    suspend fun resetToDefaults(): Result<AppSettings> {
        val theme = runCatchingNonCancel { repository.settings.first().themeMode }.getOrDefault(ThemeMode.SYSTEM)
        return invoke(AppSettings(themeMode = theme))
    }

    private fun validate(s: AppSettings): String? {
        for (field in SettingField.entries) {
            val check = InputValidator.checkSetting(field, s.valueOf(field).toString())
            if (check is FieldCheck.Invalid) return "${field.label}: ${check.message}"
        }
        return InputValidator.crossCheck(s).entries.firstOrNull()?.let { (f, m) -> "${f.label}: $m" }
    }
}
