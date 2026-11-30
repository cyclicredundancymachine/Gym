package com.petegym.companion.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.Alignment
import com.petegym.companion.GymController
import com.petegym.companion.core.*

@Composable internal fun ChatGptPanel(c: GymController) {
    val context = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    Text("Assistant account", style = MaterialTheme.typography.titleMedium)
    Text(c.auth.label)
    if (!c.auth.connected) Button(onClick = { c.connect { uri -> context.startActivity(Intent(Intent.ACTION_VIEW, uri)) } }, enabled = !c.aiBusy) { Text("Continue with ChatGPT") }
    else {
        TextButton(onClick = { c.disconnect() }, enabled = !c.aiBusy) { Text("Sign out") }
        if (c.auth.planEnabled) {
            TextButton(onClick = { c.refreshModels() }, enabled = !c.aiBusy) { Text("Load account models") }
            Box {
                OutlinedButton(onClick = { menu = true }, enabled = !c.aiBusy && c.models.isNotEmpty()) {
                    Text(c.models.find { it.id == c.modelId }?.name ?: "Choose image-analysis model")
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    c.models.forEach { m -> DropdownMenuItem(text = { Text(m.name) }, onClick = { c.selectModel(m.id); menu = false }) }
                }
            }
        }
    }
    c.aiMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("chatgpt_account_message")) }
    TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/settings/usage"))) }) { Text("Manage ChatGPT usage") }
    if (c.aiBusy) TextButton(onClick = { c.cancelAiRequest() }) { Text("Cancel current request") }
}

@Composable internal fun GallerySection(c: GymController, onImport: () -> Unit, onOpen: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Equipment photos", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        CompactAction("Import from gallery", enabled = c.writable && c.pending == 0 && !c.importing && !c.loading, onClick = onImport)
    }
    if (c.importing) Text("Importing and verifying originals…")
    c.photoDeletionMessage?.let { Text(it,style = MaterialTheme.typography.bodySmall) }
    if (c.photoDeletionMessage?.contains("Retry cleanup") == true) TextButton(onClick = c::retryPhotoCleanup) { Text("Retry photo cleanup") }
    c.photoAnalysisMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    if (c.photoAnalysisJobs.any { it.phase in setOf(AnalysisPhase.READY, AnalysisPhase.SAVING) || (it.phase == AnalysisPhase.QUEUED && (!it.automatic || c.automaticPhotoAnalysis)) }) TextButton(onClick = c::resumePhotoAnalysis) { Text("Resume queued analysis") }
    val proposed = PhotoAnalysisQueue.pending(c.state)
    if (proposed.isNotEmpty()) {
        Text("Proposed machines (${proposed.size})", style = MaterialTheme.typography.titleMedium)
        proposed.forEach { candidate ->
            Row(Modifier.fillMaxWidth().padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(candidate.name.ifBlank { "Unclear machine" }, modifier = Modifier.weight(1f))
                TextButton(onClick = { onOpen(candidate.photoId) }) { Text("Review") }
            }
        }
    }
    Column(Modifier.fillMaxWidth().padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        PhotoImportList(c.state, onOpen)
    }
}

@Composable internal fun PhotoAnalysisSettings(c: GymController) {
    Text("Photo analysis", style = MaterialTheme.typography.titleMedium)
    Row {
        FilterChip(selected = !c.automaticPhotoAnalysis, onClick = { c.chooseAutomaticPhotoAnalysis(false) }, label = { Text("Manual") }, modifier = Modifier.testTag("analysis_manual"))
        Spacer(Modifier.width(8.dp))
        FilterChip(selected = c.automaticPhotoAnalysis, onClick = { c.chooseAutomaticPhotoAnalysis(true) }, label = { Text("Automatic") }, modifier = Modifier.testTag("analysis_automatic"))
    }
    Text(if (c.automaticPhotoAnalysis) "New imports are sent to your selected ChatGPT model using your plan allowance. You confirm proposed machines." else "Choose Analyze for each imported photo.", style = MaterialTheme.typography.bodySmall)
    Text("Analysis may also send up to 36 saved equipment views from this gym to suggest matches across photos. You compare and confirm every link.", style = MaterialTheme.typography.bodySmall)
}

