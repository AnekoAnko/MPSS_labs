@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.lab7_autorotatemanager.presentation

import com.example.lab7_autorotatemanager.data.repository.SystemStateRepositoryImpl
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.ControlCommand
import com.example.lab7_autorotatemanager.domain.model.RemoteConnection
import com.example.lab7_autorotatemanager.domain.model.RemoteMode
import com.example.lab7_autorotatemanager.domain.model.RequestSource
import com.example.lab7_autorotatemanager.domain.model.SensorSample
import com.example.lab7_autorotatemanager.domain.usecase.cloud.ReportStatusUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.UpdateSettingsUseCase
import com.example.lab7_autorotatemanager.presentation.control.ControlAction
import com.example.lab7_autorotatemanager.presentation.control.ControlEvent
import com.example.lab7_autorotatemanager.presentation.control.ControlSource
import com.example.lab7_autorotatemanager.presentation.control.ControlViewModel
import com.example.lab7_autorotatemanager.testutil.FakeActuator
import com.example.lab7_autorotatemanager.testutil.FakeRemoteSource
import com.example.lab7_autorotatemanager.testutil.FakeSensorRepository
import com.example.lab7_autorotatemanager.testutil.FakeSettingsRepository
import com.example.lab7_autorotatemanager.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** Actuator control: automation, AI alarm, manual switches, cloud commands, status reports. */
class ControlViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val system = SystemStateRepositoryImpl()
    private val hub = SensorHub()
    private val actuator = FakeActuator()
    private val remote = FakeRemoteSource()
    private val repo = FakeSensorRepository()
    private val settings = FakeSettingsRepository(AppSettings(tiltHoldMs = 0))
    private var now = 0L

    private fun TestScope.vm(withRemote: Boolean = true, act: FakeActuator = actuator) = ControlViewModel(
        act, if (withRemote) remote else null, ReportStatusUseCase(repo),
        ObserveSettingsUseCase(settings), UpdateSettingsUseCase(settings), hub, system, "AR-1", clock = { now }
    )

    /** Tilt 90° (phone flat) for a while: low-pass filter needs several samples. */
    private fun tiltFlat() = repeat(30) { hub.publish(SensorSample(0f, 0f, 9.8f, 0)); now += 50 }
    private fun upright() = repeat(30) { hub.publish(SensorSample(0f, 9.8f, 0f, 0)); now += 50 }

    @Test
    fun automation_turnsActuatorsOnAndOff() = runTest {
        val vm = vm()
        tiltFlat()
        assertTrue(vm.state.value.alarmActive)
        assertTrue(system.alarmActive.value)
        assertTrue(actuator.calls.containsAll(listOf("alarm:on", "torch:true")))
        assertEquals(ControlSource.AUTO, vm.state.value.siren.source)
        advanceTimeBy(500)
        assertTrue(repo.reports.last().critical)            // status/{deviceId} reported

        upright()
        assertFalse(vm.state.value.alarmActive)
        assertTrue(actuator.calls.contains("alarm:off"))

        tiltFlat()
        vm.onAction(ControlAction.SetAutoEnabled(false))   // turns off what automation turned on
        assertFalse(vm.state.value.alarmActive)
        assertFalse(vm.state.value.siren.on)
        tiltFlat()                                          // tilt still shown, no alarm
        assertTrue(vm.state.value.tilt > 80f)
        assertFalse(vm.state.value.alarmActive)
    }

    @Test
    fun settingsAreApplied() = runTest {
        val vm = vm()
        settings.state.value = AppSettings(tiltThreshold = 100, tiltHysteresis = 20, tiltHoldMs = 500, aiAlarmHoldSec = 2)
        assertEquals(100f, vm.state.value.threshold, 0f)
        assertEquals(20f, vm.state.value.hysteresis, 0f)
        assertEquals(500L, vm.state.value.holdMs)
        assertEquals(100f, system.threshold.value, 0f)
    }

    @Test
    fun aiAnomaly_alarmsAndReleasesAfterHold() = runTest {
        val vm = vm()
        system.setAiActivity(ActivityClass.ANOMALY)
        assertTrue(vm.state.value.aiAlarm)
        assertEquals(ControlSource.AI, vm.state.value.siren.source)
        system.setAiActivity(ActivityClass.STILL)
        advanceTimeBy(1_000)
        assertTrue(vm.state.value.aiAlarm)                  // still held (5 s by default)
        advanceTimeBy(5_000)
        assertFalse(vm.state.value.aiAlarm)
        assertFalse(vm.state.value.siren.on)

        system.setAiActivity(ActivityClass.ANOMALY)
        vm.onAction(ControlAction.SetAutoEnabled(false))     // releases the AI alarm at once
        assertFalse(vm.state.value.aiAlarm)
    }

    @Test
    fun manualAndBusRequests() = runTest {
        val vm = vm()
        vm.onAction(ControlAction.SetFlashlight(true))
        vm.onAction(ControlAction.SetFlashlight(true))      // no change → no second call
        vm.onAction(ControlAction.SetSiren(true))
        vm.onAction(ControlAction.SetLamp(true))
        assertEquals(1, actuator.calls.count { it == "torch:true" })
        assertTrue(system.actuators.value.lamp)
        vm.onAction(ControlAction.AllOff)
        assertFalse(vm.state.value.flashlight.on || vm.state.value.siren.on || vm.state.value.lamp.on)

        listOf(ActuatorType.FLASHLIGHT, ActuatorType.SIREN, ActuatorType.LAMP, ActuatorType.VIBRATION, ActuatorType.HUB_RELAY).forEach {
            system.request(ActuatorRequest(it, true, RequestSource.SCENARIO, "rule"))
        }
        assertTrue(actuator.calls.contains("pulse"))
        assertEquals(ControlSource.SCENARIO, vm.state.value.lamp.source)
        system.request(ActuatorRequest(ActuatorType.LAMP, false, RequestSource.DASHBOARD))
        assertEquals(ControlSource.DASHBOARD, vm.state.value.lamp.source)

        actuator.onTorchChanged?.invoke(false)               // turned off from quick settings
        assertFalse(vm.state.value.flashlight.on)
        assertEquals(ControlSource.SYSTEM, vm.state.value.flashlight.source)
    }

    @Test
    fun thresholdFromSliderIsSavedAfterPause() = runTest {
        val vm = vm()
        vm.onAction(ControlAction.SetThreshold(70.4f))
        vm.onAction(ControlAction.SetThreshold(75.6f))
        assertEquals(76f, vm.state.value.threshold, 0f)
        assertEquals(60, settings.state.value.tiltThreshold)  // not yet
        advanceTimeBy(500)
        assertEquals(76, settings.state.value.tiltThreshold)
    }

    @Test
    fun cloudCommands_appliedOnlyWhenChangedAndValidated() = runTest {
        val vm = vm()
        val events = mutableListOf<ControlEvent>()
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }
        assertEquals(RemoteMode.SSE, vm.state.value.remoteMode)

        vm.onAction(ControlAction.Start)
        vm.onAction(ControlAction.Start)                     // already listening
        assertEquals(1, remote.starts)
        remote.connection(RemoteConnection.CONNECTED, "SSE")
        assertEquals(RemoteConnection.CONNECTED, vm.state.value.remoteConnection)

        remote.send(ControlCommand(ledStatus = true, flashlight = true, siren = false, threshold = 45f))
        assertTrue(vm.state.value.lamp.on)
        assertEquals(ControlSource.REMOTE, vm.state.value.lamp.source)
        assertEquals(45, settings.state.value.tiltThreshold)
        remote.send(ControlCommand(ledStatus = true, flashlight = true, siren = false, threshold = 45f))  // same → nothing new
        remote.send(ControlCommand(threshold = 500f))         // out of range → rejected, not clamped
        assertEquals(45, settings.state.value.tiltThreshold)
        assertTrue(events.any { (it as ControlEvent.ShowMessage).text.contains("відхилено") })

        vm.onAction(ControlAction.Stop)
        vm.onAction(ControlAction.Stop)
        assertEquals(1, remote.stops)
        assertEquals(RemoteConnection.DISCONNECTED, vm.state.value.remoteConnection)
    }

    @Test
    fun reportFailuresAndMissingHardware() = runTest {
        repo.reportError = IOException("HTTP 500")
        val noHw = FakeActuator(hasFlash = false, hasVibrator = false)
        val vm = vm(withRemote = false, act = noHw)
        vm.onAction(ControlAction.SetFlashlight(true))
        assertFalse(vm.state.value.flashlight.hardware)       // simulated
        advanceTimeBy(500)
        assertTrue(vm.state.value.feedbackStatus!!.startsWith("✗"))
        assertTrue(vm.state.value.log.any { it.contains("імітації") })

        settings.failSave = true
        vm.onAction(ControlAction.SetThreshold(90f))
        advanceTimeBy(500)
        assertEquals(60, settings.state.value.tiltThreshold)

        val offline = vm(withRemote = false)
        repo.isCloudConfigured = false
        offline.onAction(ControlAction.SetLamp(true))         // no report when cloud isn't configured
        offline.onAction(ControlAction.Start)
    }
}
