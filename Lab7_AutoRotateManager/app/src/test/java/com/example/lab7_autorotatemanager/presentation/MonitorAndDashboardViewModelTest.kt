package com.example.lab7_autorotatemanager.presentation

import com.example.lab7_autorotatemanager.data.repository.SystemStateRepositoryImpl
import com.example.lab7_autorotatemanager.domain.logic.SensorHub
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.BleLink
import com.example.lab7_autorotatemanager.domain.model.DeviceOrientation
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveStorageFullUseCase
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardAction
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardEvent
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardViewModel
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorAction
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorEvent
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorViewModel
import com.example.lab7_autorotatemanager.testutil.FakeSensorReader
import com.example.lab7_autorotatemanager.testutil.FakeSensorRepository
import com.example.lab7_autorotatemanager.testutil.MainDispatcherRule
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MonitorAndDashboardViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val system = SystemStateRepositoryImpl()

    @Test
    fun monitor_readsSensorDetectsOrientationAndRotates() = runTest {
        val reader = FakeSensorReader()
        var now = 0L
        val vm = MonitorViewModel(reader, SensorHub(), system, clock = { now })
        val events = mutableListOf<MonitorEvent>()
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }

        vm.onAction(MonitorAction.SetAutoRotate(true))   // PORTRAIT at start → rotate now
        vm.onAction(MonitorAction.Start)
        vm.onAction(MonitorAction.Start)                 // second start is ignored
        assertTrue(vm.state.value.isRunning)
        assertEquals(50_000, reader.lastPeriodUs)

        // landscape for longer than the hold time; the low-pass filter needs a few samples
        repeat(40) { reader.emit(9.8f, 0f, 0f); now += 50 }
        assertEquals(DeviceOrientation.LANDSCAPE_LEFT, vm.state.value.orientation)
        assertEquals("LANDSCAPE_LEFT", system.orientation.value)
        assertTrue(events.contains(MonitorEvent.RotateScreen(DeviceOrientation.LANDSCAPE_LEFT)))

        vm.onAction(MonitorAction.SetAutoRotate(false))
        assertEquals(MonitorEvent.RotateScreen(null), events.last())

        vm.onAction(MonitorAction.Stop)
        assertFalse(vm.state.value.isRunning)
        assertTrue(MonitorViewModel(FakeSensorReader(isAvailable = false), SensorHub(), system).state.value.let { !it.sensorAvailable })
    }

    @Test
    fun dashboard_combinesStateAndSendsRequests() = runTest {
        val repo = FakeSensorRepository()
        repo.history.value = listOf(HistoryRecord(1, 0, 12.5f, "PORTRAIT", "STILL", actionTriggered = true, synced = false))
        val vm = DashboardViewModel(system, ObserveHistoryUseCase(repo), ObserveStorageFullUseCase(repo))
        val requests = mutableListOf<ActuatorRequest>()
        val events = mutableListOf<DashboardEvent>()
        backgroundScope.launch(main.dispatcher) { system.requests.collect { requests += it } }
        backgroundScope.launch(main.dispatcher) { vm.events.collect { events += it } }

        system.setAlarmActive(true)
        repo.storageFull.value = true
        assertTrue(vm.state.value.critical)
        assertTrue(vm.state.value.storageFull)
        assertEquals(1, vm.state.value.recordCount)
        assertEquals(12.5f, vm.state.value.records.single().tilt, 0f)

        vm.onAction(DashboardAction.Toggle(ActuatorType.SIREN, true))
        assertEquals(ActuatorType.SIREN, requests.last().type)

        // hub relay without a BLE link → message instead of a request
        vm.onAction(DashboardAction.Toggle(ActuatorType.HUB_RELAY, true))
        assertTrue(events.single() is DashboardEvent.ShowMessage)
        system.setBle(BleLink(linkUp = true))
        vm.onAction(DashboardAction.Toggle(ActuatorType.HUB_RELAY, true))
        assertEquals(ActuatorType.HUB_RELAY, requests.last().type)

        vm.onAction(DashboardAction.AllOff)
        assertTrue(requests.takeLast(4).all { !it.on })
    }
}
