@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.lab7_autorotatemanager.data.repository

import com.example.lab7_autorotatemanager.data.local.entity.ScenarioRecord
import com.example.lab7_autorotatemanager.data.local.prefs.SettingsRepositoryImpl
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.AiSnapshot
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.BleLink
import com.example.lab7_autorotatemanager.domain.model.CloudLink
import com.example.lab7_autorotatemanager.domain.model.RequestSource
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.testutil.FakeScenarioDao
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Scenario rules in Room, settings in DataStore, shared in-memory system state. */
class OtherRepositoriesTest {

    /** DataStore stand-in; [failRead] makes reading throw IOException. */
    private class FakeDataStore : DataStore<Preferences> {
        val state = MutableStateFlow(emptyPreferences())
        var failRead = false
        override val data: Flow<Preferences> = flow {
            if (failRead) throw IOException("disk") else state.collect { emit(it) }
        }
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(state.value).also { state.value = it }
    }

    @Test
    fun scenarioRepository_roundTripAndBrokenRows() = runTest {
        val dao = FakeScenarioDao()
        val repo = ScenarioRepositoryImpl(dao, io = StandardTestDispatcher(testScheduler))
        repo.ensureDefaults()
        repo.ensureDefaults()                              // second call doesn't duplicate
        assertEquals(3, repo.rules.first().size)
        repo.setEnabled(1, false)
        assertFalse(repo.rules.first().first { it.id == 1L }.enabled)
        repo.delete(2)
        assertEquals(2, repo.rules.first().size)
        // a row with an unknown enum name (e.g. after an app update) is skipped, not a crash
        dao.upsert(ScenarioRecord(metric = "GONE", comparison = "GREATER", threshold = 1f, action = "LAMP", enabled = true, holdMs = 0))
        assertEquals(2, repo.rules.first().size)
    }

    @Test
    fun settingsRepository_defaultsSaveAndRecovery() = runTest {
        val store = FakeDataStore()
        val repo = SettingsRepositoryImpl(store)
        assertEquals(AppSettings(), repo.settings.first())

        repo.save(AppSettings(tiltThreshold = 80, retentionHours = 48))
        assertEquals(80, repo.settings.first().tiltThreshold)
        assertEquals(48, repo.settings.first().retentionHours)

        // theme is stored as a name; an unknown name falls back to SYSTEM
        repo.save(AppSettings(themeMode = ThemeMode.DARK))
        assertEquals(ThemeMode.DARK, repo.settings.first().themeMode)
        store.edit { it[stringPreferencesKey("theme_mode")] = "NEON" }
        assertEquals(ThemeMode.SYSTEM, repo.settings.first().themeMode)

        // corrupted value outside the range is clamped
        store.edit { it[intPreferencesKey("tilt_threshold")] = 999 }
        assertEquals(170, repo.settings.first().tiltThreshold)

        // unreadable storage → defaults instead of a crash
        store.failRead = true
        assertEquals(AppSettings(), repo.settings.first())
    }

    @Test
    fun systemState_setsAndBus() = runTest(UnconfinedTestDispatcher()) {
        val s = SystemStateRepositoryImpl()
        s.setOrientation("FLAT"); s.setThreshold(70f); s.setAlarmActive(true)
        s.setAiActivity(ActivityClass.RUNNING); s.setAi(AiSnapshot(confidence = 0.5f))
        s.setCloud(CloudLink(pending = 3)); s.setBle(BleLink(linkUp = true))
        s.updateActuators { it.copy(siren = true) }
        assertEquals("FLAT", s.orientation.value)
        assertEquals(70f, s.threshold.value, 0f)
        assertTrue(s.alarmActive.value)
        assertEquals(ActivityClass.RUNNING, s.aiActivity.value)
        assertEquals(0.5f, s.ai.value.confidence, 0f)
        assertEquals(3, s.cloud.value.pending)
        assertTrue(s.ble.value.linkUp)
        assertTrue(s.actuators.value.siren)

        val got = mutableListOf<ActuatorRequest>()
        val job = launch { s.requests.collect { got += it } }
        assertTrue(s.request(ActuatorRequest(ActuatorType.LAMP, true, RequestSource.DASHBOARD)))
        assertEquals(1, got.size)
        job.cancel()
    }
}
