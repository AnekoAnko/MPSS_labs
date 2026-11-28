package com.example.lab7_autorotatemanager.domain.repository

import com.example.lab7_autorotatemanager.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/** Persistent user settings. Reading never fails: broken storage falls back to defaults. */
interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun save(settings: AppSettings)
}
