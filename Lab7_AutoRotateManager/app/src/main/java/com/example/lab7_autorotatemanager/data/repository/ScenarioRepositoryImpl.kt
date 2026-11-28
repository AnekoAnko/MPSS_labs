package com.example.lab7_autorotatemanager.data.repository

import com.example.lab7_autorotatemanager.data.local.dao.ScenarioDao
import com.example.lab7_autorotatemanager.data.local.mapper.toRecord
import com.example.lab7_autorotatemanager.data.local.mapper.toRule
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.repository.ScenarioRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Room implementation of [ScenarioRepository]. Callers see only ScenarioRule, never the Room entity. */
class ScenarioRepositoryImpl(
    private val dao: ScenarioDao,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ScenarioRepository {

    override val rules: Flow<List<ScenarioRule>> = dao.observeAll()
        .map { list -> list.mapNotNull { it.toRule() } }
        .flowOn(io)

    override suspend fun ensureDefaults(): Unit = withContext(io) {
        if (dao.count() == 0) ScenarioRule.DEFAULTS.forEach { dao.upsert(it.toRecord()) }
    }

    override suspend fun save(rule: ScenarioRule): Long = withContext(io) { dao.upsert(rule.toRecord()) }

    override suspend fun setEnabled(id: Long, enabled: Boolean): Unit = withContext(io) { dao.setEnabled(id, enabled) }

    override suspend fun delete(id: Long): Unit = withContext(io) { dao.delete(id) }
}
