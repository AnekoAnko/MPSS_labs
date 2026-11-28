package com.example.lab7_autorotatemanager.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ActuatorSnapshot
import com.example.lab7_autorotatemanager.domain.model.AiSnapshot
import com.example.lab7_autorotatemanager.domain.model.BleLink
import com.example.lab7_autorotatemanager.domain.model.CloudLink
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.common.components.AlertBanner
import com.example.lab7_autorotatemanager.presentation.common.components.AlertLevel
import com.example.lab7_autorotatemanager.presentation.dashboard.components.AiStateCard
import com.example.lab7_autorotatemanager.presentation.dashboard.components.LinkStatusCard
import com.example.lab7_autorotatemanager.presentation.dashboard.components.QuickControlsCard
import com.example.lab7_autorotatemanager.presentation.dashboard.components.RecentRecordsCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** Dashboard: renders state, sends actions, shows events. */
@Composable
fun DashboardScreen(vm: DashboardViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current
    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            when (e) {
                is DashboardEvent.ShowMessage -> launch { snackbar.showSnackbar(e.text) }
            }
        }
    }
    DashboardContent(state, vm::onAction)
}

@Composable
fun DashboardContent(s: DashboardState, onAction: (DashboardAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (s.critical) AlertBanner("КРИТИЧНИЙ СТАН: актуатори ввімкнено, ALARM:ON → BLE-хаб", AlertLevel.CRITICAL)
        if (s.storageFull) {
            AlertBanner("Пам'ять заповнена: старі синхронізовані записи видалено, нові йдуть лише в хмару", AlertLevel.WARNING)
        }

        AiStateCard(s.ai, s.orientation)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LinkStatusCard(
                title = "Хмара (Firebase)",
                ok = s.cloud.configured && s.cloud.online,
                warn = s.cloud.pending > 0,
                lines = listOf(
                    if (!s.cloud.configured) "не налаштовано" else if (s.cloud.online) "онлайн" else "офлайн",
                    s.cloud.status,
                    "у черзі: ${s.cloud.pending}",
                    "синхр.: ${s.cloud.lastSync ?: "—"}"
                ),
                modifier = Modifier.weight(1f)
            )
            LinkStatusCard(
                title = "BLE-хаб (Mock)",
                ok = s.ble.linkUp,
                warn = false,
                lines = listOf(
                    s.ble.state,
                    s.ble.device ?: "пристрій не вибрано",
                    s.ble.lastStatus ?: "—",
                    "TX: ${s.ble.lastCommand ?: "—"}"
                ),
                modifier = Modifier.weight(1f)
            )
        }

        QuickControlsCard(s.actuators, onAction)
        RecentRecordsCard(s.records, s.recordCount)
    }
}

@PreviewLightDark
@Composable
private fun DashboardContentPreview() = PreviewSurface {
    DashboardContent(
        DashboardState(
            ai = AiSnapshot(stable = ActivityClass.ANOMALY, current = ActivityClass.ANOMALY, confidence = 0.9f),
            critical = true,
            cloud = CloudLink(online = true, status = "Синхронізовано", pending = 2, lastSync = "12:00:01"),
            ble = BleLink(state = "Connected", linkUp = true, device = "AR-Hub-46", lastStatus = "relay=OFF", lastCommand = "ALARM:ON"),
            actuators = ActuatorSnapshot(flashlight = true, siren = true),
            records = listOf(RecordItem("12:00:05", 95.2f, "PORTRAIT", "ANOMALY", triggered = true, synced = false)),
            recordCount = 120
        ),
        onAction = {}
    )
}
