package com.example.lab7_autorotatemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.presentation.ai.AiScreen
import com.example.lab7_autorotatemanager.presentation.ai.AiViewModel
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsScreen
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsViewModel
import com.example.lab7_autorotatemanager.presentation.ble.BleScreen
import com.example.lab7_autorotatemanager.presentation.ble.BleViewModel
import com.example.lab7_autorotatemanager.presentation.cloud.CloudAction
import com.example.lab7_autorotatemanager.presentation.cloud.CloudScreen
import com.example.lab7_autorotatemanager.presentation.cloud.CloudViewModel
import com.example.lab7_autorotatemanager.presentation.control.ControlAction
import com.example.lab7_autorotatemanager.presentation.control.ControlScreen
import com.example.lab7_autorotatemanager.presentation.control.ControlViewModel
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardScreen
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardViewModel
import com.example.lab7_autorotatemanager.presentation.main.AppTab
import com.example.lab7_autorotatemanager.presentation.main.MainScaffold
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorAction
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorScreen
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorViewModel
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioScreen
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioViewModel
import com.example.lab7_autorotatemanager.presentation.settings.SettingsAction
import com.example.lab7_autorotatemanager.presentation.settings.SettingsScreen
import com.example.lab7_autorotatemanager.presentation.settings.SettingsViewModel
import com.example.lab7_autorotatemanager.presentation.theme.AutoRotateTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * Hosts the screens and forwards lifecycle events to ViewModels as actions.
 * ViewModels are injected by Koin (definitions in di/PresentationModule.kt).
 */
class MainActivity : ComponentActivity() {

    private val monitorVm: MonitorViewModel by viewModel()     // sensor and orientation
    private val bleVm: BleViewModel by viewModel()             // BLE hub (mock)
    private val cloudVm: CloudViewModel by viewModel()         // cloud sync
    private val controlVm: ControlViewModel by viewModel()     // actuators
    private val analyticsVm: AnalyticsViewModel by viewModel() // Room + chart
    private val aiVm: AiViewModel by viewModel()               // on-device ML
    private val dashboardVm: DashboardViewModel by viewModel() // main dashboard
    private val scenarioVm: ScenarioViewModel by viewModel()   // smart scenarios
    private val settingsVm: SettingsViewModel by viewModel()   // user settings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Create background ViewModels eagerly so they subscribe even before their tab is opened
        bleVm        // sends ALARM:ON to the hub even if the BLE tab was never opened
        cloudVm
        controlVm
        analyticsVm
        aiVm
        scenarioVm   // rules work from any tab

        setContent {
            val settings by settingsVm.state.collectAsStateWithLifecycle()
            val darkTheme = when (settings.saved.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            AutoRotateTheme(darkTheme = darkTheme) {
                val dashboard by dashboardVm.state.collectAsStateWithLifecycle()
                MainScaffold(
                    critical = dashboard.critical,
                    darkTheme = darkTheme,
                    onToggleTheme = { settingsVm.onAction(SettingsAction.ToggleTheme(darkNow = darkTheme)) }
                ) { tab ->
                    when (tab) {
                        AppTab.DASHBOARD -> DashboardScreen(dashboardVm)
                        AppTab.SENSOR -> MonitorScreen(monitorVm) {
                            AiScreen(aiVm)        // AI Insights
                            CloudScreen(cloudVm)
                        }
                        AppTab.BLE -> BleScreen(bleVm)
                        AppTab.CONTROL -> ControlScreen(controlVm)
                        AppTab.ANALYTICS -> AnalyticsScreen(analyticsVm)
                        AppTab.SCENARIOS -> ScenarioScreen(scenarioVm)
                        AppTab.SETTINGS -> SettingsScreen(settingsVm)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        cloudVm.onAction(CloudAction.Start)       // watch the network (pending queue)
        controlVm.onAction(ControlAction.Start)   // listen for Firebase commands
    }

    override fun onResume() {
        super.onResume()
        monitorVm.onAction(MonitorAction.Start)   // screen visible: start the sensor
    }

    override fun onPause() {
        monitorVm.onAction(MonitorAction.Stop)    // screen hidden: stop the sensor to save battery
        super.onPause()
    }

    override fun onStop() {
        // Skip on rotation: the Activity is recreated, network subscriptions stay alive
        if (!isChangingConfigurations) {
            cloudVm.onAction(CloudAction.Stop)
            controlVm.onAction(ControlAction.Stop)
        }
        super.onStop()
    }
}
