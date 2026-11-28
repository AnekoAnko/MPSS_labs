package com.example.lab7_autorotatemanager.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.domain.model.SettingGroup
import com.example.lab7_autorotatemanager.presentation.common.LocalSnackbarHostState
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
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingGroup.entries.forEach { group ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(group.title, fontWeight = FontWeight.Bold)
                    SettingField.entries.filter { it.group == group }.forEach { field ->
                        val fs = state.fields[field] ?: FieldState("")
                        SettingInput(field, fs) { onAction(SettingsAction.Edit(field, it)) }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onAction(SettingsAction.Save) }, enabled = state.canSave) { Text("Зберегти") }
            OutlinedButton(onClick = { onAction(SettingsAction.Discard) }, enabled = state.isDirty) { Text("Скасувати") }
        }
        TextButton(onClick = { onAction(SettingsAction.ResetDefaults) }) { Text("Відновити стандартні значення") }
    }
}

/** Numeric text field with range hint and validation error. */
@Composable
fun SettingInput(field: SettingField, state: FieldState, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = state.text,
        onValueChange = onChange,
        label = { Text(field.label) },
        suffix = { Text(field.unit) },
        singleLine = true,
        isError = state.error != null,
        supportingText = { Text(state.error ?: "Допустимо ${field.rangeText}") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}
