package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.GymController
import com.petegym.companion.core.*

@Composable internal fun WorkoutUnitsDialog(c: GymController, item: SessionItem, close: () -> Unit, correct: () -> Unit) {
    val machine = c.state.equipment.first { it.id == item.equipmentId }
    var scale by remember(item.id) { mutableStateOf(machine.scale) }
    val editable = GymDomain.canChangeEquipmentScale(c.state, machine.id)
    AlertDialog(onDismissRequest = close, title = { Text("Units for ${item.exerciseName}") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Equipment: ${machine.name}")
            val others = c.state.draft?.items.orEmpty().filter { it.id != item.id && it.equipmentId == machine.id }
            if (others.isNotEmpty()) Text("Shared with: ${others.joinToString { it.exerciseName }}", style = MaterialTheme.typography.bodySmall)
            ResistanceButtons(scale, editable) { scale = it }
            if (!editable) Text("This equipment has entered workout values. Finish the workout before changing its units. If the equipment link is wrong, correct it below.", style = MaterialTheme.typography.bodySmall)
            if (scale != machine.scale) Text("Applies to this physical equipment and its untouched workout entries. Historical results and saved targets retain their units.", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = correct, modifier = Modifier.testTag("correct_equipment_from_units")) { Text("Correct equipment link") }
            c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = {
        if (c.change { GymDomain.updateEquipment(it, machine.id, machine.name, machine.notes, machine.area, scale) }) close()
    }, enabled = c.writable && c.pending == 0 && !c.loading && !c.importing && editable, modifier = Modifier.testTag("save_equipment")) { Text("Save") } },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable internal fun WorkoutEquipmentCorrection(c: GymController, item: SessionItem, close: () -> Unit) {
    val state = c.state
    var selected by remember(item.id) { mutableStateOf<String?>(null) }
    var create by remember(item.id) { mutableStateOf(false) }
    var name by remember(item.id) { mutableStateOf("") }
    var scale by remember(item.id) { mutableStateOf(item.scale) }
    var permanent by remember(item.id) { mutableStateOf(false) }
    val routineContains = state.routines.find { it.id == state.draft?.routineId }?.items.orEmpty().any { it.equipmentId == item.equipmentId && it.exerciseId == item.exerciseId }
    val enabled = c.writable && c.pending == 0 && !c.loading && !c.importing
    AlertDialog(onDismissRequest = close, title = { Text("Equipment for ${item.exerciseName}") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Currently linked: ${item.equipmentName}")
            Text("Select the actual equipment. Confirm it supports this exercise and the required setup.", style = MaterialTheme.typography.bodySmall)
            state.equipment.filter { it.gymId == state.draft?.gymId && !it.archived && it.id != item.equipmentId }.forEach { machine ->
                FilterChip(selected == machine.id && !create, { selected = machine.id; create = false }, label = { Text("${machine.name} · ${unit(machine.scale)}") }, modifier = Modifier.testTag("correct_equipment_${machine.id}"))
            }
            FilterChip(create, { create = true; selected = null }, label = { Text("Register separate equipment") }, modifier = Modifier.testTag("correct_equipment_new"))
            if (create) {
                CompactInput(name, { name = it }, "Equipment name / number", Modifier.fillMaxWidth().testTag("correct_equipment_name"))
                if (!item.durationOnly) ResistanceButtons(scale) { scale = it }
            }
            if (routineContains) Row {
                Checkbox(permanent, { permanent = it }, modifier = Modifier.testTag("correct_equipment_routine"))
                Text("Also correct this saved routine", Modifier.padding(top = 12.dp))
            }
            Text("Entered values are retained. Checked entries cannot be moved; different units require empty load fields. Finished history stays unchanged.", style = MaterialTheme.typography.bodySmall)
            c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = {
        if (c.change { original ->
            val prepared = if (create) GymDomain.addEquipment(original, name, item.exerciseName, scale) else original
            GymDomain.correctSessionEquipment(prepared, item.id, if (create) prepared.equipment.last().id else checkNotNull(selected), permanent)
        }) close()
    }, enabled = enabled && (if (create) name.isNotBlank() else selected != null), modifier = Modifier.testTag("confirm_equipment_correction")) { Text("Confirm equipment") } },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}
