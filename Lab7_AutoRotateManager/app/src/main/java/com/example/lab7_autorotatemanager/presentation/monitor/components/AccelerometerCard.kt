package com.example.lab7_autorotatemanager.presentation.monitor.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.theme.MonoLarge
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Filtered accelerometer values per axis. */
@Composable
fun AccelerometerCard(x: Float, y: Float, z: Float) {
    SectionCard(title = "Акселерометр", subtitle = "м/с², після низькочастотного фільтра") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("X" to x, "Y" to y, "Z" to z).forEach { (name, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("%+.2f".format(value), style = MonoLarge)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AccelerometerCardPreview() = PreviewSurface {
    AccelerometerCard(x = 0.12f, y = 9.71f, z = 1.05f)
}
