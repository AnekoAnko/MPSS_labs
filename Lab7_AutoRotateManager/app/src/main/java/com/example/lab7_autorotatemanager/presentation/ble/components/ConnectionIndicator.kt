package com.example.lab7_autorotatemanager.presentation.ble.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.ble.BleConnectionState
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.StatusChip
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Connection state of the hub with a colored dot and the device name. */
@Composable
fun ConnectionIndicator(state: BleConnectionState, deviceName: String?) {
    val color = when (state) {
        BleConnectionState.CONNECTED, BleConnectionState.TRANSFERRING -> AppTheme.status.ok
        BleConnectionState.DISCONNECTED -> AppTheme.status.idle
        else -> AppTheme.status.warning
    }
    SectionCard(title = "З'єднання", subtitle = deviceName ?: "Немає активного з'єднання") {
        StatusChip(state.label, color)
    }
}

@PreviewLightDark
@Composable
private fun ConnectionIndicatorPreview() = PreviewSurface {
    ConnectionIndicator(BleConnectionState.CONNECTED, "AR-Hub-46")
}
