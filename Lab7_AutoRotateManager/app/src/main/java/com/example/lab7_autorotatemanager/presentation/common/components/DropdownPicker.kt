package com.example.lab7_autorotatemanager.presentation.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Button showing the current value; opens a menu with [options] and returns the chosen index. */
@Composable
fun DropdownPicker(current: String, options: List<String>, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { open = true }) { Text("$current ▾") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, label ->
                DropdownMenuItem(text = { Text(label) }, onClick = { open = false; onSelect(i) })
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DropdownPickerPreview() = PreviewSurface {
    DropdownPicker("X", listOf("X", "Y", "Z"), onSelect = {})
}
