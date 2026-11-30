package com.petegym.companion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.petegym.companion.GymController
import com.petegym.companion.core.*

@Composable internal fun PhotoMatchComparisonDialog(c: GymController, candidateId: String,
    onReviewPhoto: (String) -> Unit, onClose: () -> Unit) {
    val candidate = c.state.candidates.find { it.id == candidateId && it.state == CandidateState.PENDING } ?: return
    val suggestion = candidate.possibleMatch ?: return
    val match = PhotoMatching.resolve(c.state, candidate.gymId, suggestion)
    var movements by remember(candidateId) { mutableStateOf<List<PhotoExerciseSuggestion>>(emptyList()) }
    var enlarged by remember(candidateId) { mutableStateOf<Int?>(null) }
    val ready = c.writable && c.pending == 0 && !c.importing
    val yellow = Color(0xFFFFD54F)
    AlertDialog(onDismissRequest = onClose, modifier = Modifier.testTag("photo_match_comparison"), title = { Text("Compare equipment") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("1. New proposal: ${candidate.name.ifBlank { "Unclear equipment" }}")
            OriginalPhoto(c, candidate.photoId, listOf(candidate.box), maxPreviewHeight = 180.dp, boxLabels = listOf("1"), outlineColor = yellow)
            TextButton(onClick = { enlarged = 1 }) { Text("Enlarge new view") }
            if (match != null) {
                Text("2. Saved view: ${match.name.ifBlank { "Earlier proposal" }}")
                OriginalPhoto(c, match.photo.id, listOf(match.box), maxPreviewHeight = 180.dp, boxLabels = listOf("2"), outlineColor = yellow)
                TextButton(onClick = { enlarged = 2 }) { Text("Enlarge saved view") }
                if (match.photo.area.isNotBlank()) Text("Saved area: ${match.photo.area}")
                Text(suggestion.reason)
                if (match.equipment != null) {
                    Text("Confirm only if both views show the same physical equipment. Its name, units and training history stay with the recorded machine.")
                    SupportedExerciseChoices((listOfNotNull(candidate.exerciseName.takeIf { it.isNotBlank() }?.let { PhotoExerciseSuggestion(it) }) + candidate.additionalExercises)
                        .distinctBy { it.exerciseName.lowercase() }, movements) { movements = it }
                } else Text("The earlier view is still an unconfirmed proposal. Review it first, then return here to link this view. No machine has been added by this match suggestion.")
            } else Text("This match is no longer available. Close and choose recorded equipment manually, or confirm a different machine.")
            c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } }, confirmButton = {
            if (match?.equipment != null) TextButton(onClick = {
                if (c.change { PhotoDomain.confirmSuggestedMatch(it, candidateId, movements) }) onClose()
            }, enabled = ready, modifier = Modifier.testTag("confirm_suggested_photo_match")) { Text("Same equipment — link view") }
            else if (match?.pendingCandidate != null) TextButton(onClick = {
                onClose(); onReviewPhoto(match.photo.id)
            }, modifier = Modifier.testTag("review_match_source")) { Text("Review earlier proposal") }
        }, dismissButton = { TextButton(onClick = onClose) { Text("Close") } })
    enlarged?.let { which ->
        val photoId = if (which == 1) candidate.photoId else match?.photo?.id
        val box = if (which == 1) candidate.box else match?.box
        if (photoId != null && box != null) EnlargedPhotoDialog(onClose = { enlarged = null }, title = if (which == 1) "New equipment view" else "Saved equipment view") { modifier ->
            OriginalPhoto(c, photoId, listOf(box), modifier = modifier, fitToViewport = true, boxLabels = listOf(which.toString()), outlineColor = yellow)
        }
    }
}
