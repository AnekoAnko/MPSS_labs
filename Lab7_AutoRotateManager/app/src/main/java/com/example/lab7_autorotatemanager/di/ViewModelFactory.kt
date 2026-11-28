package com.example.lab7_autorotatemanager.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lab7_autorotatemanager.data.device.ble.MockBleConnector
import com.example.lab7_autorotatemanager.data.device.ble.MockBleScanner
import com.example.lab7_autorotatemanager.domain.ble.BleLogger
import com.example.lab7_autorotatemanager.domain.usecase.cloud.ReportStatusUseCase
import com.example.lab7_autorotatemanager.domain.usecase.cloud.SyncPendingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ClearHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.GetPeriodStatsUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.ObserveStorageFullUseCase
import com.example.lab7_autorotatemanager.domain.usecase.history.SaveReadingUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ManageRulesUseCase
import com.example.lab7_autorotatemanager.domain.usecase.scenario.ObserveRulesUseCase
import com.example.lab7_autorotatemanager.presentation.ai.AiViewModel
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsViewModel
import com.example.lab7_autorotatemanager.presentation.ble.BleViewModel
import com.example.lab7_autorotatemanager.presentation.cloud.CloudViewModel
import com.example.lab7_autorotatemanager.presentation.control.ControlViewModel
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardViewModel
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorViewModel
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioViewModel

/**
 * Creates ViewModels with constructor dependencies (use cases, device ports) from the container.
 * Usage: `private val vm: XxxViewModel by viewModels { factory }`.
 */
class AppViewModelFactory(private val c: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        MonitorViewModel::class.java -> MonitorViewModel(c.sensorReader(), c.sensorHub, c.systemState)
        BleViewModel::class.java -> {
            val logger = BleLogger()
            BleViewModel(c.bluetoothEnvironment(), c.systemState, logger, MockBleScanner(logger)) { scope ->
                MockBleConnector(logger, scope)
            }
        }
        CloudViewModel::class.java -> CloudViewModel(SyncPendingUseCase(c.sensorRepository), c.networkMonitor(), c.systemState, c.deviceId)
        ControlViewModel::class.java -> ControlViewModel(
            c.actuator(), c.remoteCommandSource(), ReportStatusUseCase(c.sensorRepository), c.sensorHub, c.systemState, c.deviceId
        )
        AnalyticsViewModel::class.java -> AnalyticsViewModel(
            SaveReadingUseCase(c.sensorRepository),
            ObserveHistoryUseCase(c.sensorRepository),
            GetPeriodStatsUseCase(c.sensorRepository),
            ClearHistoryUseCase(c.sensorRepository),
            c.sensorHub,
            c.systemState
        )
        AiViewModel::class.java -> AiViewModel({ c.activityClassifier() }, c.sensorHub, c.systemState)
        DashboardViewModel::class.java -> DashboardViewModel(
            c.systemState, ObserveHistoryUseCase(c.sensorRepository), ObserveStorageFullUseCase(c.sensorRepository)
        )
        ScenarioViewModel::class.java -> ScenarioViewModel(
            c.sensorHub, ObserveRulesUseCase(c.scenarioRepository), ManageRulesUseCase(c.scenarioRepository), c.systemState
        )
        else -> throw IllegalArgumentException("Невідома ViewModel: ${modelClass.name}")
    } as T
}
