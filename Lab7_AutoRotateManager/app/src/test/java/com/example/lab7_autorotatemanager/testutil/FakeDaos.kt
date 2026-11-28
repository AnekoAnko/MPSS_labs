package com.example.lab7_autorotatemanager.testutil

import android.database.sqlite.SQLiteFullException
import com.example.lab7_autorotatemanager.data.local.dao.ScenarioDao
import com.example.lab7_autorotatemanager.data.local.dao.SensorDao
import com.example.lab7_autorotatemanager.data.local.entity.ScenarioRecord
import com.example.lab7_autorotatemanager.data.local.entity.SensorRecord
import com.example.lab7_autorotatemanager.domain.model.PeriodStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory SensorDao: same queries as SQL, plus switches to simulate a full disk or a broken DB. */
class FakeSensorDao : SensorDao {
    val rows = MutableStateFlow<List<SensorRecord>>(emptyList())
    private var nextId = 1L

    /** Inserts throw SQLiteFullException while true. */
    var full = false
    /** Inserts keep failing even after old rows were deleted. */
    var alwaysFull = false
    /** Every call throws IllegalStateException (corrupted DB). */
    var broken = false

    private fun check() { if (broken) throw IllegalStateException("db broken") }

    override suspend fun insert(record: SensorRecord): Long {
        check()
        if (full || alwaysFull) {
            full = false
            throw SQLiteFullException("disk full")
        }
        val id = nextId++
        rows.value = rows.value + record.copy(id = id)
        return id
    }

    override fun observeLatest(limit: Int): Flow<List<SensorRecord>> =
        rows.map { l -> l.sortedByDescending { it.timestamp }.take(limit).sortedBy { it.timestamp } }

    override fun observeRecent(limit: Int): Flow<List<SensorRecord>> =
        rows.map { l -> l.sortedByDescending { it.timestamp }.take(limit) }

    override fun observeTriggered(limit: Int): Flow<List<SensorRecord>> =
        rows.map { l -> l.filter { it.actionTriggered }.sortedByDescending { it.timestamp }.take(limit) }

    override fun observeCount(): Flow<Int> = rows.map { it.size }

    override suspend fun statsSince(since: Long): PeriodStats {
        check()
        val l = rows.value.filter { it.timestamp >= since }
        return PeriodStats(
            count = l.size,
            minValue = l.minOfOrNull { it.sensorValue },
            maxValue = l.maxOfOrNull { it.sensorValue },
            avgValue = if (l.isEmpty()) null else l.map { it.sensorValue }.average().toFloat(),
            triggers = l.count { it.actionTriggered }
        )
    }

    override suspend fun unsynced(limit: Int): List<SensorRecord> {
        check()
        return rows.value.filter { !it.synced }.sortedBy { it.timestamp }.take(limit)
    }

    override suspend fun markSynced(id: Long) {
        rows.value = rows.value.map { if (it.id == id) it.copy(synced = true) else it }
    }

    override fun observeUnsyncedCount(): Flow<Int> = rows.map { l -> l.count { !it.synced } }

    override suspend fun deleteOlderThan(before: Long): Int {
        val (old, keep) = rows.value.partition { it.timestamp < before }
        rows.value = keep
        return old.size
    }

    override suspend fun deleteOldestSynced(count: Int): Int {
        val victims = rows.value.filter { it.synced }.sortedBy { it.timestamp }.take(count).map { it.id }.toSet()
        rows.value = rows.value.filterNot { it.id in victims }
        return victims.size
    }

    override suspend fun deleteAll() {
        check()
        rows.value = emptyList()
    }
}

/** In-memory ScenarioDao. */
class FakeScenarioDao : ScenarioDao {
    val rows = MutableStateFlow<List<ScenarioRecord>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<ScenarioRecord>> = rows.map { l -> l.sortedBy { it.id } }

    override suspend fun count(): Int = rows.value.size

    override suspend fun upsert(record: ScenarioRecord): Long {
        val id = if (record.id == 0L) nextId++ else record.id
        rows.value = rows.value.filterNot { it.id == id } + record.copy(id = id)
        return id
    }

    override suspend fun setEnabled(id: Long, enabled: Boolean) {
        rows.value = rows.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }

    override suspend fun delete(id: Long) {
        rows.value = rows.value.filterNot { it.id == id }
    }
}
