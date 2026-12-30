package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.petegym.companion.GymController
import com.petegym.companion.core.*
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay
import android.Manifest
import android.os.Build
import android.app.NotificationManager
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.petegym.companion.rest.RestTimerService
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.Alignment
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role

@Composable internal fun SetEditor(c: GymController, item: SessionItem, row: SetRow, index: Int, ready: Boolean, idle: Boolean, previous: CompletedEntry?) {
    var load by remember(row.id, c.generation) { mutableStateOf(TextFieldValue(row.load)) }
    var reps by remember(row.id, c.generation) { mutableStateOf(TextFieldValue(row.reps)) }
    var loadError by remember(row.id, c.generation) { mutableStateOf<String?>(null) }
    var repsError by remember(row.id, c.generation) { mutableStateOf<String?>(null) }
    fun valuesReady(): Boolean {
        loadError = SetValueValidation.loadError(load.text.trim(), item.scale, required = true)
        repsError = SetValueValidation.repsError(reps.text.trim(), required = true)
        return loadError == null && repsError == null
    }
    val checked = row.completedAt != null
    var rowMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (valuesReady()) c.checkWorkoutSet(item.id, row.id, true)
    }
    Surface(color = if (checked) Color(0xFF153C29) else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(32.dp)) {
            TextButton(onClick = { rowMenu = true }, contentPadding = PaddingValues(0.dp), modifier = Modifier.width(32.dp)) { Text("${index + 1} ⋮", style = MaterialTheme.typography.labelMedium) }
            DropdownMenu(rowMenu, { rowMenu = false }) {
                DropdownMenuItem(text = { Text("Remove set ${index + 1}") }, enabled = idle && !checked,
                    onClick = { rowMenu = false; c.change { GymDomain.removeSet(it, item.id, row.id) } })
            }
        }
        Text(previous?.let { "${it.load} × ${it.reps}" } ?: "—", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        NumericSetCell(load, { v ->
            if (v.text == load.text) { load = v; loadError = SetValueValidation.loadError(v.text.trim(), item.scale) }
            else {
                loadError = SetValueValidation.loadError(v.text.trim(), item.scale)
                if (loadError == null && c.change { GymDomain.updateSet(it, item.id, row.id, v.text, reps.text) }) load = v
            }
        },
            "${item.exerciseName} set ${index + 1} load in ${unit(item.scale)}", ready && !checked,
            KeyboardOptions(keyboardType = if (item.scale == LoadScale.LEVEL) KeyboardType.Number else KeyboardType.Decimal), Modifier.weight(1f),
            onEnter = { c.enterWorkoutRow(item.id, row.id) }, errorMessage = loadError)
        NumericSetCell(reps, { v ->
            if (v.text == reps.text) { reps = v; repsError = SetValueValidation.repsError(v.text.trim()) }
            else {
                repsError = SetValueValidation.repsError(v.text.trim())
                if (repsError == null && c.change { GymDomain.updateSet(it, item.id, row.id, load.text, v.text) }) reps = v
            }
        },
            "${item.exerciseName} set ${index + 1} repetitions", ready && !checked,
            KeyboardOptions(keyboardType = KeyboardType.Number), Modifier.weight(1f), onEnter = { c.enterWorkoutRow(item.id, row.id) }, errorMessage = repsError)
        Box(Modifier.size(48.dp).semantics {
            contentDescription = "${item.exerciseName}, ${item.equipmentName}, set ${index + 1} completed"
        }.toggleable(value = checked, enabled = ready, role = Role.Checkbox, onValueChange = { value ->
            if (value && !valuesReady()) return@toggleable
            if (value && Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            else c.checkWorkoutSet(item.id, row.id, value)
        }), contentAlignment = Alignment.Center) { Checkbox(checked = checked, enabled = ready, onCheckedChange = null) }
    }
    }
    c.state.rest?.takeIf { it.itemId == item.id && it.setId == row.id }?.let { RestControls(c, it) }
}
@Composable internal fun RestControls(c: GymController, rest: RestTimer) {
    val remaining = RestTimers.remaining(rest, c.restNow)
    OutlinedCard(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text("Rest ${RestTimerService.time(remaining)}", style = MaterialTheme.typography.titleLarge)
    Text("${if (rest.kind == RestKind.BETWEEN_SETS) "Between sets" else "Between exercises"} · ${rest.mode.name.lowercase()}", style = MaterialTheme.typography.bodySmall)
    if (rest.mode != RestMode.FINISHED) FlowRow(Modifier.fillMaxWidth()) {
        TextButton(onClick = { c.timerAction("minus", rest.id) }, modifier = Modifier.semantics { contentDescription = "Subtract 15 seconds from rest" }) { Text("−15s") }
        TextButton(onClick = { c.timerAction(if (rest.mode == RestMode.RUNNING) "pause" else "resume", rest.id) }, enabled = remaining > 0) { Text(if (rest.mode == RestMode.RUNNING) "Pause rest" else "Resume rest") }
        TextButton(onClick = { c.timerAction("plus", rest.id) }, modifier = Modifier.semantics { contentDescription = "Add 15 seconds to rest" }) { Text("+15s") }
        TextButton(onClick = { c.timerAction("skip", rest.id) }) { Text("Skip rest") }
    }
    c.timerMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
    }
}

