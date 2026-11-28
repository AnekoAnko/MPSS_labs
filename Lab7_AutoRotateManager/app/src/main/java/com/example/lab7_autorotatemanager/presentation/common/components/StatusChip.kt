package com.example.lab7_autorotatemanager.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Small pill "● text" in the state color, e.g. "● онлайн". */
@Composable
fun StatusChip(text: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StatusDot(color, size = 8.dp)
        Text(text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@PreviewLightDark
@Composable
private fun StatusChipPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusChip("онлайн", AppTheme.status.ok)
        StatusChip("у черзі 3", AppTheme.status.warning)
        StatusChip("помилка", AppTheme.status.critical)
    }
}
