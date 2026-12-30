package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.core.LoadScale
import com.petegym.companion.core.PhotoExerciseSuggestion

internal data class EquipmentFields(
    val name: String = "", val exerciseName: String = "", val notes: String = "",
    val area: String = "", val scale: LoadScale = LoadScale.LB,
    val additionalExercises: List<PhotoExerciseSuggestion> = emptyList(),
    val bodyArea: String = "", val category: String = "",
)

@Composable internal fun EquipmentEditor(
    initial: EquipmentFields, editing: Boolean, sharedExerciseCount: Int = 1,
    scaleEditable: Boolean = true, error: String? = null, saveLabel: String = "Save",
    exerciseSuggestions: List<PhotoExerciseSuggestion> = emptyList(),
    onSave: (EquipmentFields) -> Boolean, onClose: () -> Unit, onCancel: () -> Unit = onClose,
) {
    var name by remember(initial) { mutableStateOf(initial.name) }
    var exercise by remember(initial) { mutableStateOf(initial.exerciseName) }
    var notes by remember(initial) { mutableStateOf(initial.notes) }
    var area by remember(initial) { mutableStateOf(initial.area) }
    var scale by remember(initial) { mutableStateOf(initial.scale) }
    var additional by remember(initial) { mutableStateOf(initial.additionalExercises) }
    AlertDialog(onDismissRequest = onCancel, modifier = Modifier.testTag("equipment_editor"),
        title = { Text(if (editing) "Edit equipment" else "Add equipment") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CompactInput(name, { name = it }, "Equipment name / number", Modifier.fillMaxWidth().testTag("equipment_name"))
                CompactInput(exercise, { exercise = it }, "Exercise name", Modifier.fillMaxWidth().testTag("exercise_name"))
                SupportedExerciseChoices(exerciseSuggestions, additional) { additional = it }
                if (editing && sharedExerciseCount > 1) Text("This exercise name is shared by $sharedExerciseCount equipment records. A spelling correction updates their current exercise name; past workouts stay as recorded.", style = MaterialTheme.typography.bodySmall)
                Text("Resistance", style = MaterialTheme.typography.labelLarge)
                ResistanceButtons(scale, scaleEditable) { scale = it }
                if (scale == LoadScale.LEVEL) Text("Use Level 0 for bodyweight-only equipment.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("level_zero_hint"))
                if (!scaleEditable) Text("This workout already has values for this equipment. Finish it before changing units; entered values keep their original units.", style = MaterialTheme.typography.bodySmall)
                if (editing && scale != initial.scale) Text("Previous results and saved targets keep their original units. Old-unit loads will not fill new entries.", style = MaterialTheme.typography.bodySmall)
                CompactInput(area, { area = it }, "Floor / area (optional)", Modifier.fillMaxWidth().testTag("equipment_area"))
                CompactInput(notes, { notes = it }, "Notes (optional)", Modifier.fillMaxWidth().testTag("equipment_notes"))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { Button(onClick = { if (onSave(EquipmentFields(name, exercise, notes, area, scale, additional,
            initial.bodyArea.takeIf { exercise == initial.exerciseName }.orEmpty(), initial.category.takeIf { exercise == initial.exerciseName }.orEmpty()))) onClose() }, modifier = Modifier.testTag("save_equipment")) { Text(saveLabel) } },
        dismissButton = { OutlinedButton(onClick = onCancel) { Text("Cancel") } },
    )
}

@Composable internal fun SupportedExerciseChoices(suggestions: List<PhotoExerciseSuggestion>, selected: List<PhotoExerciseSuggestion>,
    onChange: (List<PhotoExerciseSuggestion>) -> Unit) {
    if (suggestions.isEmpty()) return
    Text("Additional supported exercises", style = MaterialTheme.typography.titleSmall)
    Text("Check only movements this equipment supports with the required attachments and setup. Unchecked suggestions stay out of its confirmed exercise list.", style = MaterialTheme.typography.bodySmall)
    suggestions.forEach { suggestion ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = suggestion in selected, onCheckedChange = { checked ->
                onChange(if (checked) selected + suggestion else selected - suggestion)
            }, modifier = Modifier.testTag("photo_exercise_${suggestion.exerciseName}"))
            Column(Modifier.weight(1f)) {
                Text(suggestion.exerciseName, style = MaterialTheme.typography.bodyMedium)
                if (suggestion.requirements.isNotBlank()) Text(suggestion.requirements, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable internal fun ResistanceButtons(selected: LoadScale, enabled: Boolean = true, onSelect: (LoadScale) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LoadScale.entries.forEach { scale ->
            FilterChip(selected = scale == selected, onClick = { onSelect(scale) }, enabled = enabled,
                label = { Text(when (scale) { LoadScale.LB -> "lb"; LoadScale.KG -> "kg"; LoadScale.LEVEL -> "Level" }) },
                modifier = Modifier.weight(1f).testTag("scale_${scale.name.lowercase()}"))
        }
    }
}

@Composable internal fun EquipmentNameRow(name: String, onOpen: () -> Unit) {
    TextButton(onClick = onOpen, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("equipment_row")) {
        Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth())
    }
}
