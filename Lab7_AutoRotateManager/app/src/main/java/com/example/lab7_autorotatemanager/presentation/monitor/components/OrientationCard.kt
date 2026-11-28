package com.example.lab7_autorotatemanager.presentation.monitor.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.DeviceOrientation
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlin.math.abs
import kotlin.math.min

/** Detected orientation, the canvas indicator and the tilt bar (0..90°). */
@Composable
fun OrientationCard(orientation: DeviceOrientation, x: Float, y: Float, screenAngle: Float) {
    SectionCard(title = "Орієнтація", subtitle = orientation.label) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            OrientationIndicator(x = x, y = y, angle = screenAngle)
        }
        Text("Нахил від вертикалі: ${"%.0f".format(abs(screenAngle))}°", style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            progress = { min(abs(screenAngle), 90f) / 90f },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@PreviewLightDark
@Composable
private fun OrientationCardPreview() = PreviewSurface {
    OrientationCard(DeviceOrientation.PORTRAIT, x = 2f, y = 9.5f, screenAngle = 12f)
}
