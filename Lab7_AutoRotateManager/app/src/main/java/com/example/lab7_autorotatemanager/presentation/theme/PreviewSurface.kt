package com.example.lab7_autorotatemanager.presentation.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Wraps a component in the app theme for @Preview. */
@Composable
fun PreviewSurface(content: @Composable () -> Unit) {
    AutoRotateTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(Modifier.padding(12.dp)) { content() }
        }
    }
}
