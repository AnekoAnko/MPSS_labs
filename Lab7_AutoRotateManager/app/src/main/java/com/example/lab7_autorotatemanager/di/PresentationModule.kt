package com.example.lab7_autorotatemanager.di

import com.example.lab7_autorotatemanager.data.device.ble.MockBleConnector
import com.example.lab7_autorotatemanager.data.device.ble.MockBleScanner
import com.example.lab7_autorotatemanager.data.remote.command.RemoteSourceFactory
import com.example.lab7_autorotatemanager.domain.ble.BleLogger
import com.example.lab7_autorotatemanager.domain.device.IActivityClassifier
import com.example.lab7_autorotatemanager.presentation.ai.AiViewModel
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsViewModel
import com.example.lab7_autorotatemanager.presentation.ble.BleViewModel
import com.example.lab7_autorotatemanager.presentation.cloud.CloudViewModel
import com.example.lab7_autorotatemanager.presentation.control.ControlViewModel
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardViewModel
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorViewModel
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioViewModel
import com.example.lab7_autorotatemanager.presentation.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Presentation layer: one definition per ViewModel; Koin passes use cases and device ports into constructors. */
val presentationModule = module {
    viewModel { MonitorViewModel(reader = get(), hub = get(), system = get()) }
    viewModel {
        val logger = BleLogger()
        BleViewModel(
            environment = get(),
            system = get(),
            logger = logger,
            scanner = MockBleScanner(logger),
            connectorFactory = { scope -> MockBleConnector(logger, scope) }
        )
    }
    viewModel { CloudViewModel(syncPending = get(), monitor = get(), system = get(), deviceId = get(DEVICE_ID)) }
    viewModel {
        ControlViewModel(
            actuator = get(),
            remote = RemoteSourceFactory.create(androidContext()),   // null when Firebase isn't configured
            reportStatus = get(),
            observeSettings = get(),
            updateSettings = get(),
            hub = get(),
            system = get(),
            deviceId = get(DEVICE_ID)
        )
    }
    viewModel {
        AnalyticsViewModel(
            saveReading = get(),
            observeHistory = get(),
            getPeriodStats = get(),
            clearHistory = get(),
            hub = get(),
            system = get()
        )
    }
    viewModel {
        val scope = this
        // The model is loaded lazily on a background thread by the ViewModel
        AiViewModel(
            classifierFactory = { scope.get<IActivityClassifier>() },
            hub = get(),
            system = get(),
            observeSettings = get()
        )
    }
    viewModel { DashboardViewModel(system = get(), observeHistory = get(), observeStorageFull = get()) }
    viewModel { ScenarioViewModel(hub = get(), observeRules = get(), manageRules = get(), system = get()) }
    viewModel { SettingsViewModel(observeSettings = get(), updateSettings = get()) }
}

/** All modules, started in AutoRotateApp. */
val appModules = listOf(dataModule, domainModule, presentationModule)
