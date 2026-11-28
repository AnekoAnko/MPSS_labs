package com.example.lab7_autorotatemanager.presentation.analytics.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.StatusDot
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Tilt chart from Room with the threshold line and a legend. */
@Composable
fun ChartCard(points: List<HistoryRecord>, threshold: Float, pointsLimit: Int) {
    SectionCard(title = "Нахил від вертикалі, °", subtitle = "останні $pointsLimit точок") {
        SensorLineChart(
            points = points,
            threshold = threshold,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusDot(MaterialTheme.colorScheme.primary)
            Text("значення", style = MaterialTheme.typography.bodySmall)
            StatusDot(AppTheme.status.critical)
            Text("спрацювання", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@PreviewLightDark
@Composable
private fun ChartCardPreview() = PreviewSurface {
    ChartCard(points = emptyList(), threshold = 60f, pointsLimit = 50)
}
