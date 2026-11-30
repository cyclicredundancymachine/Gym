package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.core.GymState

@Composable internal fun CompactAction(label: String, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable internal fun GymChooser(state: GymState, enabled: Boolean, modifier: Modifier = Modifier,
    onSelect: (String) -> Unit, onAdd: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        TextButton(onClick = { expanded = true }, enabled = enabled, modifier = Modifier.testTag("gym_chooser"),
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)) {
            Text(state.gyms.find { it.id == state.selectedGymId }?.name ?: "Choose gym",
                style = MaterialTheme.typography.titleLarge)
            Text("⌄", Modifier.padding(start = 8.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            state.gyms.filterNot { it.archived }.forEach { gym ->
                DropdownMenuItem(text = { Text(gym.name) }, onClick = { expanded = false; onSelect(gym.id) })
            }
            DropdownMenuItem(text = { Text("Add new gym") }, enabled = enabled && state.draft == null,
                modifier = Modifier.testTag("add_gym"), onClick = { expanded = false; onAdd() })
            if (state.draft != null) Text("To add a gym, finish or discard your workout in the Workout tab.",
                modifier = Modifier.widthIn(max = 260.dp).padding(horizontal = 12.dp, vertical = 8.dp).testTag("add_gym_unavailable_reason"),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