@Composable internal fun PhotoImportList(state: GymState, onOpen: (String) -> Unit) {
    var showSaved by remember(state.selectedGymId) { mutableStateOf(false) }
    val photos = state.photos.filter { it.gymId == state.selectedGymId }
    val candidates = state.candidates.groupBy { it.photoId }
    fun reviewed(photo: PhotoAsset): Boolean {
        val items = candidates[photo.id].orEmpty()
        return items.isNotEmpty() && items.none { it.state == CandidateState.PENDING }
    }
    photos.forEachIndexed { index, photo ->
        if (!reviewed(photo)) PhotoImportRow(photo, index + 1,
            candidates[photo.id].orEmpty().count { it.state == CandidateState.PENDING }, onOpen)
    }
    val savedCount = photos.count(::reviewed)
    if (savedCount > 0) TextButton(onClick = { showSaved = !showSaved }, modifier = Modifier.testTag("saved_originals_toggle")) {
        Text(if (showSaved) "Hide saved originals" else "Saved originals ($savedCount)")
    }
    if (showSaved) photos.forEachIndexed { index, photo ->
        if (reviewed(photo)) PhotoImportRow(photo, index + 1, 0, onOpen)
    }
}

@Composable private fun PhotoImportRow(photo: PhotoAsset, number: Int, pending: Int, onOpen: (String) -> Unit) {
    OutlinedButton(onClick = { onOpen(photo.id) }, modifier = Modifier.fillMaxWidth().testTag("photo_import_${photo.id}")) {
        Text("Import $number${if (photo.sample) " · Sample" else ""}${if (photo.area.isBlank()) "" else " · ${photo.area}"}${if (pending == 0) "" else " · $pending pending"}")
    }
}

