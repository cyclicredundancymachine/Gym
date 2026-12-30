package com.petegym.companion.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.GymController
import com.petegym.companion.core.*

@Composable internal fun DurationEditor(c: GymController, item: SessionItem, row: SetRow, index: Int, ready: Boolean, idle: Boolean) {
    var value by remember(row.id, c.generation) { mutableStateOf(row.durationSeconds?.let(EllipticalLogging::format).orEmpty()) }
    var error by remember(row.id, c.generation) { mutableStateOf<String?>(null) }
    val checked = row.completedAt != null
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value, onValueChange = { entered ->
            value = entered
            val parsed = runCatching { EllipticalLogging.parse(entered) }
            error = parsed.exceptionOrNull()?.message
            if (parsed.isSuccess) c.change { GymDomain.updateDuration(it, item.id, row.id, parsed.getOrNull()) }
        }, label = { Text(if (item.sets.size == 1) "Time (min:sec)" else "Time ${index + 1} (min:sec)") },
            placeholder = { Text("45:40") }, enabled = ready && !checked, singleLine = true,
            isError = error != null, supportingText = error?.let { message -> { Text(message) } },
            modifier = Modifier.weight(1f).testTag("duration_${row.id}"))
        Checkbox(checked, onCheckedChange = { complete ->
            if (complete) {
                val parsed = runCatching { EllipticalLogging.parse(value) ?: throw IllegalArgumentException("Enter a duration first.") }
                error = parsed.exceptionOrNull()?.message
                if (parsed.isFailure) return@Checkbox
                if (!c.change { GymDomain.updateDuration(it, item.id, row.id, parsed.getOrThrow()) }) return@Checkbox
            }
            c.checkWorkoutSet(item.id, row.id, complete)
        }, enabled = ready, modifier = Modifier.testTag("duration_complete_${row.id}"))
        if (item.sets.size > 1) TextButton(onClick = { c.change { GymDomain.removeSet(it, item.id, row.id) } }, enabled = idle && !checked) { Text("Remove") }
    }
}

@Composable internal fun EllipticalActions(c: GymController, item: SessionItem, enabled: Boolean) {
    var previous by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) c.analyzeEllipticalScreenshot(uri)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(onClick = { previous = true }, modifier = Modifier.testTag("elliptical_previous")) { Text("Previous") }
        TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            enabled = enabled && !c.aiBusy && c.ellipticalReview == null, modifier = Modifier.testTag("elliptical_upload")) {
            Text(if (c.ellipticalBusy) "Reading screenshot…" else "Upload result screenshot")
        }
    }
    if (!c.ellipticalBusy && c.ellipticalMessage == null) Text("Read with your ChatGPT model; review before saving.", style = MaterialTheme.typography.bodySmall)
    if (c.ellipticalBusy) TextButton(onClick = c::dismissEllipticalReview) { Text("Cancel screenshot analysis") }
    c.ellipticalMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    if (previous) AlertDialog(onDismissRequest = { previous = false }, title = { Text("Previous elliptical") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val history = GymDomain.previous(c.state, item.equipmentId, item.exerciseId).filter { it.durationSeconds != null }
            Text("This machine", style = MaterialTheme.typography.titleSmall)
            Text(if (history.isEmpty()) "No completed time entries yet." else "${history.joinToString { EllipticalLogging.format(checkNotNull(it.durationSeconds)) }} · ${dateLabel(history.first().completedAt)}")
            HorizontalDivider()
            Text("Latest confirmed screenshot · any elliptical", style = MaterialTheme.typography.titleSmall)
            val result = EllipticalResults.latest(c.state)
            if (result == null) Text("No result screenshot saved yet.") else {
                val r = result.reading
                Text(if (r.workoutDate.isNotBlank()) "Workout: ${r.workoutDate}" else "Workout date not specified${r.displayedDate.takeIf(String::isNotBlank)?.let { " (image says $it)" }.orEmpty()}")
                Text("Confirmed ${dateLabel(result.savedAt)}", style = MaterialTheme.typography.bodySmall)
                if (r.device.isNotBlank()) Text(r.device)
                EllipticalResults.fields.forEach { (key, label) -> r.values[key]?.takeIf(String::isNotBlank)?.let { value ->
                    Text("$label: $value")
                } }
            }
        }
    }, confirmButton = { TextButton(onClick = { previous = false }) { Text("Close") } })
}

@Composable internal fun EllipticalScreenshotReview(c: GymController) {
    c.ellipticalReview?.let { result ->
        var workoutDate by remember(result.id) { mutableStateOf(result.reading.workoutDate) }
        var device by remember(result.id) { mutableStateOf(result.reading.device) }
        var displayedDate by remember(result.id) { mutableStateOf(result.reading.displayedDate) }
        var values by remember(result.id) { mutableStateOf(result.reading.values) }
        var validation by remember(result.id) { mutableStateOf<String?>(null) }
        AlertDialog(onDismissRequest = c::dismissEllipticalReview, title = { Text("Review elliptical result") }, text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Correct the captured fields before saving. This reference appears on any elliptical; it does not complete today's workout. The image is not retained.", style = MaterialTheme.typography.bodySmall)
                CompactInput(workoutDate, { workoutDate = it }, "Workout date (YYYY-MM-DD, optional)", Modifier.fillMaxWidth())
                CompactInput(displayedDate, { displayedDate = it }, "Date text in screenshot", Modifier.fillMaxWidth())
                CompactInput(device, { device = it }, "Source device / app", Modifier.fillMaxWidth())
                EllipticalResults.fields.forEach { (key, label) ->
                    CompactInput(values[key].orEmpty(), { values = values + (key to it) }, label, Modifier.fillMaxWidth().testTag("screenshot_$key"))
                }
                (validation ?: c.ellipticalMessage)?.let { Text(it, color = if (validation != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }, confirmButton = { TextButton(onClick = {
            val reading = result.reading.copy(workoutDate = workoutDate.trim(), displayedDate = displayedDate.trim(), device = device.trim(), values = values.mapValues { it.value.trim() })
            validation = runCatching { EllipticalResults.validateReading(reading) }.exceptionOrNull()?.message
            if (validation == null) c.saveEllipticalReview(reading)
        }, enabled = c.writable && !c.loading && !c.importing, modifier = Modifier.testTag("confirm_elliptical_result")) { Text("Save result") } },
            dismissButton = { TextButton(onClick = c::dismissEllipticalReview) { Text("Cancel") } })
    }
}
