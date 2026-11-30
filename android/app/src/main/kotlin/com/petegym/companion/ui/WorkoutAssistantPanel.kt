package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.GymController
import com.petegym.companion.core.WorkoutProposal
import com.petegym.companion.core.RecentAiRequests
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

@Composable internal fun WorkoutAssistantPanel(c: GymController, request: String, onRequestChange: (String) -> Unit, onApplied: () -> Unit) {
    var historyOpen by remember { mutableStateOf(false) }
    var historyNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(historyOpen) {
        if (historyOpen) {
            c.refreshRequestHistory()
            while (true) { historyNow = System.currentTimeMillis(); delay(1000) }
        }
    }
    Text("Workout assistant", style = MaterialTheme.typography.headlineSmall)
    if (!c.auth.planEnabled || c.modelId == null) Text("Connect ChatGPT and choose an account model in Settings. Each Send uses your connected plan allowance.")
    val duringWorkout = c.state.draft != null
    if (duringWorkout) {
        Text("Ask about this gym or your exercises. Your workout stays unchanged.", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = onApplied, modifier = Modifier.testTag("return_to_workout")) { Text("Return to workout") }
    }
    Text("Uses this gym's confirmed equipment, completed history, available time and daily notes. Replies are kept for this conversation only.", style = MaterialTheme.typography.bodySmall)
    c.planningTurns.forEach { turn ->
        Text("You: ${turn.request}", style = MaterialTheme.typography.titleSmall)
        val reply = runCatching { Json.decodeFromString<WorkoutProposal>(turn.reply) }.getOrNull()
        Text(reply?.message ?: "Reply unavailable")
    }
    OutlinedTextField(request, { if (it.length <= 4000) onRequestChange(it) }, label = { Text(if (duringWorkout) "Ask about this gym" else "Ask or revise your workout") },
        placeholder = { if (duringWorkout) Text("Which machines here support squats without barbells or dumbbells?") },
        modifier = Modifier.fillMaxWidth().testTag("assistant_request"))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { c.requestWorkout(request) }, enabled = request.isNotBlank() && !c.aiBusy && c.writable && c.auth.planEnabled && c.modelId != null) { Text("Send") }
        if (c.aiBusy) TextButton(onClick = c::cancelAiRequest) { Text("Cancel request") }
        TextButton(onClick = {
            if (c.planningTurns.isEmpty()) onRequestChange("")
            c.clearPlanningConversation()
        }, enabled = !c.aiBusy) { Text("Clear conversation") }
    }
    TextButton(onClick = { c.refreshRequestHistory(); historyNow = System.currentTimeMillis(); historyOpen = true }, modifier = Modifier.testTag("request_history")) { Text("Request history") }
    if (historyOpen) AlertDialog(onDismissRequest = { historyOpen = false }, title = { Text("Requests · last 24 hours") },
        text = { Column {
            Text("Select a request to copy it into the editor. Nothing is sent until you tap Send; the current gym and conversation still apply.", style = MaterialTheme.typography.bodySmall)
            c.requestHistoryWarning?.let { Text(it,color = MaterialTheme.colorScheme.error) }
            val recent = RecentAiRequests.current(c.recentAiRequests,historyNow)
            if (recent.isEmpty() && c.requestHistoryWarning == null) Text("No requests in the last 24 hours.")
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(recent,key = { it.id }) { entry ->
                    OutlinedButton(onClick = { onRequestChange(entry.text); historyOpen = false },modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(java.time.Instant.ofEpochMilli(entry.createdAt).atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("EEE HH:mm"))+" · "+entry.gymName,style = MaterialTheme.typography.labelSmall)
                            Text(entry.text,maxLines = 3,overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } },confirmButton = { TextButton(onClick = { historyOpen = false }) { Text("Close") } })
    c.aiMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    c.planningError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    c.workoutProposal?.takeIf { !duringWorkout && it.items.isNotEmpty() }?.let { proposal ->
        HorizontalDivider()
        Text(proposal.name, style = MaterialTheme.typography.titleLarge)
        Text("About ${proposal.estimatedMinutes} minutes, including rests. Review targets; loads use exact-machine history when available.")
        proposal.items.forEach { item ->
            Text("${com.petegym.companion.core.WorkoutPlanning.movementName(item,c.state)} · ${c.state.equipment.find { it.id == item.equipmentId }?.name ?: "Equipment no longer available"}: ${item.sets} sets × ${item.reps} reps")
        }
        Button(onClick = { if (c.applyWorkoutProposal(false)) onApplied() }, enabled = !c.aiBusy && c.pending == 0 && c.writable && c.state.draft == null) { Text("Use for today") }
        OutlinedButton(onClick = { if (c.applyWorkoutProposal(true)) onApplied() }, enabled = !c.aiBusy && c.pending == 0 && c.writable && c.state.draft == null) { Text("Save as new routine and start") }
    }
}