@Composable internal fun GalleryImportDialog(onClose: () -> Unit, onChoose: (String, Boolean) -> Unit) {
    var area by remember { mutableStateOf("") }
    var sample by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onClose, title = { Text("Import gym photos") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Choose photos up to your gallery picker's selection limit. Photos are imported one at a time and saved on this phone.")
            OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Floor / area (optional)") })
            Row { Checkbox(checked = sample, onCheckedChange = { sample = it }); Text("Sample / test photos", modifier = Modifier.padding(top = 12.dp)) }
            Text(if (sample) "Samples use a separate Photo import test gym, keeping them out of your real gym inventory." else "These photos will belong to your currently selected gym.", style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { TextButton(onClick = { onChoose(area, sample) }) { Text("Choose gallery photos") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } })
}

@Composable internal fun PhotoReviewDialog(c: GymController, photoId: String, onReviewPhoto: (String) -> Unit = {}, onClose: () -> Unit) {
    val photo = c.state.photos.find { it.id == photoId } ?: return
    var selected by remember(photoId) { mutableStateOf<String?>(null) }
    var editing by remember(photoId) { mutableStateOf<PhotoCandidate?>(null) }
    var link by remember(photoId) { mutableStateOf<PhotoCandidate?>(null) }
    var comparing by remember(photoId) { mutableStateOf<String?>(null) }
    var linkExercises by remember(link?.id) { mutableStateOf<List<PhotoExerciseSuggestion>>(emptyList()) }
    var expandedPhoto by remember(photoId) { mutableStateOf(false) }
    var deleting by remember(photoId) { mutableStateOf(false) }
    val allCandidates = c.state.candidates.filter { it.photoId == photoId }
    val candidates = allCandidates.filter { it.state == CandidateState.PENDING }
    val active = candidates.find { it.id == selected } ?: candidates.firstOrNull()
    fun number(candidate: PhotoCandidate) = allCandidates.indexOfFirst { it.id == candidate.id } + 1
    val reviewBoxes = active?.let { listOf(it.box) }.orEmpty()
    val reviewLabels = active?.let { listOf(number(it).toString()) }.orEmpty()
    val ready = c.writable && c.pending == 0 && !c.importing
    val job = c.photoAnalysisJobs.find { it.photoId == photoId }
    AlertDialog(onDismissRequest = onClose, title = { Text(if (photo.sample) "Review sample photo" else "Review equipment") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (candidates.isEmpty()) {
                if (!c.auth.planEnabled || c.modelId == null) Text("Connect ChatGPT and choose a model in Settings to analyze.")
                Text("Uses your ChatGPT plan and up to 36 saved views. Confirm suggested links.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = { c.analyzePhoto(photo.id) }, enabled = ready && c.auth.planEnabled && c.modelId != null && candidates.isEmpty() && (job == null || job.phase in setOf(AnalysisPhase.INTERRUPTED, AnalysisPhase.COMPLETE) || (job.phase == AnalysisPhase.QUEUED && job.automatic && !c.automaticPhotoAnalysis))) {
                    Text(if (allCandidates.isNotEmpty()) "Analyze again" else if (job?.phase in setOf(AnalysisPhase.INTERRUPTED, AnalysisPhase.COMPLETE)) "Retry analysis" else "Analyze this photo")
                }
                if (allCandidates.isNotEmpty()) Text("Saved equipment is kept. Link repeat sightings to existing equipment.", style = MaterialTheme.typography.bodySmall)
                c.aiMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
            job?.takeIf { it.phase != AnalysisPhase.COMPLETE }?.let { Text(when(it.phase) { AnalysisPhase.QUEUED -> "Queued"; AnalysisPhase.RUNNING -> "Analyzing…"; AnalysisPhase.READY, AnalysisPhase.SAVING -> "Saving proposals…"; AnalysisPhase.COMPLETE -> ""; AnalysisPhase.INTERRUPTED -> it.message }, style = MaterialTheme.typography.bodySmall) }
            c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (job?.phase == AnalysisPhase.COMPLETE && allCandidates.isEmpty()) Text("No proposed machines found. Try a clearer photo or retry analysis.")
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                OriginalPhoto(c, photo.id, reviewBoxes,
                    maxPreviewHeight = 180.dp, boxLabels = reviewLabels, outlineColor = Color(0xFFFFD54F))
            }
            active?.let { Text("Highlighted: ${number(it)}. ${it.name.ifBlank { "Unclear equipment" }}", style = MaterialTheme.typography.titleSmall) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PhotoReviewAction("Enlarge photo", modifier = Modifier.testTag("enlarge_photo")) { expandedPhoto = true }
                PhotoReviewAction("Delete photo", enabled = c.canDeletePhoto, modifier = Modifier.testTag("delete_photo"), color = MaterialTheme.colorScheme.error) { deleting = true }
            }
            if (photo.area.isNotBlank()) Text("Area: ${photo.area}")
            if (candidates.isEmpty() && allCandidates.isNotEmpty()) Text("Review complete. Confirmed equipment is in your gym.", modifier = Modifier.testTag("photo_review_complete"))
            candidates.forEach { candidate ->
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${number(candidate)}. ${candidate.name.ifBlank { "Unclear equipment" }}", style = MaterialTheme.typography.titleSmall)
                    PhotoReviewAction("Show in photo") { selected = candidate.id; expandedPhoto = true }
                    if (candidate.question.isNotBlank()) Text(candidate.question)
                    if (candidate.exerciseName.isNotBlank()) Text("Suggested: ${candidate.exerciseName}")
                    if (candidate.additionalExercises.isNotEmpty()) Text("Other possible exercises: ${candidate.additionalExercises.joinToString { it.exerciseName }}", style = MaterialTheme.typography.bodySmall)
                    val possibleMatch = candidate.possibleMatch?.let { PhotoMatching.resolve(c.state, candidate.gymId, it) }
                    if (possibleMatch != null) {
                        Text("Possible match: ${possibleMatch.name.ifBlank { "Earlier proposal" }}", style = MaterialTheme.typography.titleSmall)
                        Text(candidate.possibleMatch!!.reason, style = MaterialTheme.typography.bodySmall)
                        PhotoReviewAction("Compare possible match", modifier = Modifier.testTag("compare_photo_match_${candidate.id}")) { selected = candidate.id; comparing = candidate.id }
                    } else if (candidate.possibleMatch != null) Text("Earlier match unavailable. Choose equipment manually.", style = MaterialTheme.typography.bodySmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PhotoReviewAction(if (possibleMatch != null) "Confirm as different" else "Confirm / edit", enabled = ready) { selected = candidate.id; editing = candidate }
                        if (c.state.equipment.any { it.gymId == photo.gymId && !it.archived }) PhotoReviewAction("Link existing…", enabled = ready) { link = candidate }
                        PhotoReviewAction("Ignore", enabled = ready) { c.change { PhotoDomain.ignore(it, candidate.id) } }
                    }
                } }
            }
        } }, confirmButton = { TextButton(onClick = onClose) { Text(if (candidates.isNotEmpty()) "Review later" else "Close") } })
    if (deleting) AlertDialog(onDismissRequest = { deleting = false },title = { Text("Delete this photo?") },text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Remove this photo, its proposals and location-photo links? Confirmed equipment and workout history are kept. The Gallery original and existing desktop/report copies are not deleted.")
            c.error?.let { Text(it,color = MaterialTheme.colorScheme.error) }
        }
    },confirmButton = { TextButton(onClick = { if (c.deletePhoto(photoId)) deleting = false },enabled = c.canDeletePhoto,modifier = Modifier.testTag("confirm_delete_photo")) { Text("Delete photo") } },dismissButton = { TextButton(onClick = { deleting = false }) { Text("Cancel") } })
    if (expandedPhoto) EnlargedPhotoDialog(onClose = { expandedPhoto = false }, title = active?.let { "${number(it)}. ${it.name.ifBlank { "Unclear equipment" }}" } ?: "Photo") { modifier ->
        OriginalPhoto(c, photo.id, reviewBoxes,
            modifier = modifier, fitToViewport = true, boxLabels = reviewLabels, outlineColor = Color(0xFFFFD54F))
    }
    editing?.let { candidate -> EquipmentEditor(
        initial = EquipmentFields(candidate.name, candidate.exerciseName, area = photo.area), editing = false, error = c.error,
        exerciseSuggestions = candidate.additionalExercises,
        onSave = { value -> c.change { state ->
            val confirmed = PhotoDomain.confirm(state, candidate.id, value.name, value.exerciseName, value.scale, additionalExercises = value.additionalExercises)
            val machineId = confirmed.candidates.first { it.id == candidate.id }.equipmentId!!
            val setupNotes = confirmed.equipment.first { it.id == machineId }.notes
            GymDomain.updateEquipment(confirmed, machineId, value.name, listOf(value.notes, setupNotes).filter { it.isNotBlank() }.joinToString("\n"), value.area, value.scale)
        } }, onClose = { editing = null }) }
    link?.let { candidate -> AlertDialog(onDismissRequest = { link = null }, title = { Text("Match physical equipment") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Choose only if this is the same physical item. This links the photo and preserves the existing equipment's name, units and history.")
            SupportedExerciseChoices((listOfNotNull(candidate.exerciseName.takeIf { it.isNotBlank() }?.let { PhotoExerciseSuggestion(it) }) + candidate.additionalExercises).distinctBy { it.exerciseName.lowercase() }, linkExercises) { linkExercises = it }
            c.state.equipment.filter { it.gymId == photo.gymId && !it.archived }.forEach { machine ->
                TextButton(onClick = {
                    val movement = c.state.exercises.first { it.id == machine.exerciseId }
                    if (c.change { PhotoDomain.confirm(it, candidate.id, machine.name, movement.name, machine.scale, machine.id, linkExercises) }) link = null
                }, enabled = ready) { Text(machine.name) }
            }
            c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } }, confirmButton = { TextButton(onClick = { link = null }) { Text("Cancel") } }) }
    comparing?.let { candidateId -> PhotoMatchComparisonDialog(c, candidateId, onReviewPhoto) { comparing = null } }
}

