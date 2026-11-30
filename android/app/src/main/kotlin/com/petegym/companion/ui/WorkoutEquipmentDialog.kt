package com.petegym.companion.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.petegym.companion.core.*

@Composable internal fun WorkoutEquipmentDialog(state: GymState, enabled: Boolean, permanent: Boolean,
    onScope: (Boolean) -> Unit, onChoose: (ExerciseChoice, String) -> Unit,
    onNewMovement: (String, String, String, String) -> Unit, onNewEquipment: (String, String, String) -> Unit,
    onCatalogue: () -> Unit, onClose: () -> Unit, error: String?, visible: Boolean = true) {
    var query by rememberSaveable { mutableStateOf("") }
    var gymOnly by rememberSaveable { mutableStateOf(false) }
    var areas by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var kinds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var descending by rememberSaveable { mutableStateOf(false) }
    var filters by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<ExerciseChoice?>(null) }
    var custom by remember { mutableStateOf(false) }
    val choices = remember(state) { ExercisePicker.choices(state) }
    val results = remember(choices, query, gymOnly, areas, kinds, descending) {
        ExercisePicker.search(choices, state, query, gymOnly, areas.toSet(), kinds.toSet(), descending)
    }
    // Keep the exercise search and filters while registering equipment in the adjacent editor.
    if (!visible) return
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars).imePadding().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Add exercise", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onClose) { Text("Close") }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(!permanent, { onScope(false) }, label = { Text("This workout") }, modifier = Modifier.testTag("add_scope_workout"))
                    FilterChip(permanent, { onScope(true) }, label = { Text("Saved routine") }, modifier = Modifier.testTag("add_scope_routine"))
                }
                OutlinedTextField(query, { query = it }, label = { Text("Search exercises or equipment") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("exercise_picker_search"))
                FilterChip(gymOnly, { gymOnly = !gymOnly }, label = { Text("Available in this gym") }, modifier = Modifier.testTag("exercise_picker_gym_only"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactAction("Filters (${areas.size + kinds.size})", onClick = { filters = true })
                    CompactAction(if (descending) "Z–A" else "A–Z", onClick = { descending = !descending })
                    CompactAction("Create custom", enabled = enabled, onClick = { custom = true })
                    TextButton(onClick = onCatalogue, enabled = enabled, modifier = Modifier.testTag("open_full_equipment_list"), contentPadding = PaddingValues(horizontal = 0.dp)) { Text("Add new equipment") }
                }
                Text("${results.size} exercises", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("exercise_picker_list"), contentPadding = PaddingValues(bottom = 16.dp)) {
                    if (results.isEmpty()) item { Text("No matches. Clear filters or add an exercise.", Modifier.padding(vertical = 16.dp)) }
                    items(results, key = { it.key }) { choice ->
                        Column(Modifier.fillMaxWidth().clickable(enabled && choice.loggingSupported) {
                            val link = choice.links.singleOrNull()
                            if (link != null && !link.alreadyAdded) onChoose(choice, link.equipmentId) else selected = choice
                        }.padding(vertical = 8.dp).testTag("exercise_choice_${choice.key}")) {
                            Text(choice.name, style = MaterialTheme.typography.bodyLarge)
                            Text("${choice.bodyArea} · ${choice.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!choice.loggingSupported) Text("Workout logging not available yet", style = MaterialTheme.typography.labelSmall)
                            else if (choice.links.isNotEmpty()) Text(choice.links.take(2).joinToString(" · ") { link ->
                                state.equipment.first { it.id == link.equipmentId }.name + if (link.alreadyAdded) " (added)" else ""
                            } + if (choice.links.size > 2) " · +${choice.links.size - 2} more" else "", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        if (filters) CatalogueFilters(areas, kinds, { areas = it }, { kinds = it }, "Filter exercises", true) { filters = false }
        if (custom) CustomExerciseDialog(enabled, { custom = false }) { name, body, category ->
            custom = false
            selected = ExerciseChoice("custom", name, body, category, true)
        }
        selected?.let { choice ->
            ExerciseEquipmentDialog(state, choice, enabled, error, onClose = { selected = null },
                onRegister = { onNewEquipment(choice.name, choice.bodyArea, choice.category) },
                onConfirm = { machineId ->
                    if (choice.key == "custom") onNewMovement(machineId, choice.name, choice.bodyArea, choice.category)
                    else onChoose(choice, machineId)
                })
        }
    }
}

@Composable private fun ExerciseEquipmentDialog(state: GymState, choice: ExerciseChoice, enabled: Boolean, error: String?,
    onClose: () -> Unit, onRegister: () -> Unit, onConfirm: (String) -> Unit) {
    val machines = state.equipment.filter { it.gymId == state.draft?.gymId && !it.archived }
    var showOthers by remember(choice.key) { mutableStateOf(choice.links.isEmpty()) }
    var pending by remember(choice.key) { mutableStateOf<String?>(null) }
    AlertDialog(onDismissRequest = onClose, title = { Text(choice.name) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Choose equipment", style = MaterialTheme.typography.titleSmall)
            machines.filter { m -> showOthers || choice.links.any { it.equipmentId == m.id } }.forEach { machine ->
                val link = choice.links.firstOrNull { it.equipmentId == machine.id && !it.alreadyAdded }
                    ?: choice.links.firstOrNull { it.equipmentId == machine.id }
                OutlinedButton(onClick = { if (link != null) onConfirm(machine.id) else pending = machine.id }, enabled = enabled && link?.alreadyAdded != true,
                    modifier = Modifier.fillMaxWidth().testTag("exercise_equipment_${machine.id}")) {
                    Text("${machine.name} · ${unit(machine.scale)}${if (link?.alreadyAdded == true) " · Already added" else ""}")
                }
            }
            if (!showOthers) TextButton(onClick = { showOthers = true }) { Text("Use another recorded machine") }
            TextButton(onClick = onRegister, enabled = enabled) { Text("Register new equipment") }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Cancel") } })
    pending?.let { id ->
        AlertDialog(onDismissRequest = { pending = null }, title = { Text("Confirm equipment supports exercise") },
            text = { Column {
                Text("Use ${state.equipment.first { it.id == id }.name} for ${choice.name}? Confirm the required setup and attachments are available.")
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            } },
            confirmButton = { TextButton(onClick = { onConfirm(id) }, enabled = enabled, modifier = Modifier.testTag("confirm_machine_movement")) { Text("Add exercise") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancel") } })
    }
}

@Composable private fun CustomExerciseDialog(enabled: Boolean, close: () -> Unit, onChoose: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = close, title = { Text("Custom exercise") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            OutlinedTextField(name, { name = it }, label = { Text("Exercise name") }, modifier = Modifier.testTag("new_machine_movement"))
            ExerciseClassification("Body area", body, EquipmentCatalogue.bodyAreas) { body = it }
            ExerciseClassification("Category", category, EquipmentCatalogue.categories.filter { it !in setOf("Cardio", "Duration") }) { category = it }
        }
    }, confirmButton = { TextButton(onClick = { onChoose(name.trim(), body, category) }, enabled = enabled && name.isNotBlank()) { Text("Choose equipment") } },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable private fun ExerciseClassification(label: String, value: String, values: List<String>, onChoose: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) { Text("$label: ${value.ifBlank { ExercisePicker.UNCLASSIFIED }}") }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            (listOf("") + values).forEach { option -> DropdownMenuItem(text = { Text(option.ifBlank { ExercisePicker.UNCLASSIFIED }) },
                onClick = { onChoose(option); expanded = false }) }
        }
    }
}
