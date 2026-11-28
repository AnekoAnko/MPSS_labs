package com.example.lab7_autorotatemanager.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Banner importance: red for alarms, yellow for warnings. */
enum class AlertLevel { CRITICAL, WARNING }

/** Full-width colored banner for alarms and warnings. */
@Composable
fun AlertBanner(text: String, level: AlertLevel, modifier: Modifier = Modifier) {
    val status = AppTheme.status
    val (container, content) = when (level) {
        AlertLevel.CRITICAL -> status.criticalContainer to status.onCriticalContainer
        AlertLevel.WARNING -> status.warningContainer to status.onWarningContainer
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}

@PreviewLightDark
@Composable
private fun AlertBannerPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlertBanner("ТРИВОГА: нахил 95° > 60°", AlertLevel.CRITICAL)
        AlertBanner("Пам'ять заповнена: нові записи йдуть лише в хмару", AlertLevel.WARNING)
    }
}
