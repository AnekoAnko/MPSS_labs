package com.example.lab7_autorotatemanager.domain.usecase.history

import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import kotlinx.coroutines.flow.StateFlow

/** True when the database is full and records go straight to the cloud. */
class ObserveStorageFullUseCase(private val repository: SensorRepository) {
    operator fun invoke(): StateFlow<Boolean> = repository.storageFull
}
