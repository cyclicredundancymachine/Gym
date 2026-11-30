package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable internal fun WorkoutReminderSettings(enabled: Boolean, minutes: Int, onChange: (Boolean,Int) -> Unit) {
    var custom by remember { mutableStateOf(false) }
    var value by remember(minutes) { mutableStateOf(minutes.toString()) }
    Text("Workout reminders", style = MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Inactivity reminder tone")
        Switch(checked = enabled,onCheckedChange = { onChange(it,minutes) },modifier = Modifier.testTag("workout_reminders_enabled"))
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(5,10,15,30).forEach { interval -> FilterChip(selected = minutes == interval, onClick = { onChange(enabled,interval) }, label = { Text("$interval min") }, modifier = Modifier.testTag("workout_reminder_$interval")) }
        TextButton(onClick = { value = minutes.toString(); custom = true }) { Text("Custom ($minutes min)") }
    }
    if (custom) AlertDialog(onDismissRequest = { custom = false },title = { Text("Reminder interval") },text = {
        OutlinedTextField(value,onValueChange = { value = it.filter(Char::isDigit).take(3) },label = { Text("Minutes (1–120)") },singleLine = true,keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),modifier = Modifier.testTag("workout_reminder_custom"))
    },confirmButton = { TextButton(onClick = { onChange(enabled,value.toInt()); custom = false },enabled = value.toIntOrNull() in 1..120) { Text("Save") } },dismissButton = { TextButton(onClick = { custom = false }) { Text("Cancel") } })
}
