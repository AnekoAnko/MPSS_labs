package com.example.lab7_autorotatemanager.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Round state indicator (connection, actuator, legend). */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier, size: Dp = 10.dp) {
    Box(modifier.size(size).background(color, CircleShape))
}

@PreviewLightDark
@Composable
private fun StatusDotPreview() = PreviewSurface {
    Row {
        StatusDot(AppTheme.status.ok, size = 16.dp)
        StatusDot(AppTheme.status.warning, size = 16.dp)
        StatusDot(AppTheme.status.critical, size = 16.dp)
        StatusDot(AppTheme.status.idle, size = 16.dp)
    }
}
