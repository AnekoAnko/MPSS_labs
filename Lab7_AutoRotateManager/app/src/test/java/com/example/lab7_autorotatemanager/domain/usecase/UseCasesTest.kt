package com.example.lab7_autorotatemanager.domain.usecase

import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.BusinessException
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.domain.usecase.cloud.ReportStatusUseCase
import com.example.lab7_autorotatemanager.domain.usecase.cloud.SyncPendingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ClearHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.GetPeriodStatsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveStorageFullUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.SaveReadingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ManageRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ObserveRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.UpdateSettingsUseCase
import com.example.lab7_autorotatemanager.testutil.FakeScenarioRepository
import com.example.lab7_autorotatemanager.testutil.FakeSensorRepository
import com.example.lab7_autorotatemanager.testutil.FakeSettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {

    private val sensors = FakeSensorRepository()
    private val settings = FakeSettingsRepository(AppSettings(retentionHours = 2))
    private val reading = SensorReading(0f, 9.8f, 0f, 1f, "PORTRAIT", timestamp = 1_000)

    @Test
    fun saveReading_passesRetentionFromSettings() = runTest {
        assertTrue(SaveReadingUseCase(sensors, settings)(reading).isSuccess)
        assertEquals(2 * 3_600_000L, sensors.lastRetentionMs)
        settings.failRead = true
        assertTrue(SaveReadingUseCase(sensors, settings)(reading).isFailure)
    }

    @Test
    fun historyUseCases() = runTest {
        SaveReadingUseCase(sensors, settings)(reading.copy(actionTriggered = true))
        val observe = ObserveHistoryUseCase(sensors)
        assertEquals(1, observe.latest(10).first().size)
        assertEquals(1, observe.recent(10).first().size)
        assertEquals(1, observe.triggers(10).first().size)
        assertEquals(1, observe.count().first())
        assertEquals(1, GetPeriodStatsUseCase(sensors) { 10_000 }(3_600_000).getOrThrow().count)
        assertFalse(ObserveStorageFullUseCase(sensors)().value)
        assertTrue(ClearHistoryUseCase(sensors)().isSuccess)
        assertEquals(0, observe.count().first())
    }

    @Test
    fun cloudUseCases() = runTest {
        val sync = SyncPendingUseCase(sensors)
        assertTrue(sync.isConfigured)
        SaveReadingUseCase(sensors, settings)(reading)
        assertEquals(1, sync.pendingCount.first())
        assertEquals(1, sync().sent)
        val report = ReportStatusUseCase(sensors)
        assertTrue(report.isConfigured)
        assertTrue(report("AR-1", ActuatorReport(false, false, false, false, false, 0f, 60f, "SYSTEM")).isSuccess)
        assertEquals(1, sensors.reports.size)
    }

    @Test
    fun ruleUseCases() = runTest {
        val repo = FakeScenarioRepository()
        val observe = ObserveRulesUseCase(repo)
        assertTrue(observe.ensureDefaults().isSuccess)
        assertEquals(3, observe().first().size)
        val manage = ManageRulesUseCase(repo)
        val id = manage.add(ScenarioRule(metric = Metric.Y, comparison = Comparison.LESS, threshold = -5f, action = ActuatorType.LAMP)).getOrThrow()
        assertTrue(manage.setEnabled(id, false).isSuccess)
        assertFalse(repo.list.value.first { it.id == id }.enabled)
        assertTrue(manage.delete(id).isSuccess)
        repo.failWrites = true
        assertTrue(manage.delete(1).isFailure)
        repo.failDefaults = true
        assertTrue(observe.ensureDefaults().isFailure)
    }

    @Test
    fun settingsUseCases_validateBeforeSaving() = runTest {
        val update = UpdateSettingsUseCase(settings)
        assertEquals(2, ObserveSettingsUseCase(settings)().first().retentionHours)

        assertTrue(update(AppSettings(tiltThreshold = 90)).isSuccess)
        assertEquals(90, settings.state.value.tiltThreshold)

        val outOfRange = update(AppSettings(tiltThreshold = 5))
        assertTrue(outOfRange.exceptionOrNull() is BusinessException)
        val cross = update(AppSettings(tiltThreshold = 20, tiltHysteresis = 20))
        assertTrue(cross.exceptionOrNull() is BusinessException)

        assertEquals(45, update.update(SettingField.TILT_THRESHOLD, 45).getOrThrow().tiltThreshold)
        assertEquals(AppSettings(), update.resetToDefaults().getOrThrow())

        assertEquals(ThemeMode.DARK, update.setTheme(ThemeMode.DARK).getOrThrow().themeMode)
        assertEquals(ThemeMode.DARK, update.resetToDefaults().getOrThrow().themeMode)   // theme survives reset

        settings.failSave = true
        assertTrue(update(AppSettings()).isFailure)
        settings.failRead = true
        assertTrue(update.update(SettingField.TILT_THRESHOLD, 45).isFailure)
        assertTrue(update.setTheme(ThemeMode.LIGHT).isFailure)
    }

    @Test(expected = CancellationException::class)
    fun runCatchingNonCancel_rethrowsCancellation() {
        runCatchingNonCancel { throw CancellationException("stop") }
    }
}
