package com.example.lab7_autorotatemanager.presentation.ai.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.presentation.theme.MonoSmall
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import com.example.lab7_autorotatemanager.presentation.theme.color

/** One class: label, colored probability bar and percent. */
@Composable
fun ProbabilityBar(activity: ActivityClass, probability: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(activity.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(78.dp))
        LinearProgressIndicator(
            progress = { probability.coerceIn(0f, 1f) },
            color = activity.color(),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            "${"%3.0f".format(probability * 100)}%",
            style = MonoSmall,
            modifier = Modifier.width(44.dp).padding(start = 6.dp)
        )
    }
}

@PreviewLightDark
@Composable
private fun ProbabilityBarPreview() = PreviewSurface {
    ProbabilityBar(ActivityClass.RUNNING, 0.82f)
}
