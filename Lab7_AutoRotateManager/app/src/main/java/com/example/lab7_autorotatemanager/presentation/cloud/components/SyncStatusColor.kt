package com.example.lab7_autorotatemanager.presentation.cloud.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.lab7_autorotatemanager.presentation.cloud.SyncStatus
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme

/** Green: last request succeeded; red: error or pending; yellow: sending; grey: idle/off. */
@Composable
@ReadOnlyComposable
fun SyncStatus.statusColor(): Color = when (this) {
    SyncStatus.SUCCESS -> AppTheme.status.ok
    SyncStatus.ERROR, SyncStatus.PENDING -> AppTheme.status.critical
    SyncStatus.SENDING -> AppTheme.status.warning
    SyncStatus.IDLE, SyncStatus.DISABLED -> AppTheme.status.idle
}
