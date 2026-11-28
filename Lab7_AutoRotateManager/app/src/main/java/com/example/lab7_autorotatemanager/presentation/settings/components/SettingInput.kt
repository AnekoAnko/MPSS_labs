package com.example.lab7_autorotatemanager.presentation.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.lab7_autorotatemanager.domain.model.SettingField
import com.example.lab7_autorotatemanager.presentation.settings.FieldState
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface

/** Numeric text field with the allowed range as a hint and the validation error in red. */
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

@PreviewLightDark
@Composable
private fun SettingInputPreview() = PreviewSurface {
    Column {
        SettingInput(SettingField.TILT_THRESHOLD, FieldState("60"), onChange = {})
        SettingInput(SettingField.TILT_THRESHOLD, FieldState("500", error = "Допустимо 15–170 °"), onChange = {})
    }
}
