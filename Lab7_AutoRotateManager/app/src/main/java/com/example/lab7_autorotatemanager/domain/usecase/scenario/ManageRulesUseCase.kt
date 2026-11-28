package com.example.lab7_autorotatemanager.domain.usecase.scenario

import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.repository.ScenarioRepository
import com.example.lab7_autorotatemanager.domain.usecase.runCatchingNonCancel

/** Adds, toggles and deletes rules. Every call returns Result, so DB errors don't crash the UI. */
class ManageRulesUseCase(private val repository: ScenarioRepository) {

    suspend fun add(rule: ScenarioRule): Result<Long> = runCatchingNonCancel { repository.save(rule) }

    suspend fun setEnabled(id: Long, enabled: Boolean): Result<Unit> =
        runCatchingNonCancel { repository.setEnabled(id, enabled) }

    suspend fun delete(id: Long): Result<Unit> = runCatchingNonCancel { repository.delete(id) }
}