@Composable internal fun TimerNotificationPermission(c: GymController) {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) }
    DisposableEffect(context) {
        val lifecycle = (context as? LifecycleOwner)?.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME)
                enabled = context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        }
        lifecycle?.addObserver(observer)
        onDispose { lifecycle?.removeObserver(observer) }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        enabled = context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    }
    Text(if (enabled) "Rest notifications enabled" else "Rest notifications disabled")
    if (!enabled && Build.VERSION.SDK_INT >= 33) TextButton(onClick = {
        RestTimerService.createChannels(context)
        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }) { Text("Enable rest notifications") }
    TextButton(onClick = {
        RestTimerService.createChannels(context)
        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
    }) { Text("Notification settings") }
    Text("Five-second warnings follow notification sound, volume and Do Not Disturb settings.", style = MaterialTheme.typography.bodySmall)
    c.timerMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    if ((context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
        Text("Timer sound tests use no workout records.", style = MaterialTheme.typography.bodySmall)
        FlowRow(Modifier.fillMaxWidth()) {
            for (seconds in listOf(10, 60, 120)) TextButton(onClick = {
                if (c.state.rest?.mode in setOf(RestMode.RUNNING, RestMode.PAUSED)) c.reportTimer("Skip the active rest before a sound test.")
                else try { context.startForegroundService(Intent(context, RestTimerService::class.java).putExtra("previewSeconds", seconds)) }
                catch (_: Exception) { c.reportTimer("Timer sound test could not start.") }
            }, enabled = enabled) { Text("Test ${seconds}s rest") }
        }
    }
}
@Composable internal fun Previous(s: GymState, equipmentId: String, exerciseId: String) {
    val previous = GymDomain.previous(s, equipmentId, exerciseId)
    Text(if (previous.isEmpty()) "Not used yet" else "Previous: ${previous.joinToString { result -> result.durationSeconds?.let(EllipticalLogging::format) ?: "${result.load} ${unit(result.scale)} × ${result.reps}" }} · ${dateLabel(previous.first().completedAt)}", style = MaterialTheme.typography.bodySmall)
}
@Composable internal fun WorkoutTime(start: String) {
    var seconds by remember(start) { mutableLongStateOf(0) }
    LaunchedEffect(start) { while (true) { seconds = Duration.between(Instant.parse(start), Instant.now()).seconds.coerceAtLeast(0); delay(1000) } }
    Text("${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}", style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.semantics { contentDescription = "Elapsed workout time, ${seconds / 60} minutes ${seconds % 60} seconds" })
}
internal fun unit(scale: LoadScale) = when (scale) { LoadScale.LB -> "lb"; LoadScale.KG -> "kg"; LoadScale.LEVEL -> "level" }
internal fun dateLabel(instant: String?) = LastUsedDateFormatter(Clock.systemUTC(), ZoneId.systemDefault()).format(instant?.let(Instant::parse)).text