@Composable private fun PhotoReviewAction(label: String, modifier: Modifier = Modifier, enabled: Boolean = true,
    color: Color? = null, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = color ?: MaterialTheme.colorScheme.primary)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable internal fun MachinePhotoDialog(c: GymController, region: MachinePhotoRegion, onClose: () -> Unit) {
    var crop by remember(region.id) { mutableStateOf(false) }
    AlertDialog(onDismissRequest = onClose, title = { Text("Find equipment") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OriginalPhoto(c, region.photoId, listOf(region.box), crop)
            Row { FilterChip(selected = !crop, onClick = { crop = false }, label = { Text("Surroundings") })
                Spacer(Modifier.width(8.dp)); FilterChip(selected = crop, onClick = { crop = true }, label = { Text("Close-up") }) }
            Text("This is the saved original photo. The outline and close-up are derived views.", style = MaterialTheme.typography.bodySmall)
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text("Back") } })
}

@Composable internal fun OriginalPhoto(c: GymController, id: String, boxes: List<PhotoBox>, crop: Boolean = false,
                                    maxPreviewHeight: Dp? = null, modifier: Modifier = Modifier, fitToViewport: Boolean = false,
                                    boxLabels: List<String> = emptyList(), outlineColor: Color = Color.Red) {
    var bitmap by remember(id, c.generation) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(id, c.generation) { mutableStateOf(false) }
    DisposableEffect(id, c.generation) {
        var active = true
        c.photoBitmap(id) { value -> if (active) { bitmap = value; failed = value == null } }
        onDispose { active = false }
    }
    val original = bitmap
    if (original == null) { Text(if (failed) "Photo unavailable. Original records were preserved." else "Loading saved original…"); return }
    val box = boxes.firstOrNull()
    val display = remember(original, crop, box) {
        if (!crop || box == null) original else {
            val x = (box.x * original.width).toInt().coerceIn(0, original.width - 1)
            val y = (box.y * original.height).toInt().coerceIn(0, original.height - 1)
            val w = (box.width * original.width).toInt().coerceIn(1, original.width - x)
            val h = (box.height * original.height).toInt().coerceIn(1, original.height - y)
            Bitmap.createBitmap(original, x, y, w, h)
        }
    }
    val ratio = display.width.toFloat() / display.height
    val previewSize = maxPreviewHeight?.let { Modifier.widthIn(max = it * ratio) } ?: Modifier
    Image(bitmap = display.asImageBitmap(), contentDescription = if (crop) "Close-up of saved equipment region" else "Saved gym photo with proposed equipment regions",
        contentScale = ContentScale.Fit, modifier = modifier.then(if (fitToViewport) Modifier.fillMaxSize() else previewSize.fillMaxWidth().aspectRatio(ratio))
            .testTag("original_photo").drawWithContent { drawContent(); if (!crop) boxes.forEachIndexed { index, b ->
                val fittedScale = minOf(size.width / display.width, size.height / display.height)
                val width = display.width * fittedScale; val height = display.height * fittedScale
                val left = (size.width - width) / 2; val top = (size.height - height) / 2
                val origin = Offset(left + b.x * width, top + b.y * height)
                drawRect(outlineColor, origin, Size(b.width * width, b.height * height), style = Stroke(3.dp.toPx()))
                boxLabels.getOrNull(index)?.let { label ->
                    val badge = 24.dp.toPx().coerceAtMost(minOf(width,height))
                    val badgeOrigin = Offset(origin.x.coerceIn(left,left+width-badge),origin.y.coerceIn(top,top+height-badge))
                    drawRect(outlineColor,badgeOrigin,Size(badge,badge))
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        color = android.graphics.Color.BLACK; textSize = badge * .65f; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
                    }
                    drawContext.canvas.nativeCanvas.drawText(label,badgeOrigin.x+badge/2,badgeOrigin.y+badge/2-(paint.ascent()+paint.descent())/2,paint)
                }
            } })
}
