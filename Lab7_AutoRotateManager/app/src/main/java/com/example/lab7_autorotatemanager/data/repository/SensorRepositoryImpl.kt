package com.example.lab7_autorotatemanager.data.repository

import android.database.sqlite.SQLiteFullException
import com.example.lab7_autorotatemanager.data.local.dao.SensorDao
import com.example.lab7_autorotatemanager.data.local.entity.SensorRecord
import com.example.lab7_autorotatemanager.data.local.mapper.toHistory
import com.example.lab7_autorotatemanager.data.local.mapper.toReading
import com.example.lab7_autorotatemanager.data.local.mapper.toRecord
import com.example.lab7_autorotatemanager.data.remote.api.CloudApi
import com.example.lab7_autorotatemanager.data.remote.dto.SensorPayload
import com.example.lab7_autorotatemanager.data.remote.mapper.toDto
import com.example.lab7_autorotatemanager.data.remote.mapper.toPayload
import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.CloudNotConfiguredException
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.domain.model.PeriodStats
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.model.SyncResult
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException

/**
 * Room + Retrofit implementation of [SensorRepository]. Offline-first: samples are saved to Room,
 * the cloud queue is uploaded with syncPending(). All DB and network work runs on Dispatchers.IO.
 */
class SensorRepositoryImpl(
    private val api: CloudApi?,
    private val authToken: String?,
    private val deviceId: String,
    private val dao: SensorDao,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : SensorRepository {

    private val gson = Gson()

    /** Uploads run one at a time, so a record is never sent twice. */
    private val uploadMutex = Mutex()
    private var insertsSinceCleanup = 0

    override val isCloudConfigured: Boolean get() = api != null

    private val _storageFull = MutableStateFlow(false)
    override val storageFull: StateFlow<Boolean> = _storageFull.asStateFlow()

    /**
     * Stores a sample in Room (synced = false); CloudViewModel uploads it later via syncPending().
     * Every [CLEANUP_EVERY] inserts, records older than [RETENTION_MS] are deleted.
     * If storage is full and nothing can be freed, the sample goes straight to the cloud.
     * Returns Result.failure on DB errors (and on upload errors in the storage-full case).
     */
    override suspend fun save(reading: SensorReading): Result<Unit> = call {
        if (insertOrNull(reading.toRecord()) == null) {
            uploadMutex.withLock { push(reading.toPayload(deviceId)).getOrThrow() }   // disk full → cloud only
        } else if (++insertsSinceCleanup >= CLEANUP_EVERY) {
            insertsSinceCleanup = 0
            val removed = dao.deleteOlderThan(reading.timestamp - RETENTION_MS)
            if (removed > 0) Timber.tag(TAG).d("Ротація: видалено $removed старих записів")
        }
    }

    /**
     * Handles SQLiteFullException: deletes the oldest already-uploaded records and retries.
     * Returns null if nothing could be freed, so save() uploads without a local copy.
     */
    private suspend fun insertOrNull(record: SensorRecord): Long? {
        try {
            return dao.insert(record).also { if (_storageFull.value) _storageFull.value = false }
        } catch (e: SQLiteFullException) {
            Timber.tag(TAG).w(e, "Диск заповнено; звільняю місце")
        }
        val freed = try { dao.deleteOldestSynced(EMERGENCY_DELETE) } catch (e: SQLiteFullException) { 0 }
        if (freed > 0) {
            try {
                Timber.tag(TAG).w("Видалено $freed найстаріших записів, які вже є в хмарі")
                return dao.insert(record)
            } catch (e: SQLiteFullException) {
                Timber.tag(TAG).e(e, "Місця все одно не вистачає")
            }
        }
        _storageFull.value = true
        return null
    }

    /**
     * Uploads queued records oldest first and marks each one synced.
     * Stops at the first failure; the rest stay in the queue.
     */
    override suspend fun syncPending(): SyncResult = withContext(io) {
        uploadMutex.withLock {
            var result = SyncResult()
            val queue = call { dao.unsynced(SYNC_BATCH) }
                .getOrElse { return@withLock result.copy(error = it) }
            for (record in queue) {
                val payload = record.toReading().toPayload(deviceId)
                val key = call { push(payload).getOrThrow().also { dao.markSynced(record.id) } }
                    .getOrElse { return@withLock result.copy(error = it) }
                result = result.copy(sent = result.sent + 1, lastKey = key, lastPayloadJson = gson.toJson(payload))
            }
            result
        }
    }

    override val pendingCount: Flow<Int> = dao.observeUnsyncedCount().flowOn(io)

    override suspend fun reportStatus(deviceId: String, report: ActuatorReport): Result<Unit> = call {
        val response = requireApi().putStatus(deviceId, report.toDto(), authToken)
        if (!response.isSuccessful) throw httpError(response.code(), response.errorBody()?.string())
    }

    override fun latest(limit: Int): Flow<List<HistoryRecord>> = dao.observeLatest(limit).mapToHistory()

    override fun recent(limit: Int): Flow<List<HistoryRecord>> = dao.observeRecent(limit).mapToHistory()

    override fun triggered(limit: Int): Flow<List<HistoryRecord>> = dao.observeTriggered(limit).mapToHistory()

    override fun count(): Flow<Int> = dao.observeCount().flowOn(io)

    override suspend fun statsSince(since: Long): Result<PeriodStats> = call { dao.statsSince(since) }

    override suspend fun clear(): Result<Unit> = call { dao.deleteAll() }

    private fun Flow<List<SensorRecord>>.mapToHistory(): Flow<List<HistoryRecord>> =
        map { list -> list.map { it.toHistory() } }.flowOn(io)

    private suspend fun push(payload: SensorPayload): Result<String> = call {
        val response = requireApi().push(payload.deviceId, payload, authToken)
        if (!response.isSuccessful) throw httpError(response.code(), response.errorBody()?.string())
        response.body()?.name ?: "—"
    }

    /** Runs DB/network work on IO and wraps exceptions in Result; cancellation is rethrown. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = withContext(io) {
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun requireApi(): CloudApi =
        api ?: throw CloudNotConfiguredException()

    private fun httpError(code: Int, body: String?) =
        IOException("HTTP $code ${body?.take(120).orEmpty()}".trim())

    companion object {
        /** Max records per syncPending() call. */
        const val SYNC_BATCH = 500
        /** How many oldest uploaded records to delete when storage is full. */
        const val EMERGENCY_DELETE = 1_000
        /** Run retention cleanup every N inserts. */
        const val CLEANUP_EVERY = 100
        /** Keep records for 24 hours. */
        const val RETENTION_MS = 24 * 60 * 60 * 1000L
        const val TAG = "SensorRepo"
    }
}

