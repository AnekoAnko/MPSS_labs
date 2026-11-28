package com.example.lab7_autorotatemanager.presentation.monitor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Canvas indicator: the arrow shows real-world "up", the dot shows gravity in the screen plane. */
@Composable
fun OrientationIndicator(x: Float, y: Float, angle: Float, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier.size(200.dp)) {
        val r = size.minDimension / 2 * 0.9f
        drawCircle(color = outline, radius = r, style = Stroke(width = 6f))

        rotate(degrees = angle) {
            val tip = Offset(center.x, center.y - r * 0.8f)
            drawLine(primary, center, tip, strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(primary, tip, Offset(tip.x - 20f, tip.y + 28f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(primary, tip, Offset(tip.x + 20f, tip.y + 28f), strokeWidth = 10f, cap = StrokeCap.Round)
        }

        val g = Metric.GRAVITY
        val dot = Offset(
            center.x + (-x / g).coerceIn(-1f, 1f) * r,
            center.y + (y / g).coerceIn(-1f, 1f) * r
        )
        drawCircle(color = secondary, radius = 16f, center = dot)
    }
}

@PreviewLightDark
@Composable
private fun OrientationIndicatorPreview() = PreviewSurface {
    OrientationIndicator(x = 3f, y = 9f, angle = 18f)
}
