package com.example.lab7_autorotatemanager.domain.usecase.history

import com.example.lab7_autorotatemanager.domain.model.PeriodStats
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository

/** SQL aggregates (count, min, max, avg, triggers) for the last [periodMs]. */
class GetPeriodStatsUseCase(
    private val repository: SensorRepository,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    suspend operator fun invoke(periodMs: Long): Result<PeriodStats> = repository.statsSince(clock() - periodMs)
}
