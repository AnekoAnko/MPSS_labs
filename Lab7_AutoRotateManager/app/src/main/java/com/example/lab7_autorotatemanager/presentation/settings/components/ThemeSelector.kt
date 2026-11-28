package com.example.lab7_autorotatemanager.presentation.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.lab7_autorotatemanager.domain.model.ThemeMode
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.common.components.SelectableChip
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Theme choice: follow the system, always light or always dark. Applied at once. */
@Composable
fun ThemeSelector(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    SectionCard(title = "Вигляд", subtitle = "Тема застосовується одразу") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                SelectableChip(mode.label, selected = mode == selected, onClick = { onSelect(mode) })
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ThemeSelectorPreview() = PreviewSurface {
    ThemeSelector(ThemeMode.DARK, onSelect = {})
}
