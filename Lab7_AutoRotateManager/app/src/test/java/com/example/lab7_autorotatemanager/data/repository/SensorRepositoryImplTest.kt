package com.example.lab7_autorotatemanager.data.repository

import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.CloudNotConfiguredException
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.testutil.FakeCloudApi
import com.example.lab7_autorotatemanager.testutil.FakeSensorDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Offline-first repository: Room first, upload queue, full disk, HTTP and DB errors. */
class SensorRepositoryImplTest {

    private val dispatcher = StandardTestDispatcher()
    private val dao = FakeSensorDao()
    private val api = FakeCloudApi()
    private val repo = SensorRepositoryImpl(api, authToken = null, deviceId = "AR-TEST", dao = dao, io = dispatcher)

    private fun reading(t: Long, triggered: Boolean = false) =
        SensorReading(0.123f, 9.876f, 0.5f, tilt = 12.34f, orientation = "PORTRAIT", actionTriggered = triggered, activity = "STILL", timestamp = t)

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun save_storesLocallyAsPending() = test {
        assertTrue(repo.save(reading(1_000), retentionMs = 60_000).isSuccess)
        val row = dao.rows.value.single()
        assertFalse(row.synced)
        assertEquals(12.3f, row.sensorValue, 0f)          // rounded to 0.1
        assertEquals(0.12f, row.x, 0f)                    // rounded to 0.01
        assertEquals(1, repo.pendingCount.first())
        assertTrue(api.pushed.isEmpty())                   // upload happens only in syncPending()
    }

    @Test
    fun syncPending_uploadsQueueAndMarksSynced() = test {
        repo.save(reading(1), 60_000)
        repo.save(reading(2, triggered = true), 60_000)
        val result = repo.syncPending()
        assertEquals(2, result.sent)
        assertEquals("-key2", result.lastKey)
        assertNull(result.error)
        assertTrue(dao.rows.value.all { it.synced })
        assertEquals("AR-TEST", api.pushed.first().deviceId)
        assertEquals(0, repo.syncPending().sent)          // nothing left
    }

    @Test
    fun syncPending_stopsAtFirstFailureAndKeepsTheRest() = test {
        repeat(3) { repo.save(reading(it.toLong()), 60_000) }
        api.failAfter = 1
        val result = repo.syncPending()
        assertEquals(1, result.sent)
        assertTrue(result.error is IOException)
        assertEquals(2, repo.pendingCount.first())
    }

    @Test
    fun syncPending_reportsHttpErrorAndDbError() = test {
        repo.save(reading(1), 60_000)
        api.httpCode = 401
        assertTrue(repo.syncPending().error!!.message!!.contains("HTTP 401"))
        dao.broken = true
        assertTrue(repo.syncPending().error is IllegalStateException)
    }

    @Test
    fun save_diskFull_freesOldSyncedRecordsAndRetries() = test {
        repo.save(reading(1), 60_000)
        repo.syncPending()                                // first record is in the cloud now
        dao.full = true                                    // next insert fails once
        assertTrue(repo.save(reading(2), 60_000).isSuccess)
        assertEquals(listOf(2L), dao.rows.value.map { it.timestamp })   // old synced row was deleted
        assertFalse(repo.storageFull.value)
    }

    @Test
    fun save_diskFullAndNothingToFree_goesStraightToCloud() = test {
        dao.alwaysFull = true
        assertTrue(repo.save(reading(1), 60_000).isSuccess)
        assertTrue(repo.storageFull.value)
        assertEquals(1, api.pushed.size)
        api.offline = true
        assertTrue(repo.save(reading(2), 60_000).isFailure)   // no disk and no network
    }

    @Test
    fun save_dbErrorIsReturnedNotThrown() = test {
        dao.broken = true
        assertTrue(repo.save(reading(1), 60_000).exceptionOrNull() is IllegalStateException)
        assertTrue(repo.statsSince(0).isFailure)
        assertTrue(repo.clear().isFailure)
    }

    @Test
    fun retention_deletesOldRecordsPeriodically() = test {
        repo.save(reading(0), retentionMs = 1_000)
        repeat(SensorRepositoryImpl.CLEANUP_EVERY) { repo.save(reading(10_000L + it), retentionMs = 1_000) }
        assertTrue(dao.rows.value.none { it.timestamp == 0L })
    }

    @Test
    fun historyFlowsAndStats() = test {
        repo.save(reading(1), 60_000)
        repo.save(reading(2, triggered = true), 60_000)
        assertEquals(listOf(1L, 2L), repo.latest(10).first().map { it.timestamp })
        assertEquals(listOf(2L, 1L), repo.recent(10).first().map { it.timestamp })
        assertEquals(1, repo.triggered(10).first().size)
        assertEquals(2, repo.count().first())
        assertEquals(2, repo.statsSince(0).getOrThrow().count)
        assertTrue(repo.clear().isSuccess)
        assertEquals(0, repo.count().first())
    }

    @Test
    fun reportStatus_successHttpErrorAndNotConfigured() = test {
        val report = ActuatorReport(true, true, false, false, true, 70f, 60f, "AUTO", timestamp = 5)
        assertTrue(repo.reportStatus("AR-TEST", report).isSuccess)
        assertEquals(70f, api.statuses.single().tilt, 0f)
        api.httpCode = 500
        assertTrue(repo.reportStatus("AR-TEST", report).isFailure)

        val noCloud = SensorRepositoryImpl(null, null, "AR", dao, io = dispatcher)
        assertFalse(noCloud.isCloudConfigured)
        assertTrue(noCloud.reportStatus("AR", report).exceptionOrNull() is CloudNotConfiguredException)
    }
}
