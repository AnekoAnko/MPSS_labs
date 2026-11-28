package com.example.lab7_autorotatemanager.presentation.common.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Monospace log lines (event journal); shows [emptyText] when there are none. */
@Composable
fun LogLines(lines: List<String>, modifier: Modifier = Modifier, emptyText: String = "—") {
    Column(modifier) {
        if (lines.isEmpty()) {
            Text(emptyText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        lines.forEach { Text(it, style = MonoSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@PreviewLightDark
@Composable
private fun LogLinesPreview() = PreviewSurface {
    LogLines(listOf("12:00:01  Сирена УВІМК · авто", "12:00:06  Сирена ВИМК · авто"))
}
