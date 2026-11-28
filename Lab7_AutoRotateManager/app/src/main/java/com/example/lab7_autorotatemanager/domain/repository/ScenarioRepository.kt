package com.example.lab7_autorotatemanager.domain.repository

import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import kotlinx.coroutines.flow.Flow

/** Smart rules that survive restarts. */
interface ScenarioRepository {
    val rules: Flow<List<ScenarioRule>>

    /** First launch: insert example rules into the empty table. */
    suspend fun ensureDefaults()
    suspend fun save(rule: ScenarioRule): Long
    suspend fun setEnabled(id: Long, enabled: Boolean)
    suspend fun delete(id: Long)
}
