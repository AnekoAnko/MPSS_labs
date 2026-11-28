package com.example.lab7_autorotatemanager.presentation.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.SettingGroup
import com.example.lab7_autorotatemanager.presentation.common.components.SectionCard
import com.example.lab7_autorotatemanager.presentation.settings.FieldState
import com.example.lab7_autorotatemanager.presentation.settings.SettingsState
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Card with every field of one [SettingGroup]. */
@Composable
fun SettingsGroupCard(group: SettingGroup, fields: Map<SettingField, FieldState>, onEdit: (SettingField, String) -> Unit) {
    SectionCard(title = group.title) {
        SettingField.entries.filter { it.group == group }.forEach { field ->
            SettingInput(field, fields[field] ?: FieldState("")) { onEdit(field, it) }
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsGroupCardPreview() = PreviewSurface {
    SettingsGroupCard(SettingGroup.ALARM, SettingsState().fields, onEdit = { _, _ -> })
}
