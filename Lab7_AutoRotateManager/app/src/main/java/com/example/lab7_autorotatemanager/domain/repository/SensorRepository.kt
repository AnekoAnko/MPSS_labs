package com.example.lab7_autorotatemanager.domain.repository

import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.domain.model.PeriodStats
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.model.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Sensor history: local database (offline-first) + cloud upload.
 * Errors are returned as Result / SyncResult instead of being thrown.
 */
interface SensorRepository {

    /** Whether the cloud URL is configured. */
    val isCloudConfigured: Boolean

    /** Storage is full: records go straight to the cloud. */
    val storageFull: StateFlow<Boolean>

    /** Number of records not yet uploaded. */
    val pendingCount: Flow<Int>

    /** Stores a sample locally (synced = false); records older than [retentionMs] are cleaned up periodically. */
    suspend fun save(reading: SensorReading, retentionMs: Long): Result<Unit>

    /** Uploads queued records oldest first; stops at the first failure. */
    suspend fun syncPending(): SyncResult

    /** Writes the actual actuator state to the cloud. */
    suspend fun reportStatus(deviceId: String, report: ActuatorReport): Result<Unit>

    /** Last [limit] records, oldest first (chart). */
    fun latest(limit: Int): Flow<List<HistoryRecord>>

    /** Last [limit] records, newest first (dashboard). */
    fun recent(limit: Int): Flow<List<HistoryRecord>>

    /** History of alarm triggers, newest first. */
    fun triggered(limit: Int): Flow<List<HistoryRecord>>

    /** Row count. */
    fun count(): Flow<Int>

    /** SQL aggregates since [since] (epoch ms). */
    suspend fun statsSince(since: Long): Result<PeriodStats>

    suspend fun clear(): Result<Unit>
}
