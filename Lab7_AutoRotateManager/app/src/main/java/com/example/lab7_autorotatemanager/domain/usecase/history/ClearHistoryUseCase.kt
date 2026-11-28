package com.example.lab7_autorotatemanager.domain.usecase.history

import com.example.lab7_autorotatemanager.domain.repository.SensorRepository

/** Deletes all stored records. */
class ClearHistoryUseCase(private val repository: SensorRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.clear()
}
