package com.example.lab7_autorotatemanager.testutil

import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.domain.model.PeriodStats
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.model.SyncResult
import com.example.lab7_autorotatemanager.domain.repository.ScenarioRepository
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import com.example.lab7_autorotatemanager.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.io.IOException

/** SensorRepository for ViewModel tests: in-memory history, scripted cloud results. */
class FakeSensorRepository(override var isCloudConfigured: Boolean = true) : SensorRepository {
    val history = MutableStateFlow<List<HistoryRecord>>(emptyList())
    val saved = mutableListOf<SensorReading>()
    val reports = mutableListOf<ActuatorReport>()
    var lastRetentionMs = 0L

    var saveError: Throwable? = null
    var statsError: Throwable? = null
    var clearError: Throwable? = null
    var reportError: Throwable? = null
    /** Error returned by syncPending (records stay pending). */
    var syncError: Throwable? = null
    var syncCalls = 0

    override val storageFull = MutableStateFlow(false)

    override val pendingCount: Flow<Int> = history.map { l -> l.count { !it.synced } }

    override suspend fun save(reading: SensorReading, retentionMs: Long): Result<Unit> {
        saveError?.let { return Result.failure(it) }
        saved += reading
        lastRetentionMs = retentionMs
        history.value = history.value + HistoryRecord(
            id = history.value.size + 1L, timestamp = reading.timestamp, tilt = reading.tilt,
            orientation = reading.orientation, activity = reading.activity,
            actionTriggered = reading.actionTriggered, synced = false
        )
        return Result.success(Unit)
    }

    override suspend fun syncPending(): SyncResult {
        syncCalls++
        syncError?.let { return SyncResult(error = it) }
        val pending = history.value.count { !it.synced }
        history.value = history.value.map { it.copy(synced = true) }
        return if (pending == 0) SyncResult() else SyncResult(sent = pending, lastKey = "-k$pending", lastPayloadJson = "{}")
    }

    override suspend fun reportStatus(deviceId: String, report: ActuatorReport): Result<Unit> {
        reportError?.let { return Result.failure(it) }
        reports += report
        return Result.success(Unit)
    }

    override fun latest(limit: Int): Flow<List<HistoryRecord>> = history.map { it.takeLast(limit) }
    override fun recent(limit: Int): Flow<List<HistoryRecord>> = history.map { it.reversed().take(limit) }
    override fun triggered(limit: Int): Flow<List<HistoryRecord>> =
        history.map { l -> l.filter { it.actionTriggered }.reversed().take(limit) }
    override fun count(): Flow<Int> = history.map { it.size }

    override suspend fun statsSince(since: Long): Result<PeriodStats> {
        statsError?.let { return Result.failure(it) }
        val l = history.value
        return Result.success(PeriodStats(l.size, l.minOfOrNull { it.tilt }, l.maxOfOrNull { it.tilt }, null, l.count { it.actionTriggered }))
    }

    override suspend fun clear(): Result<Unit> {
        clearError?.let { return Result.failure(it) }
        history.value = emptyList()
        return Result.success(Unit)
    }
}

/** ScenarioRepository backed by a list; [failWrites] makes every write throw. */
class FakeScenarioRepository : ScenarioRepository {
    val list = MutableStateFlow<List<ScenarioRule>>(emptyList())
    var failWrites = false
    var failDefaults = false
    private var nextId = 1L

    override val rules: Flow<List<ScenarioRule>> = list

    override suspend fun ensureDefaults() {
        if (failDefaults) throw IllegalStateException("db")
        if (list.value.isEmpty()) ScenarioRule.DEFAULTS.forEach { save(it) }
    }

    override suspend fun save(rule: ScenarioRule): Long {
        if (failWrites) throw IllegalStateException("db")
        val id = if (rule.id == 0L) nextId++ else rule.id
        list.value = list.value.filterNot { it.id == id } + rule.copy(id = id)
        return id
    }

    override suspend fun setEnabled(id: Long, enabled: Boolean) {
        if (failWrites) throw IllegalStateException("db")
        list.value = list.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }

    override suspend fun delete(id: Long) {
        if (failWrites) throw IllegalStateException("db")
        list.value = list.value.filterNot { it.id == id }
    }
}

/** SettingsRepository kept in a StateFlow; [failSave] simulates a storage error. */
class FakeSettingsRepository(initial: AppSettings = AppSettings()) : SettingsRepository {
    val state = MutableStateFlow(initial)
    var failSave = false
    var failRead = false
    val saves = mutableListOf<AppSettings>()

    override val settings: Flow<AppSettings>
        get() = if (failRead) kotlinx.coroutines.flow.flow { throw IOException("read") } else state

    override suspend fun save(settings: AppSettings) {
        if (failSave) throw IOException("disk")
        saves += settings
        state.value = settings
    }
}

