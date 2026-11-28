package com.example.lab7_autorotatemanager.presentation.ble.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.ble.BleLogEntry
import com.example.lab7_autorotatemanager.domain.ble.LogType
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Dark terminal with the BLE exchange log; scrolls to the newest entry. */
@Composable
fun Terminal(entries: List<BleLogEntry>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(entries.size) {
        if (entries.isNotEmpty()) listState.animateScrollToItem(entries.lastIndex)
    }
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(AppTheme.status.terminal, MaterialTheme.shapes.small)
            .padding(8.dp)
    ) {
        items(entries) { e ->
            Text("${e.time} ${e.type.tag} ${e.message}", color = e.type.terminalColor(), style = MonoSmall)
        }
    }
}

/** Terminal colors are fixed (dark background in both themes). */
private fun LogType.terminalColor(): Color = when (this) {
    LogType.TX -> Color(0xFF4FC3F7)
    LogType.RX -> Color(0xFF81C784)
    LogType.WARN -> Color(0xFFFFD54F)
    LogType.ERROR -> Color(0xFFE57373)
    LogType.INFO -> Color(0xFFBDBDBD)
}

@PreviewLightDark
@Composable
private fun TerminalPreview() = PreviewSurface {
    Terminal(
        listOf(
            BleLogEntry("12:00:01.120", LogType.TX, "WRITE COMMAND \"ALARM:ON\""),
            BleLogEntry("12:00:01.270", LogType.RX, "NOTIFY STATUS \"alarm=ON\""),
            BleLogEntry("12:00:02.000", LogType.WARN, "Пакет втрачено, повтор 1")
        )
    )
}
