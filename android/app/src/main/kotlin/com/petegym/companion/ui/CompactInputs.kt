package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable internal fun CompactInput(value: String, onValueChange: (String) -> Unit, label: String,
    modifier: Modifier = Modifier, keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default) {
    TextField(value, onValueChange, modifier = modifier, label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        textStyle = MaterialTheme.typography.bodyMedium, singleLine = true,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent))
}

@Composable internal fun AvailableTimeChooser(minutes: Int?, onChoose: (Int?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var custom by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().testTag("available_time"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
            Text("Available time", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            Text(minutes?.let { "$it min" } ?: "No time limit", style = MaterialTheme.typography.bodyMedium)
            Text("⌄", Modifier.padding(start = 12.dp))
        }
        DropdownMenu(expanded, { expanded = false }) {
            DropdownMenuItem(text = { Text("No time limit") }, onClick = { onChoose(null); expanded = false })
            listOf(15,30,45,60,90,120).forEach { value -> DropdownMenuItem(text = { Text("$value min") }, onClick = { onChoose(value); expanded = false }) }
            DropdownMenuItem(text = { Text("Custom…") }, onClick = { expanded = false; input = minutes?.toString() ?: ""; custom = true })
        }
    }
    if (custom) AlertDialog(onDismissRequest = { custom = false }, title = { Text("Available time") },
        text = { CompactInput(input, { input = it }, "Minutes (1–1440)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) },
        confirmButton = { TextButton(onClick = { input.toIntOrNull()?.takeIf { it in 1..1440 }?.let { onChoose(it); custom = false } },
            enabled = input.toIntOrNull()?.let { it in 1..1440 } == true) { Text("Set time") } },
        dismissButton = { TextButton(onClick = { custom = false }) { Text("Cancel") } })
}
