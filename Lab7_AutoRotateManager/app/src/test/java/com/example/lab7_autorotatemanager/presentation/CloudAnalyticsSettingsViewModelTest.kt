package com.example.lab7_autorotatemanager.presentation

import com.example.lab7_autorotatemanager.data.repository.SystemStateRepositoryImpl
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.BusinessException
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import com.example.lab7_autorotatemanager.domain.model.SensorSample
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.domain.usecase.cloud.SyncPendingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ClearHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.GetPeriodStatsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.SaveReadingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.UpdateSettingsUseCase
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsAction
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsEvent
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsViewModel
import com.example.lab7_autorotatemanager.presentation.cloud.CloudAction
import com.example.lab7_autorotatemanager.presentation.cloud.CloudEvent
import com.example.lab7_autorotatemanager.presentation.cloud.CloudViewModel
import com.example.lab7_autorotatemanager.presentation.cloud.SyncStatus
import com.example.lab7_autorotatemanager.presentation.common.UserMessages
import com.example.lab7_autorotatemanager.presentation.common.toUserMessage
import com.example.lab7_autorotatemanager.presentation.settings.SettingsAction
import com.example.lab7_autorotatemanager.presentation.settings.SettingsEvent
import com.example.lab7_autorotatemanager.presentation.settings.SettingsViewModel
import com.example.lab7_autorotatemanager.testutil.FakeNetworkMonitor
import com.example.lab7_autorotatemanager.testutil.FakeSensorRepository
import com.example.lab7_autorotatemanager.testutil.FakeSettingsRepository
import com.example.lab7_autorotatemanager.testutil.MainDispatcherRule
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.net.UnknownHostException

class CloudAnalyticsSettingsViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val system = SystemStateRepositoryImpl()
    private val repo = FakeSensorRepository()
    private val settings = FakeSettingsRepository()

    private suspend fun addPending() = repo.save(SensorReading(0f, 9.8f, 0f, 1f, "PORTRAIT"), 1_000)

    @Test
    fun cloud_autoSyncWhenOnlineAndQueueGrows() = runTest {
        val net = FakeNetworkMonitor(online = true)
        val vm = CloudViewModel(SyncPendingUseCase(repo), net, system, "AR-1")
        addPending()
        assertEquals(SyncStatus.SUCCESS, vm.state.value.status)
        assertEquals(1, vm.state.value.sentCount)
        assertEquals(0, vm.state.value.pendingCount)
        assertEquals("Синхронізовано", system.cloud.value.status)

        vm.onAction(CloudAction.Start)
        vm.onAction(CloudAction.Stop)
        assertEquals(1, net.started)
        assertEquals(1, net.stopped)
    }

    @Test
    fun cloud_offlineQueueIsSentWhenNetworkReturns() = runTest {
        val net = FakeNetworkMonitor(online = true)
        val vm = CloudViewModel(SyncPendingUseCase(repo), net, system, "AR-1")
        val events = mutableListOf<CloudEvent>()
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }

        net.isOnline.value = false
        assertEquals(SyncStatus.PENDING, vm.state.value.status)
        assertTrue(events.isNotEmpty())
        addPending(); addPending()
        assertEquals(2, vm.state.value.pendingCount)
        vm.onAction(CloudAction.SendNow)                      // no network → message only
        assertEquals(0, repo.syncCalls)

        net.isOnline.value = true
        assertEquals(0, vm.state.value.pendingCount)
        assertEquals(2, vm.state.value.sentCount)
    }

    @Test
    fun cloud_errorsDisabledAndNotConfigured() = runTest {
        val net = FakeNetworkMonitor(online = true)
        val vm = CloudViewModel(SyncPendingUseCase(repo), net, system, "AR-1")
        repo.syncError = IOException("HTTP 401")
        addPending()
        assertEquals(SyncStatus.ERROR, vm.state.value.status)
        assertEquals(UserMessages.GENERIC, vm.state.value.lastError)    // no raw text for technical errors

        vm.onAction(CloudAction.SetEnabled(false))
        assertEquals(SyncStatus.DISABLED, vm.state.value.status)
        vm.onAction(CloudAction.SetEnabled(true))
        repo.syncError = null
        vm.onAction(CloudAction.SendNow)                      // manual send works again
        assertEquals(SyncStatus.SUCCESS, vm.state.value.status)
        vm.onAction(CloudAction.SendNow)                      // queue empty → message

        val noCloud = CloudViewModel(SyncPendingUseCase(FakeSensorRepository(isCloudConfigured = false)), net, system, "AR-1")
        assertEquals(SyncStatus.ERROR, noCloud.state.value.status)
    }

    @Test
    fun analytics_recordsSamplesFastModeAndErrors() = runTest {
        val hub = SensorHub()
        var now = 0L
        val vm = AnalyticsViewModel(
            SaveReadingUseCase(repo, settings), ObserveHistoryUseCase(repo), GetPeriodStatsUseCase(repo) { now },
            ClearHistoryUseCase(repo), hub, system, clock = { now }
        )
        val events = mutableListOf<AnalyticsEvent>()
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }

        hub.publish(SensorSample(0f, 9.8f, 0f, 0))
        assertEquals(1, vm.state.value.writes)
        assertEquals(1, vm.state.value.recordCount)
        assertNotNull(vm.state.value.hourStats)

        // alarm rising edge is stored at once with actionTriggered
        system.setAlarmActive(true)
        now = 10
        hub.publish(SensorSample(0f, 9.8f, 0f, 1))
        assertTrue(repo.saved.last().actionTriggered)
        assertEquals(1, vm.state.value.history.size)

        system.setAiActivity(ActivityClass.RUNNING)
        assertTrue(vm.state.value.fastMode)
        system.setThreshold(80f)
        assertEquals(80f, vm.state.value.threshold, 0f)

        vm.onAction(AnalyticsAction.SetRecording(false))
        now = 10_000
        hub.publish(SensorSample(0f, 9.8f, 0f, 2))
        assertEquals(2, repo.saved.size)                      // paused
        vm.onAction(AnalyticsAction.SetRecording(true))

        repo.saveError = IllegalStateException("db")
        now = 20_000
        hub.publish(SensorSample(0f, 9.8f, 0f, 3))
        assertEquals(UserMessages.GENERIC, vm.state.value.error)

        vm.onAction(AnalyticsAction.ClearHistory)
        assertEquals(0, vm.state.value.writes)
        repo.clearError = IllegalStateException("db")
        vm.onAction(AnalyticsAction.ClearHistory)
        repo.statsError = IllegalStateException("db")
        repo.saveError = null
        now = 30_000
        hub.publish(SensorSample(0f, 9.8f, 0f, 4))
        assertTrue(events.size >= 3)
    }

    @Test
    fun settings_validatesEditsAndSaves() = runTest {
        val vm = SettingsViewModel(ObserveSettingsUseCase(settings), UpdateSettingsUseCase(settings))
        val events = mutableListOf<SettingsEvent>()
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }
        assertFalse(vm.state.value.canSave)

        vm.onAction(SettingsAction.Edit(SettingField.TILT_THRESHOLD, "abc"))
        assertNotNull(vm.state.value.fields[SettingField.TILT_THRESHOLD]!!.error)
        assertFalse(vm.state.value.canSave)
        vm.onAction(SettingsAction.Save)                       // refused with a message
        assertEquals(AppSettings(), settings.state.value)

        vm.onAction(SettingsAction.Edit(SettingField.TILT_THRESHOLD, "123456789"))   // too long → ignored
        assertEquals("abc", vm.state.value.fields[SettingField.TILT_THRESHOLD]!!.text)

        vm.onAction(SettingsAction.Edit(SettingField.TILT_THRESHOLD, "20"))
        vm.onAction(SettingsAction.Edit(SettingField.TILT_HYSTERESIS, "18"))
        assertNotNull(vm.state.value.fields[SettingField.TILT_HYSTERESIS]!!.error)   // cross-field rule
        vm.onAction(SettingsAction.Edit(SettingField.TILT_HYSTERESIS, "5"))
        assertTrue(vm.state.value.canSave)
        vm.onAction(SettingsAction.Save)
        assertEquals(20, settings.state.value.tiltThreshold)
        assertFalse(vm.state.value.isDirty)

        vm.onAction(SettingsAction.Edit(SettingField.RETENTION_HOURS, "48"))
        vm.onAction(SettingsAction.Discard)
        assertEquals("24", vm.state.value.fields[SettingField.RETENTION_HOURS]!!.text)

        settings.failSave = true
        vm.onAction(SettingsAction.ResetDefaults)
        assertFalse(vm.state.value.isSaving)
        settings.failSave = false
        vm.onAction(SettingsAction.ResetDefaults)
        assertEquals(AppSettings(), settings.state.value)

        // theme: applied at once, kept by "reset to defaults", toggled from the top bar
        vm.onAction(SettingsAction.SetTheme(ThemeMode.DARK))
        assertEquals(ThemeMode.DARK, settings.state.value.themeMode)
        vm.onAction(SettingsAction.ResetDefaults)
        assertEquals(ThemeMode.DARK, settings.state.value.themeMode)
        vm.onAction(SettingsAction.ToggleTheme(darkNow = true))
        assertEquals(ThemeMode.LIGHT, settings.state.value.themeMode)
        vm.onAction(SettingsAction.ToggleTheme(darkNow = false))
        assertEquals(ThemeMode.DARK, settings.state.value.themeMode)
        settings.failSave = true
        vm.onAction(SettingsAction.SetTheme(ThemeMode.SYSTEM))
        assertEquals(ThemeMode.DARK, settings.state.value.themeMode)
        settings.failSave = false

        // external change refreshes the form when there are no edits
        settings.state.value = AppSettings(aiConfirmations = 4)
        assertEquals("4", vm.state.value.fields[SettingField.AI_CONFIRMATIONS]!!.text)
        assertTrue(events.size >= 4)
    }

    @Test
    fun userMessages_hideTechnicalDetails() {
        assertEquals("так не можна", BusinessException("так не можна").toUserMessage())
        assertEquals(UserMessages.NO_CONNECTION, UnknownHostException("x").toUserMessage())
        assertEquals(UserMessages.NO_CONNECTION, IOException("wrap", UnknownHostException()).toUserMessage())
        assertEquals(UserMessages.GENERIC, IOException("HTTP 500").toUserMessage())
        assertEquals(UserMessages.GENERIC, IllegalStateException("Expected BEGIN_OBJECT").toUserMessage())
        assertNull(null as String?)
    }
}
