package com.example.lab7_autorotatemanager.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.io.IOException

/**
 * Settings in Jetpack DataStore (Preferences). One Int key per [SettingField], one String key for the theme.
 * A missing key means the default; a read error or an out-of-range value never reaches the app.
 */
class SettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { e ->
            if (e is IOException) {
                Timber.tag(TAG).e(e, "Не вдалося прочитати налаштування; використовую стандартні")
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { prefs ->
            SettingField.entries.fold(AppSettings()) { s, field ->
                prefs[keyOf(field)]?.let { s.with(field, it) } ?: s
            }.coerced().copy(themeMode = themeOf(prefs[THEME_KEY]))
        }

    override suspend fun save(settings: AppSettings) {
        dataStore.edit { prefs ->
            SettingField.entries.forEach { field -> prefs[keyOf(field)] = settings.valueOf(field) }
            prefs[THEME_KEY] = settings.themeMode.name
        }
        Timber.tag(TAG).d("Збережено: $settings")
    }

    private fun keyOf(field: SettingField): Preferences.Key<Int> = intPreferencesKey(field.name.lowercase())

    /** Unknown or missing value (e.g. written by another app version) → follow the system. */
    private fun themeOf(name: String?): ThemeMode = ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.SYSTEM

    private companion object {
        const val TAG = "Settings"
        val THEME_KEY = stringPreferencesKey("theme_mode")
    }
}
