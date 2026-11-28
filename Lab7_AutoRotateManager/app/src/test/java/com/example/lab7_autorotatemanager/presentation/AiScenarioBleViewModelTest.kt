@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.lab7_autorotatemanager.presentation

import com.example.lab7_autorotatemanager.data.device.ble.MockBleConnector
import com.example.lab7_autorotatemanager.data.device.ble.MockBleScanner
import com.example.lab7_autorotatemanager.data.repository.SystemStateRepositoryImpl
import com.example.lab7_autorotatemanager.domain.ble.BleConnectionState
import com.example.lab7_autorotatemanager.domain.ble.BleLogger
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.NoiseLevel
import com.example.lab7_autorotatemanager.domain.model.RequestSource
import com.example.lab7_autorotatemanager.domain.model.SensorSample
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ManageRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ObserveRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7_autorotatemanager.presentation.ai.AiAction
import com.example.lab7_autorotatemanager.presentation.ai.AiEvent
import com.example.lab7_autorotatemanager.presentation.ai.AiViewModel
import com.example.lab7_autorotatemanager.presentation.ble.BleAction
import com.example.lab7_autorotatemanager.presentation.ble.BleEvent
import com.example.lab7_autorotatemanager.presentation.ble.BleViewModel
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioAction
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioEvent
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioViewModel
import com.example.lab7_autorotatemanager.testutil.FakeBluetoothEnvironment
import com.example.lab7_autorotatemanager.testutil.FakeClassifier
import com.example.lab7_autorotatemanager.testutil.FakeScenarioRepository
import com.example.lab7_autorotatemanager.testutil.FakeSettingsRepository
import com.example.lab7_autorotatemanager.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AiScenarioBleViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val system = SystemStateRepositoryImpl()
    private val hub = SensorHub()

    /** 20 Hz samples, so every one passes the buffer's rate limit. */
    private var t = 0L
    private fun sample(x: Float = 0f, y: Float = 9.8f, z: Float = 0f) {
        hub.publish(SensorSample(x, y, z, t))
        t += 50_000_000L
    }

    @Test
    fun ai_classifiesSmoothsAndPublishes() = runTest {
        val classifier = FakeClassifier()
        val settings = FakeSettingsRepository(AppSettings(aiConfirmations = 2))
        val vm = AiViewModel({ classifier }, hub, system, ObserveSettingsUseCase(settings), main.dispatcher)
        assertNotNull(vm.state.value.modelInfo)

        repeat(20) { sample() }
        assertEquals(20, vm.state.value.bufferFill)
        assertEquals(1, vm.state.value.inferenceCount)
        assertEquals(ActivityClass.STILL, vm.state.value.prediction!!.best)

        classifier.next = floatArrayOf(0.02f, 0.03f, 0.05f, 0.9f)
        repeat(10) { sample() }                          // two more inferences → confirmed
        assertEquals(ActivityClass.ANOMALY, system.aiActivity.value)
        assertEquals(ActivityClass.ANOMALY, vm.state.value.stable)
        assertTrue(vm.state.value.history.isNotEmpty())

        vm.onAction(AiAction.SetEnabled(false))
        assertEquals(ActivityClass.STILL, system.aiActivity.value)
        assertFalse(system.ai.value.enabled)
        sample()                                         // ignored while disabled
        assertEquals(0, vm.state.value.bufferFill)
        vm.onAction(AiAction.SetEnabled(true))

        classifier.failOnClassify = true
        repeat(20) { sample() }
        assertNotNull(vm.state.value.modelError)
    }

    @Test
    fun ai_modelLoadFailureIsReported() = runTest {
        val events = mutableListOf<AiEvent>()
        val vm = AiViewModel({ throw IllegalStateException("no model") }, hub, system, ObserveSettingsUseCase(FakeSettingsRepository()), main.dispatcher)
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }
        assertEquals("Модель не завантажено", vm.state.value.modelError)
        assertEquals(1, events.size)
        repeat(25) { sample() }                          // no model → no inference, no crash
        assertEquals(0, vm.state.value.inferenceCount)
    }

    @Test
    fun scenario_ruleFiresAfterHoldAndFormIsValidated() = runTest {
        var now = 0L
        val repo = FakeScenarioRepository()
        val vm = ScenarioViewModel(hub, ObserveRulesUseCase(repo), ManageRulesUseCase(repo), system, clock = { now })
        val requests = mutableListOf<ActuatorRequest>()
        val events = mutableListOf<ScenarioEvent>()
        backgroundScope.launch(main.dispatcher) { system.requests.collect { requests += it } }
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }
        assertEquals(3, vm.state.value.rules.size)       // defaults

        repeat(20) { sample(x = 15f, y = 0f, z = 9.8f); now += 50 }     // X > 10 for 1 s
        val pulse = requests.first { it.type == ActuatorType.VIBRATION }
        assertTrue(pulse.on)
        assertEquals(RequestSource.SCENARIO, pulse.source)
        assertTrue(vm.state.value.firedCount >= 1)
        assertTrue(vm.state.value.rules.any { it.active })

        vm.onAction(ScenarioAction.SetNoise(NoiseLevel.OFF))
        assertEquals(NoiseLevel.OFF, vm.state.value.noise)
        vm.onAction(ScenarioAction.SetEnabled(false))     // releases active rules
        assertTrue(requests.last().let { !it.on })
        vm.onAction(ScenarioAction.SetEnabled(true))

        // form: invalid threshold shows an error while typing and blocks AddRule
        vm.onAction(ScenarioAction.DraftMetric(Metric.TILT))
        vm.onAction(ScenarioAction.DraftComparison(Comparison.LESS))
        vm.onAction(ScenarioAction.DraftThreshold("-5"))
        assertNotNull(vm.state.value.draftError)
        vm.onAction(ScenarioAction.DraftThreshold("x".repeat(20)))   // too long → ignored
        assertEquals("-5", vm.state.value.draft.threshold)
        vm.onAction(ScenarioAction.AddRule)
        assertEquals(3, repo.list.value.size)

        vm.onAction(ScenarioAction.DraftThreshold("30"))
        vm.onAction(ScenarioAction.DraftAction(ActuatorType.LAMP))
        vm.onAction(ScenarioAction.DraftHold(99_999))     // clamped
        assertEquals(ScenarioViewModel.MAX_HOLD_MS, vm.state.value.draft.holdMs)
        assertNull(vm.state.value.draftError)
        vm.onAction(ScenarioAction.AddRule)
        assertEquals(4, repo.list.value.size)

        vm.onAction(ScenarioAction.ToggleRule(1, false))
        vm.onAction(ScenarioAction.DeleteRule(2))
        assertEquals(3, repo.list.value.size)

        repo.failWrites = true
        vm.onAction(ScenarioAction.AddRule)
        vm.onAction(ScenarioAction.ToggleRule(1, true))
        vm.onAction(ScenarioAction.DeleteRule(1))
        assertTrue(events.size >= 4)
    }

    @Test
    fun scenario_defaultsFailureDoesNotCrash() = runTest {
        val repo = FakeScenarioRepository().apply { failDefaults = true }
        val vm = ScenarioViewModel(hub, ObserveRulesUseCase(repo), ManageRulesUseCase(repo), system)
        assertTrue(vm.state.value.rules.isEmpty())
    }

    @Test
    fun ble_scanConnectCommandsAndAlarm() = runTest {
        val logger = BleLogger()
        val vm = BleViewModel(FakeBluetoothEnvironment(), system, logger, MockBleScanner(logger)) { scope -> MockBleConnector(logger, scope) }
        val events = mutableListOf<BleEvent>()
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }

        vm.onAction(BleAction.ScanClick)
        assertTrue(events.single() is BleEvent.RequestPermissions)
        vm.onAction(BleAction.PermissionsResult(granted = false))   // mock works without radio
        assertTrue(vm.state.value.isScanning)
        advanceTimeBy(7_000)
        assertFalse(vm.state.value.isScanning)
        val device = vm.state.value.devices.first { it.connectable }

        system.setAlarmActive(true)                        // not connected yet → only a warning
        vm.onAction(BleAction.Connect(device))
        advanceTimeBy(3_000)
        assertEquals(BleConnectionState.CONNECTED, vm.state.value.connectionState)
        assertTrue(system.ble.value.linkUp)
        advanceTimeBy(1_000)
        assertEquals("ALARM:ON", system.ble.value.lastCommand)   // delivered after connecting

        vm.onAction(BleAction.SendCommand("PING"))
        vm.onAction(BleAction.CommandChanged("  "))
        vm.onAction(BleAction.SendCommand())               // blank → nothing
        vm.onAction(BleAction.CommandChanged("RELAY:ON"))
        vm.onAction(BleAction.SendCommand())
        advanceTimeBy(1_000)
        assertEquals("", vm.state.value.commandText)
        assertTrue(system.actuators.value.hubRelay)

        system.request(ActuatorRequest(ActuatorType.HUB_RELAY, false, RequestSource.DASHBOARD))
        system.setOrientation("FLAT")
        system.setAlarmActive(false)
        advanceTimeBy(1_000)
        assertFalse(system.actuators.value.hubRelay)

        vm.onAction(BleAction.SetInterference(true))
        assertTrue(vm.state.value.interference)
        vm.onAction(BleAction.SetInterference(false))
        vm.onAction(BleAction.ClearLog)
        vm.onAction(BleAction.Disconnect)
        assertEquals(BleConnectionState.DISCONNECTED, vm.state.value.connectionState)
        vm.onAction(BleAction.StopScan)
    }
}
