package com.example.lab7_autorotatemanager.domain.usecase.history

import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow

/** History streams used by the chart, the trigger list and the dashboard. */
class ObserveHistoryUseCase(private val repository: SensorRepository) {
    /** Last [limit] records, oldest first (chart). */
    fun latest(limit: Int): Flow<List<HistoryRecord>> = repository.latest(limit)

    /** Last [limit] records, newest first (dashboard). */
    fun recent(limit: Int): Flow<List<HistoryRecord>> = repository.recent(limit)

    /** Alarm triggers, newest first. */
    fun triggers(limit: Int): Flow<List<HistoryRecord>> = repository.triggered(limit)

    /** Total number of stored records. */
    fun count(): Flow<Int> = repository.count()
}
