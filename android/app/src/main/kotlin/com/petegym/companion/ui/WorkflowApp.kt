package com.petegym.companion.ui

import android.content.Intent
import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontWeight
import com.petegym.companion.GymController
import com.petegym.companion.core.*
import java.time.Instant

private data class EntryForm(val title: String, val labels: List<String>, val initial: List<String> = emptyList(), val save: (List<String>) -> Boolean)

@Composable fun WorkflowApp(c: GymController) {
    val context = LocalContext.current
    val s = c.state
    var tab by rememberSaveable { mutableStateOf("Workout") }
    // Keep the unsent editor outside the conditional tab composition.
    var assistantRequest by rememberSaveable(s.selectedGymId) { mutableStateOf("") }
    LaunchedEffect(c.workoutNavigation) { if (c.workoutNavigation > 0) { tab = "Workout"; c.consumeWorkoutNavigation() } }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) c.refreshWorkoutNotifications() else c.reportWorkoutNotice("Enable notifications in Settings to see the active workout and hear reminders.")
    }
    LaunchedEffect(s.draft?.id) {
        if (c.workoutNotificationsAvailable && s.draft != null && Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    var settings by rememberSaveable { mutableStateOf(false) }
    val appVersion = remember(context) {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        @Suppress("DEPRECATION")
        val build = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        "Version ${info.versionName ?: "unknown"} (build $build)"
    }
    var dailyCondition by rememberSaveable { mutableStateOf(c.state.dailyCondition) }
    var help by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    LaunchedEffect(c.generation) { if (c.folderLabel != null) dailyCondition = c.state.dailyCondition }
    var showArchived by rememberSaveable { mutableStateOf(false) }
    var form by remember { mutableStateOf<EntryForm?>(null) }
    var picker by remember { mutableStateOf(false) }
    var removal by remember { mutableStateOf<String?>(null) }
    var discard by remember { mutableStateOf(false) }
    var finishChoice by remember(s.draft?.id) { mutableStateOf(false) }
    var switchFolder by remember { mutableStateOf(false) }
    var detailsId by rememberSaveable { mutableStateOf<String?>(null) }
    var removeMachineId by remember { mutableStateOf<String?>(null) }
    var showRemovedEquipment by remember(s.selectedGymId) { mutableStateOf(false) }
    var editEquipment by remember { mutableStateOf(false) }
    var equipmentCatalogue by remember { mutableStateOf(false) }
    var catalogueForWorkout by remember { mutableStateOf(false) }
    var pickerPermanent by remember(s.draft?.id) { mutableStateOf(false) }
    var catalogueInitial by remember { mutableStateOf(EquipmentFields()) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var unitsItemId by remember { mutableStateOf<String?>(null) }
    var correctItemId by remember { mutableStateOf<String?>(null) }
    var importDialog by remember { mutableStateOf(false) }
    var importArea by remember { mutableStateOf("") }
    var importSample by remember { mutableStateOf(false) }
    var reviewPhotoId by remember { mutableStateOf<String?>(null) }
    var machinePhoto by remember { mutableStateOf<MachinePhotoRegion?>(null) }
    var locateId by remember { mutableStateOf<String?>(null) }
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        if (uris.isNotEmpty()) c.importGallery(uris, importArea, importSample)
    }
    LaunchedEffect(c.generation) { detailsId = null; locateId = null; editEquipment = false }
    val ready = c.writable && !c.loading && !c.importing
    val idle = ready && c.pending == 0
    val gym = s.gyms.find { it.id == s.selectedGymId }
    val activeDraft = s.draft
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            c.open(uri)
        } catch (e: Exception) { c.report("Folder permission was not granted: ${e.message}") }
    }
    fun addGym() { form = EntryForm("Add new gym", listOf("Name", "Location / address", "Notes (optional)")) { v -> c.change { GymDomain.addGym(it, v[0], v[1], v[2]) } } }
    Scaffold(topBar = {
        Column(Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (tab == "Workout" && activeDraft != null) {
                    GymChooser(s, idle, Modifier.weight(1f), onSelect = c::selectGym, onAdd = ::addGym)
                    WorkoutTime(activeDraft.startedAt)
                    Button(onClick = { if (activeDraft.items.none { item -> item.sets.any { it.completedAt != null } }) discard = true else if (GymDomain.temporaryAdditions(s).isNotEmpty()) finishChoice = true else c.change { GymDomain.finish(it, Instant.now().toString()) } }, enabled = idle, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Finish", style = MaterialTheme.typography.labelMedium) }
                } else if (tab == "Gym") GymChooser(s, idle, Modifier.weight(1f), onSelect = c::selectGym, onAdd = ::addGym)
                else Text(tab, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f).padding(vertical = 12.dp))
                TextButton(onClick = { settings = true }, modifier = Modifier.testTag("open_settings")) { Text("Settings") }
            }
            if (tab != "Gym" && !(tab == "Workout" && activeDraft != null)) GymChooser(s, idle, Modifier.fillMaxWidth(), onSelect = c::selectGym, onAdd = ::addGym)
            if ((context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0 || c.loading || c.importing || c.pending > 0 || !c.writable) Text(when { c.loading -> "Opening phone data…"; c.importing -> "Importing photos…"; c.pending > 0 -> "Saving on this phone…"
                !c.writable -> "Local changes unavailable — see error"
                else -> "Saved on this phone" }, style = MaterialTheme.typography.bodySmall)
            HorizontalDivider(Modifier.padding(top = 8.dp))
        }
    }, bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.background) { listOf("Gym", "Workout", "Assistant").forEach { name -> NavigationBarItem(selected = tab == name, onClick = { tab = name },
            icon = { NavigationSymbol(name) }, label = { Text(name, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary, indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = .12f)),
            modifier = Modifier.testTag("tab_${name.lowercase()}")) } }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp).testTag("${tab.lowercase()}_screen"), verticalArrangement = Arrangement.spacedBy(if (tab == "Gym") 4.dp else 8.dp)) {
            c.error?.let { Text(it, color = MaterialTheme.colorScheme.error)
                if (c.canRetrySaving) TextButton(onClick = c::retryLocalSave) { Text("Retry saving") }
            }
            if (s.draft != null) c.workoutNoticeMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            if (c.folderLabel == null) {
                Text("Training data is stored on this phone. A desktop report folder is optional.")
                Button(onClick = { folderPicker.launch(null) }, enabled = !c.loading) { Text("Choose report folder") }
            }
            when (tab) {
                "Gym" -> {
                    if (gym == null) Text("No gym selected. Add a gym to record its equipment.")
                    gym?.let { g ->
                        if (g.sample) Text("Sample gym — separate from your real gym inventory", color = MaterialTheme.colorScheme.primary)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(g.address, style = MaterialTheme.typography.bodyMedium)
                            Text("Last visit: ${dateLabel(lastCompletedAt(s.sessions.filter { it.gymId == g.id }))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(g.notes.ifBlank { "No gym notes yet" }, style = MaterialTheme.typography.bodyMedium)
                        }
                        CompactAction("Edit gym", enabled = idle, onClick = { form = EntryForm("Edit gym", listOf("Name", "Location / address", "Notes (optional)"), listOf(g.name, g.address, g.notes)) { v -> c.change { GymDomain.updateGym(it, g.id, v[0], v[1], v[2]) } } })
                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Equipment", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            CompactAction("Add equipment", enabled = idle, onClick = { catalogueForWorkout = false; equipmentCatalogue = true })
                        }
                        val machines = s.equipment.filter { it.gymId == g.id && !it.archived }
                        if (machines.isEmpty()) Text("No equipment recorded yet")
                        Column(Modifier.fillMaxWidth().padding(start = 12.dp)) {
                            machines.forEach { m -> EquipmentNameRow(m.name) { detailsId = m.id } }
                        }
                        val removed = s.equipment.filter { it.gymId == g.id && it.archived }
                        if (removed.isNotEmpty()) {
                            TextButton(onClick = { showRemovedEquipment = !showRemovedEquipment }) { Text(if (showRemovedEquipment) "Hide removed equipment" else "Removed equipment (${removed.size})") }
                            if (showRemovedEquipment) Column(Modifier.padding(start = 12.dp)) {
                                removed.forEach { machine -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(machine.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { c.change { GymDomain.restoreEquipment(it, machine.id) } }, enabled = idle) { Text("Restore") }
                                } }
                            }
                        }
                        GallerySection(c, onImport = { importDialog = true }, onOpen = { reviewPhotoId = it })
                    }
                    HorizontalDivider(Modifier.padding(top = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (gym != null) CompactAction("Archive this gym", enabled = idle, onClick = { c.change { GymDomain.archiveGym(it, gym.id, true) } })
                        CompactAction(if (showArchived) "Hide archived gyms" else "Archived gyms", onClick = { showArchived = !showArchived })
                    }
                    if (showArchived) s.gyms.filter { it.archived }.forEach { g -> Row(Modifier.fillMaxWidth()) {
                        Text(g.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium); CompactAction("Restore", enabled = idle, onClick = { c.change { GymDomain.archiveGym(it, g.id, false) } })
                    } }
                }
                "Workout" -> {
                    val draft = s.draft
                    if (draft == null) {
                        Text("Last visit: ${dateLabel(lastCompletedAt(s.sessions.filter { it.gymId == gym?.id }))}", style = MaterialTheme.typography.bodySmall)
                        Text("Today’s workout", style = MaterialTheme.typography.headlineLarge)
                        AvailableTimeChooser(c.availableMinutes, c::chooseAvailableMinutes)
                        TextField(value = dailyCondition, onValueChange = { value ->
                            if (!ready || c.change { it.copy(dailyCondition = value) }) dailyCondition = value
                        }, label = { Text("Notes (optional)", style = MaterialTheme.typography.bodySmall) }, textStyle = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth().testTag("daily_condition"),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }))
                        TextButton(onClick = { tab = "Gym" }, modifier = Modifier.testTag("go_to_gym")) { Text("Go to Gym") }
                        OutlinedButton(onClick = { tab = "Assistant"; c.requestWorkout("Prepare a practical workout using my available time and daily notes.") }, enabled = ready && !c.aiBusy && c.auth.planEnabled && c.modelId != null) { Text("Prepare with AI") }
                        HorizontalDivider()
                        Text("Saved routines", style = MaterialTheme.typography.headlineSmall)
                        s.routines.filter { it.gymId == gym?.id && !it.sessionOnly }.forEach { r -> OutlinedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(r.name, style = MaterialTheme.typography.titleLarge)
                            Text("${r.items.size} exercises · Last used: ${dateLabel(lastCompletedAt(s.sessions.filter { it.routineId == r.id }))}", style = MaterialTheme.typography.bodySmall)
                            Button(onClick = { c.change { GymDomain.startRoutine(it, r.id, Instant.now().toString()) } }, enabled = idle) { Text("Start workout") }
                        } } }
                        Button(onClick = { form = EntryForm("New routine", listOf("Routine name")) { v -> c.change { GymDomain.createRoutine(it, v[0]) } } }, enabled = idle && gym != null) { Text("Add routine") }
                    } else {
                        val routine = s.routines.find { it.id == draft.routineId }
                        Text(routine?.name ?: "Workout", style = MaterialTheme.typography.headlineLarge)
                        Text("${draft.items.sumOf { it.sets.count { row -> row.completedAt != null } }} of ${draft.items.sumOf { it.sets.size }} sets complete", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            TextButton(onClick = { tab = "Assistant" }, modifier = Modifier.testTag("ask_ai_during_workout")) { Text("Ask AI") }
                            TextButton(onClick = { form = EntryForm("Rename routine", listOf("Routine name"), listOf(routine?.name.orEmpty())) { v -> c.change { GymDomain.renameRoutine(it, draft.routineId, v[0]) } } }, enabled = idle) { Text("Rename") }
                            TextButton(onClick = { discard = true }, enabled = idle) { Text("Discard workout") }
                        }
                        draft.items.forEach { item -> OutlinedCard(onClick = { c.enterWorkoutRow(item.id) }, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .45f))) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.exerciseName, style = MaterialTheme.typography.titleLarge)
                            val previous = GymDomain.previous(s, item.equipmentId, item.exerciseId)
                            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(if (item.durationOnly) item.equipmentName else "${item.equipmentName} · ${unit(item.scale)}", style = MaterialTheme.typography.bodySmall)
                                Text(dateLabel(previous.firstOrNull()?.completedAt), style = MaterialTheme.typography.bodySmall)
                            }
                            WorkoutEquipmentNotes(c, item, ready)
                            if (item.durationOnly) {
                                item.sets.forEachIndexed { i, row -> DurationEditor(c, item, row, i, ready, idle) }
                                EllipticalActions(c, item, idle)
                            } else {
                            if (EllipticalLogging.matches(item.equipmentName, item.exerciseName)) {
                                Text("This existing draft keeps its entered strength values. New elliptical entries use time only.", style = MaterialTheme.typography.bodySmall)
                                if (item.sets.all { it.load.isBlank() && it.reps.isBlank() && it.completedAt == null }) TextButton(onClick = { c.change { GymDomain.useEllipticalTime(it, item.id) } }, enabled = idle) { Text("Log time instead") }
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("SET", Modifier.width(36.dp), style = MaterialTheme.typography.labelSmall)
                                Text("PREVIOUS", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                                Text(unit(item.scale).uppercase(), Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                                Text("REPS", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.width(48.dp))
                            }
                            item.sets.forEachIndexed { i, row -> SetEditor(c, item, row, i, ready, idle, previous.getOrNull(i)) }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(onClick = { c.addWorkoutSet(item.id) }, enabled = idle, contentPadding = PaddingValues(horizontal = 4.dp)) { Text(if (item.durationOnly) "Add interval" else "Add set") }
                                TextButton(onClick = { removal = item.id }, enabled = idle, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Remove exercise") }
                                TextButton(onClick = { locateId = item.equipmentId }, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.testTag("locate_${item.equipmentId}")) { Text("Locate") }
                                if (!item.durationOnly) TextButton(onClick = { unitsItemId = item.id }, enabled = idle, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.testTag("change_workout_units")) { Text("Change units") }
                                TextButton(onClick = { correctItemId = item.id }, enabled = idle, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.testTag("correct_workout_equipment_${item.id}")) { Text("Correct equipment") }
                                val canRecall = !item.durationOnly && previous.all { it.scale == item.scale } && item.sets.withIndex().any { (index,row) -> row.completedAt == null && (row.load.isBlank() || row.reps.isBlank()) && previous.getOrNull(index) != null }
                                if (canRecall) TextButton(onClick = { c.change { GymDomain.usePreviousValues(it,item.id) } },enabled = idle,contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Use previous") }
                            }
                        } } }
                        Button(onClick = { picker = true }, enabled = idle) { Text("Add exercise") }
                        Text("Only checked sets are completed results. Unchecked exercises stay in the saved routine.", style = MaterialTheme.typography.bodySmall)
                        Text("Checking a strength set starts rest: 60s between sets, 120s after the final planned set. Sound warns at 5s remaining.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                else -> {
                    WorkoutAssistantPanel(c, assistantRequest, { assistantRequest = it }, onApplied = { tab = "Workout" })
                }
            }
        }
    }
    form?.let { f -> FormDialog(f, { form = null }, c.error) { if (f.save(it)) form = null } }
    unitsItemId?.let { id -> s.draft?.items?.find { it.id == id }?.let { item ->
        WorkoutUnitsDialog(c, item, { unitsItemId = null }, { unitsItemId = null; correctItemId = item.id })
    } }
    correctItemId?.let { id -> s.draft?.items?.find { it.id == id }?.let { item ->
        WorkoutEquipmentCorrection(c, item) { correctItemId = null }
    } }
    if (equipmentCatalogue) EquipmentCatalogueDialog(onChoose = { entry ->
        catalogueInitial = if (entry == null) EquipmentFields() else EquipmentFields(entry.name, entry.name, scale = entry.suggestedScale, bodyArea = entry.bodyArea, category = entry.category)
        editingId = null; editEquipment = true
    }, onClose = { equipmentCatalogue = false; if (catalogueForWorkout) picker = true; catalogueForWorkout = false }, visible = !editEquipment)
    if (editEquipment) {
        val machine = s.equipment.find { it.id == editingId }
        val movement = s.exercises.find { it.id == machine?.exerciseId }
        EquipmentEditor(
            initial = remember(editingId, c.generation, catalogueInitial) { machine?.let { EquipmentFields(it.name, movement?.name.orEmpty(), it.notes, it.area, it.scale) } ?: catalogueInitial },
            editing = machine != null,
            sharedExerciseCount = if (machine == null) 1 else s.equipment.count { it.exerciseId == machine.exerciseId },
            scaleEditable = machine == null || GymDomain.canChangeEquipmentScale(s, machine.id),
            error = c.error,
            saveLabel = if (catalogueForWorkout) "Add to workout" else "Save",
            onSave = { value -> c.change { state ->
                if (machine == null) {
                    val created = GymDomain.addEquipment(state, value.name, value.exerciseName, value.scale, value.notes, value.area)
                    val added = GymDomain.addEquipmentExercise(created, created.equipment.last().id, value.exerciseName, value.bodyArea, value.category)
                    if (catalogueForWorkout) GymDomain.addToSession(added, added.equipment.last().id, pickerPermanent) else added
                }
                else GymDomain.renameExercise(GymDomain.updateEquipment(state, machine.id, value.name, value.notes, value.area, value.scale), machine.exerciseId, value.exerciseName)
            } }, onClose = { editEquipment = false; if (!equipmentCatalogue) { if (catalogueForWorkout) picker = false; catalogueForWorkout = false } }, onCancel = { editEquipment = false; if (machine == null) equipmentCatalogue = true },
        )
    }
    if (!editEquipment && removeMachineId == null) detailsId?.let { id -> s.equipment.find { it.id == id }?.let { machine ->
        AlertDialog(onDismissRequest = { detailsId = null }, title = { Text(machine.name) }, modifier = Modifier.testTag("equipment_details"),
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Exercise: ${s.exercises.find { it.id == machine.exerciseId }?.name}")
                if (machine.additionalExerciseIds.isNotEmpty()) Text("Other supported exercises: ${s.exercises.filter { it.id in machine.additionalExerciseIds }.joinToString { it.name }}")
                Text("Resistance: ${unit(machine.scale)}")
                if (machine.scale == LoadScale.LEVEL) Text("Level 0 may be used for bodyweight-only work.")
                Text("Notes", style = MaterialTheme.typography.labelLarge)
                Text(machine.notes.ifBlank { "No notes yet" }, Modifier.padding(start = 8.dp))
                Text("Floor / area: ${machine.area.ifBlank { "Not recorded" }}")
                Previous(s, machine.id, machine.exerciseId)
                s.regions.filter { it.equipmentId == machine.id }.forEach { region ->
                    TextButton(onClick = { machinePhoto = region }) { Text("View saved location photo") }
                }
                s.regions.firstOrNull { it.equipmentId == machine.id }?.let { region ->
                    TextButton(onClick = { detailsId = null; reviewPhotoId = region.photoId }, modifier = Modifier.testTag("review_equipment_exercises")) { Text("Review exercises from photo") }
                }
                val inWorkout = s.draft?.items.orEmpty().any { it.equipmentId == id }
                TextButton(onClick = { removeMachineId = id }, enabled = idle && !inWorkout, modifier = Modifier.testTag("remove_machine")) { Text("Remove from gym", color = if (idle && !inWorkout) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }
                if (inWorkout) Text("Remove this exercise from the active workout, or finish/discard it, before removing the machine.", style = MaterialTheme.typography.bodySmall)
                c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            } },
            confirmButton = { TextButton(onClick = { editingId = machine.id; editEquipment = true }, enabled = idle, modifier = Modifier.testTag("edit_equipment")) { Text("Edit equipment") } },
            dismissButton = { TextButton(onClick = { detailsId = null }) { Text("Close") } },
        )
    } }
    removeMachineId?.let { id -> s.equipment.find { it.id == id }?.let { machine ->
        AlertDialog(onDismissRequest = { removeMachineId = null }, title = { Text("Remove ${machine.name}?") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val count = s.routines.count { routine -> routine.items.any { it.equipmentId == id } }
                val routines = if (count == 1) "1 saved routine" else "$count saved routines"
                Text("Remove this machine from the gym's equipment and $routines? Completed workouts and photo records are kept. You can restore the machine under Removed equipment; restoring does not re-add it to routines.")
                c.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            } }, confirmButton = { TextButton(onClick = { if (c.change { GymDomain.removeEquipment(it, id) }) { removeMachineId = null; detailsId = null } }, enabled = idle, modifier = Modifier.testTag("confirm_remove_machine")) { Text("Remove from gym") } },
            dismissButton = { TextButton(onClick = { removeMachineId = null }) { Text("Cancel") } })
    } }
    if (picker) WorkoutEquipmentDialog(s, idle, pickerPermanent, onScope = { pickerPermanent = it },
        onChoose = { choice, id -> if (c.change { ExercisePicker.add(it, choice, id, pickerPermanent) }) picker = false },
        onNewMovement = { id, name, body, category -> if (c.change { val linked = GymDomain.addEquipmentExercise(it,id,name,body,category); GymDomain.addToSession(linked,id,pickerPermanent,linked.exercises.first { e -> e.name.equals(name.trim(),true) }.id) }) picker = false },
        onNewEquipment = { name, body, category ->
            catalogueInitial = EquipmentFields(exerciseName = name, bodyArea = body.takeUnless { it == ExercisePicker.UNCLASSIFIED }.orEmpty(), category = category.takeUnless { it == ExercisePicker.UNCLASSIFIED }.orEmpty(),
                scale = if (category in setOf("Bodyweight", "Reps only")) LoadScale.LEVEL else LoadScale.LB)
            editingId = null; catalogueForWorkout = true; equipmentCatalogue = false; editEquipment = true
        },
        onCatalogue = { catalogueForWorkout = true; equipmentCatalogue = true },
        onClose = { picker = false }, error = c.error, visible = !equipmentCatalogue && !editEquipment)
    removal?.let { id -> AlertDialog(onDismissRequest = { removal = null }, title = { Text("Remove exercise") }, text = { Column {
        Text("Uncheck completed sets first. Past workouts are retained.")
        ScopeButtons { permanent -> c.change { GymDomain.removeFromSession(it, id, permanent) }; removal = null }
    } }, confirmButton = { TextButton(onClick = { removal = null }) { Text("Cancel") } }) }
    if (finishChoice && s.draft != null) FinishWorkoutDialog(
        additions = GymDomain.temporaryAdditions(s).map { if (it.exerciseName.equals(it.equipmentName, true)) it.exerciseName else "${it.exerciseName} · ${it.equipmentName}" },
        oneOff = s.routines.find { it.id == s.draft?.routineId }?.sessionOnly == true,
        enabled = idle, error = c.error,
        onKeep = { if (c.change { GymDomain.finish(it, Instant.now().toString(), true) }) finishChoice = false },
        onTodayOnly = { if (c.change { GymDomain.finish(it, Instant.now().toString(), false) }) finishChoice = false },
        onCancel = { finishChoice = false },
    )
    if (discard) AlertDialog(onDismissRequest = { discard = false }, modifier = Modifier.testTag("discard_workout_dialog"), title = { Text("Discard this workout?") }, text = { Text("Remove today's draft without recording a visit? Your routine and earlier results remain saved.") },
        confirmButton = { TextButton(onClick = { if (c.change { GymDomain.discardDraft(it) }) discard = false }, enabled = idle, modifier = Modifier.testTag("confirm_discard_workout")) { Text("Discard workout") } }, dismissButton = { TextButton(onClick = { discard = false }) { Text("Keep workout") } })
    if (settings) AlertDialog(onDismissRequest = { settings = false }, modifier = Modifier.testTag("settings_dialog"), title = { Text("Settings") }, text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(appVersion, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("settings_app_version"))
        Text("Desktop/web report copies", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = { switchFolder = true }, enabled = c.pending == 0 && c.reportPending == 0 && !c.loading) { Text(c.reportFolderLabel?.removePrefix("primary:") ?: "Choose shared report folder", style = MaterialTheme.typography.bodySmall) }
        TextButton(onClick = c::updateReportCopy, enabled = c.writable && c.pending == 0 && c.reportPending == 0) { Text("Update desktop report copy") }
        c.reportMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        ChatGptPanel(c)
        PhotoAnalysisSettings(c)
        WorkoutReminderSettings(c.workoutRemindersEnabled,c.workoutReminderMinutes,c::configureWorkoutReminders)
        NotificationSettingsControl()
        TextButton(onClick = { help = true }) { Text("Help and documentation") }
    } }, confirmButton = { TextButton(onClick = { settings = false }, modifier = Modifier.testTag("close_settings")) { Text("Close") } })
    if (help) AppHelpDialog { help = false }
    if (switchFolder) AlertDialog(onDismissRequest = { switchFolder = false }, title = { Text("Choose desktop report folder?") }, text = { Text("Your live training data stays on this phone. This folder receives report copies; edits there are not imported automatically.") },
        confirmButton = { TextButton(onClick = { switchFolder = false; settings = false; folderPicker.launch(null) }) { Text("Choose folder") } }, dismissButton = { TextButton(onClick = { switchFolder = false }) { Text("Cancel") } })
    if (importDialog) GalleryImportDialog(onClose = { importDialog = false }, onChoose = { area, sample ->
        importArea = area; importSample = sample; importDialog = false
        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    })
    reviewPhotoId?.let { id -> PhotoReviewDialog(c, id, onReviewPhoto = { reviewPhotoId = it }) { reviewPhotoId = null } }
    EllipticalScreenshotReview(c)
    machinePhoto?.let { region -> MachinePhotoDialog(c, region) { machinePhoto = null } }
    if (machinePhoto == null) locateId?.let { id -> s.equipment.find { it.id == id }?.let { machine ->
        MachineLocationDialog(machine, s.gyms.find { it.id == machine.gymId }?.name.orEmpty(),
            s.regions.filter { it.equipmentId == id }, idle,
            onPhoto = { machinePhoto = it }, onEdit = { locateId = null; editingId = id; catalogueForWorkout = false; editEquipment = true },
            onClose = { locateId = null })
    } }
}

@Composable private fun ScopeButtons(action: (Boolean) -> Unit) {
    TextButton(onClick = { action(false) }) { Text("This workout only") }
    TextButton(onClick = { action(true) }) { Text("Update saved routine") }
}
@Composable private fun FormDialog(f: EntryForm, close: () -> Unit, error: String?, save: (List<String>) -> Unit) {
    val values = remember(f) { f.labels.mapIndexed { i, _ -> mutableStateOf(f.initial.getOrElse(i) { "" }) } }
    AlertDialog(onDismissRequest = close, title = { Text(f.title) }, text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        f.labels.forEachIndexed { i, label -> OutlinedTextField(value = values[i].value, onValueChange = { values[i].value = it }, label = { Text(label) }, modifier = Modifier.fillMaxWidth()) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    } }, confirmButton = { TextButton(onClick = { save(values.map { it.value }) }) { Text("Save") } }, dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}
