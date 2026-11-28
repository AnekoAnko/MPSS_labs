package com.example.lab7_autorotatemanager.domain.usecase.scenario

import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.repository.ScenarioRepository
import com.example.lab7_autorotatemanager.domain.usecase.runCatchingNonCancel
import kotlinx.coroutines.flow.Flow

/** Stored rules; inserts the example rules on first launch. */
class ObserveRulesUseCase(private val repository: ScenarioRepository) {
    operator fun invoke(): Flow<List<ScenarioRule>> = repository.rules

    suspend fun ensureDefaults(): Result<Unit> = runCatchingNonCancel { repository.ensureDefaults() }
}
