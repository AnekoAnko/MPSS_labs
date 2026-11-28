package com.example.lab7_autorotatemanager.domain.usecase.history

import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import com.example.lab7_autorotatemanager.domain.repository.SettingsRepository
import com.example.lab7_autorotatemanager.domain.usecase.runCatchingNonCancel
import kotlinx.coroutines.flow.first

/** Stores a sample in local history with the user's retention period; the cloud queue picks it up later. */
class SaveReadingUseCase(
    private val repository: SensorRepository,
    private val settings: SettingsRepository
) {
    suspend operator fun invoke(reading: SensorReading): Result<Unit> {
        val retentionMs = runCatchingNonCancel { settings.settings.first().retentionMs }.getOrElse { return Result.failure(it) }
        return repository.save(reading, retentionMs)
    }
}
