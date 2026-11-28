package com.example.lab7_autorotatemanager.domain.usecase.cloud

import com.example.lab7_autorotatemanager.domain.model.SyncResult
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow

/** Uploads the offline queue and exposes its size. */
class SyncPendingUseCase(private val repository: SensorRepository) {
    /** Whether the cloud URL is configured at all. */
    val isConfigured: Boolean get() = repository.isCloudConfigured

    /** Number of records waiting for upload. */
    val pendingCount: Flow<Int> get() = repository.pendingCount

    suspend operator fun invoke(): SyncResult = repository.syncPending()
}
