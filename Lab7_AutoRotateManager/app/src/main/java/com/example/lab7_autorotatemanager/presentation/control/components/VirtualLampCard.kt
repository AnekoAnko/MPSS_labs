package com.example.lab7_autorotatemanager.presentation.control.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.StatusChip
import com.example.lab7_autorotatemanager.presentation.control.ActuatorStatus
import com.example.lab7_autorotatemanager.presentation.control.ControlSource
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Animated virtual lamp (relay) controlled from the app or Firebase control/led_status. */
@Composable
fun VirtualLampCard(lamp: ActuatorStatus) {
    val status = AppTheme.status
    val lampColor by animateColorAsState(
        if (lamp.on) Color(0xFFFFD54F) else MaterialTheme.colorScheme.surfaceVariant,
        label = "lamp"
    )
    SectionCard(title = "Віртуальна лампа (реле)", subtitle = "Хмара: control/led_status") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier
                    .size(64.dp)
                    .background(lampColor, CircleShape)
                    .border(3.dp, if (lamp.on) status.warning else status.idle, CircleShape)
            )
            Column {
                StatusChip(if (lamp.on) "УВІМКНЕНО" else "ВИМКНЕНО", if (lamp.on) status.ok else status.idle)
                lamp.changedAt?.let {
                    Text("$it · ${lamp.source.label}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun VirtualLampCardPreview() = PreviewSurface {
    VirtualLampCard(ActuatorStatus(on = true, source = ControlSource.REMOTE, changedAt = "12:00:01", hardware = false))
}
