package com.example.lab7_autorotatemanager.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.model.SettingGroup
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
import com.example.lab7_autorotatemanager.presentation.common.components.AlertBanner
import com.example.lab7_autorotatemanager.presentation.common.components.AlertLevel
import com.example.lab7_autorotatemanager.presentation.settings.components.SettingsGroupCard
import com.example.lab7_autorotatemanager.presentation.settings.components.ThemeSelector
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import kotlinx.coroutines.launch

/** Settings tab: renders state, sends actions, shows events. */
@Composable
fun SettingsScreen(vm: SettingsViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            when (event) {
                is SettingsEvent.ShowMessage -> launch { snackbar.showSnackbar(event.text) }
            }
        }
    }

    SettingsContent(state = state, onAction = vm::onAction)
}

/** Form grouped by topic; each field shows its allowed range and an error under it. */
@Composable
fun SettingsContent(state: SettingsState, onAction: (SettingsAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ThemeSelector(state.saved.themeMode) { onAction(SettingsAction.SetTheme(it)) }
        if (state.hasErrors) AlertBanner("Є некоректні значення: виправте поля, позначені червоним", AlertLevel.WARNING)
        SettingGroup.entries.forEach { group ->
            SettingsGroupCard(group, state.fields) { field, text -> onAction(SettingsAction.Edit(field, text)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onAction(SettingsAction.Save) }, enabled = state.canSave) { Text("Зберегти") }
            OutlinedButton(onClick = { onAction(SettingsAction.Discard) }, enabled = state.isDirty) { Text("Скасувати") }
        }
        TextButton(onClick = { onAction(SettingsAction.ResetDefaults) }) { Text("Відновити стандартні значення") }
    }
}

@PreviewLightDark
@Composable
private fun SettingsContentPreview() = PreviewSurface {
    SettingsContent(SettingsState(), onAction = {})
}
