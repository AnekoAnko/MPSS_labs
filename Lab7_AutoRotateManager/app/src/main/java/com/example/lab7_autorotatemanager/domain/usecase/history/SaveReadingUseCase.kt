package com.example.lab7_autorotatemanager.domain.usecase.history

import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository

/** Stores a sample in local history; the cloud queue picks it up later. */
class SaveReadingUseCase(private val repository: SensorRepository) {
    suspend operator fun invoke(reading: SensorReading): Result<Unit> = repository.save(reading)
}
