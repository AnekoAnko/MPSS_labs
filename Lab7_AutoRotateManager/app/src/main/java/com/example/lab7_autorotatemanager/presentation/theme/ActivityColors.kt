package com.example.lab7_autorotatemanager.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.example.lab7_autorotatemanager.domain.model.ActivityClass

/** Color of an activity class (label, probability bar, dashboard), adapted to light/dark theme. */
@Composable
@ReadOnlyComposable
fun ActivityClass.color(): Color = when (this) {
    ActivityClass.STILL -> AppTheme.status.idle
    ActivityClass.WALKING -> AppTheme.status.ok
    ActivityClass.RUNNING -> AppTheme.status.warning
    ActivityClass.ANOMALY -> AppTheme.status.critical
}
