package com.example.lab7_autorotatemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.ai.AiScreen
import com.example.lab7_autorotatemanager.presentation.ai.AiViewModel
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsScreen
import com.example.lab7_autorotatemanager.presentation.analytics.AnalyticsViewModel
import com.example.lab7_autorotatemanager.presentation.ble.BleScreen
import com.example.lab7_autorotatemanager.presentation.ble.BleViewModel
import com.example.lab7_autorotatemanager.presentation.cloud.CloudAction
import com.example.lab7_autorotatemanager.presentation.cloud.CloudScreen
import com.example.lab7_autorotatemanager.presentation.cloud.CloudViewModel
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.control.ControlAction
import com.example.lab7_autorotatemanager.presentation.control.ControlScreen
import com.example.lab7_autorotatemanager.presentation.control.ControlViewModel
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardScreen
import com.example.lab7_autorotatemanager.presentation.dashboard.DashboardViewModel
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorAction
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorScreen
import com.example.lab7_autorotatemanager.presentation.monitor.MonitorViewModel
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioScreen
import com.example.lab7_autorotatemanager.presentation.scenario.ScenarioViewModel
import com.example.lab7_autorotatemanager.presentation.settings.SettingsScreen
import com.example.lab7_autorotatemanager.presentation.settings.SettingsViewModel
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
        // Create background ViewModels eagerly so they subscribe even before their tab is opened
        bleVm        // sends ALARM:ON to the hub even if the BLE tab was never opened
        cloudVm
        controlVm
        analyticsVm
        aiVm
        scenarioVm   // rules work from any tab

        setContent {
            MaterialTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }   // one-off messages from all screens
                ) { padding ->
                    var tab by rememberSaveable { mutableIntStateOf(0) }   // selected tab is UI state
                    Column(Modifier.padding(padding).consumeWindowInsets(padding)) {
                        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                            TABS.forEachIndexed { i, title ->
                                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title) })
                            }
                        }
                        when (tab) {
                            0 -> DashboardScreen(dashboardVm)
                            1 -> MonitorScreen(monitorVm) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AiScreen(aiVm)        // AI Insights
                                    CloudScreen(cloudVm)
                                }
                            }
                            2 -> BleScreen(bleVm)
                            3 -> ControlScreen(controlVm)
                            4 -> AnalyticsScreen(analyticsVm)
                            5 -> ScenarioScreen(scenarioVm)
                            else -> SettingsScreen(settingsVm)
                        }
                    }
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

    private companion object {
        val TABS = listOf("Dashboard", "Сенсор", "BLE-хаб", "Керування", "Аналітика", "Сценарії", "Налаштування")
    }
}
