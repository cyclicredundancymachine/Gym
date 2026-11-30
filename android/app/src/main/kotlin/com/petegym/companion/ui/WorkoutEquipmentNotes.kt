package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.GymController
import com.petegym.companion.core.*

@Composable internal fun WorkoutEquipmentNotes(c: GymController, item: SessionItem, enabled: Boolean) {
    val machine = c.state.equipment.find { it.id == item.equipmentId } ?: return
    OutlinedTextField(value = EquipmentNotes.personal(machine), onValueChange = { value ->
        if (value.length <= 4000) c.change { GymDomain.setEquipmentWorkoutNotes(it, machine.id, value) }
    }, enabled = enabled, label = { Text("Notes for next time") }, placeholder = { Text("e.g. Start heavier next time") },
        minLines = 1, maxLines = 4, textStyle = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().testTag("workout_equipment_notes_${machine.id}"))
    val setup = EquipmentNotes.workoutSetup(item, machine)
    if (setup.isNotBlank()) {
        var expanded by remember(item.id) { mutableStateOf(false) }
        TextButton(onClick = { expanded = !expanded }, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(if (expanded) "Hide exercise setup" else "Exercise setup")
        }
        if (expanded) Text(setup, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("workout_setup_${item.id}"))
    }
}
