package com.petegym.companion.core

import java.time.DateTimeException
import java.time.Instant
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
enum class LoadScale { LB, KG, LEVEL }

@Serializable
data class Gym(
    val id: String,
    val name: String,
    val address: String,
    val notes: String = "",
    val archived: Boolean = false,
    val sample: Boolean = false,
)

@Serializable
data class Equipment(
    val id: String,
    val gymId: String,
    val name: String,
    val exerciseId: String,
    val scale: LoadScale,
    val notes: String = "",
    val area: String = "",
    val archived: Boolean = false,
    val additionalExerciseIds: List<String> = emptyList(),
    val exerciseSetups: Map<String, String> = emptyMap(),
    val workoutNotes: String? = null,
)

@Serializable
data class Exercise(val id: String, val name: String, val bodyArea: String = "", val category: String = "")

@Serializable
data class SetRow(
    val id: String,
    val load: String = "",
    val reps: String = "",
    val completedAt: String? = null,
    val durationSeconds: Int? = null,
)

@Serializable
data class RoutineItem(
    val id: String,
    val exerciseId: String,
    val equipmentId: String,
    val sets: List<SetRow>,
    val durationOnly: Boolean = false,
    val loadScale: LoadScale? = null,
)

@Serializable
data class Routine(
    val id: String,
    val name: String,
    val gymId: String,
    val items: List<RoutineItem> = emptyList(),
    val sessionOnly: Boolean = false,
)

@Serializable
data class SessionItem(
    val id: String,
    val exerciseId: String,
    val equipmentId: String,
    val exerciseName: String,
    val equipmentName: String,
    val scale: LoadScale,
    val notes: String = "",
    val area: String = "",
    val sets: List<SetRow>,
    val durationOnly: Boolean = false,
)

@Serializable
data class DraftSession(
    val id: String,
    val gymId: String,
    val gymName: String,
    val routineId: String,
    val startedAt: String,
    val items: List<SessionItem>,
    val addedEquipmentIds: List<String> = emptyList(),
    val addedSessionItemIds: List<String> = emptyList(),
)

@Serializable
data class CompletedEntry(
    val id: String,
    val sessionItemId: String,
    val exerciseId: String,
    val equipmentId: String,
    val exerciseName: String,
    val equipmentName: String,
    val scale: LoadScale,
    val load: String,
    val reps: String,
    val completedAt: String,
    val durationSeconds: Int? = null,
)

@Serializable
data class FinishedSession(
    val id: String,
    val gymId: String,
    val gymName: String,
    val routineId: String,
    val startedAt: String,
    val finishedAt: String,
    val plan: List<SessionItem>,
    val completed: List<CompletedEntry>,
)

@Serializable
data class GymState(
    val schemaVersion: Int = 3,
    val selectedGymId: String? = null,
    val gyms: List<Gym> = emptyList(),
    val equipment: List<Equipment> = emptyList(),
    val exercises: List<Exercise> = emptyList(),
    val routines: List<Routine> = emptyList(),
    val sessions: List<FinishedSession> = emptyList(),
    val draft: DraftSession? = null,
    val dailyCondition: String = "",
    val photos: List<PhotoAsset> = emptyList(),
    val candidates: List<PhotoCandidate> = emptyList(),
    val regions: List<MachinePhotoRegion> = emptyList(),
    val rest: RestTimer? = null,
    val ellipticalResults: List<EllipticalResult> = emptyList(),
)

/**
 * Immutable strength-logging rules. A checked row must be unchecked before editing/removing it.
 * Routine targets and today's values are separate; explicit permanent actions change membership.
 * Historical names, units, notes and area belong to the session snapshot, even after later edits.
 */
object GymDomain {
    /** Read-time migration only. The caller chooses when to publish a later explicit save. */
    fun migrate(state: GymState): GymState {
        validate(state)
        return if (state.schemaVersion < 3) state.copy(schemaVersion = 3).also(::validate) else state
    }

    fun validate(state: GymState) {
        require(state.schemaVersion in 1..3) { "Unsupported data schema ${state.schemaVersion}." }
        require(state.schemaVersion != 1 || (state.photos.isEmpty() && state.candidates.isEmpty() && state.regions.isEmpty())) {
            "Photo records require data schema 2."
        }
        ids(state.gyms.map { it.id }, "gyms")
        ids(state.equipment.map { it.id }, "equipment")
        ids(state.exercises.map { it.id }, "exercises")
        ids(state.routines.map { it.id }, "routines")
        ids(state.sessions.map { it.id }, "sessions")
        val gyms = state.gyms.associateBy { it.id }
        val equipment = state.equipment.associateBy { it.id }
        val exercises = state.exercises.associateBy { it.id }
        val routines = state.routines.associateBy { it.id }
        state.gyms.forEach {
            text(it.name, "Gym name")
            text(it.address, "Gym address")
        }
        state.selectedGymId?.let {
            require(gyms[it]?.archived == false) { "Select an existing active gym." }
        }
        state.exercises.forEach {
            text(it.name, "Exercise name")
            require(it.bodyArea.isEmpty() || it.bodyArea in EquipmentCatalogue.bodyAreas) { "Unknown exercise body area." }
            require(it.category.isEmpty() || it.category in EquipmentCatalogue.categories) { "Unknown exercise category." }
        }
        state.equipment.forEach {
            text(it.name, "Machine name")
            require(it.gymId in gyms) { "Machine refers to a missing gym." }
            require(it.exerciseId in exercises) { "Machine refers to a missing exercise." }
            require(it.additionalExerciseIds.distinct().size == it.additionalExerciseIds.size && it.exerciseId !in it.additionalExerciseIds && it.additionalExerciseIds.all { id -> id in exercises }) { "Invalid machine exercise links." }
            require(state.schemaVersion >= 3 || it.additionalExerciseIds.isEmpty()) { "Multiple exercises require schema 3." }
            require(it.exerciseSetups.all { (id, setup) -> id in exerciseIds(it) && setup.length <= 500 }) { "Invalid exercise setup." }
            require(it.workoutNotes == null || it.workoutNotes.length <= 4000) { "Equipment workout notes exceed 4,000 characters." }
        }
        PhotoDomain.validateRecords(state)
        EllipticalResults.validate(state.ellipticalResults)
        RestTimers.validate(state)

        fun checkPair(gymId: String, equipmentId: String, exerciseId: String): Equipment {
            val machine = requireNotNull(equipment[equipmentId]) { "Missing machine reference." }
            require(machine.gymId == gymId) { "Machine belongs to a different gym." }
            require(exerciseId in exercises && exerciseId in exerciseIds(machine)) {
                "Exercise does not match this machine."
            }
            return machine
        }

        state.routines.forEach { routine ->
            text(routine.name, "Routine name")
            require(routine.gymId in gyms) { "Routine refers to a missing gym." }
            ids(routine.items.map { it.id }, "routine items")
            ids(routine.items.flatMap { it.sets }.map { it.id }, "routine sets")
            routine.items.forEach { item ->
                val machine = checkPair(routine.gymId, item.equipmentId, item.exerciseId)
                require(!machine.archived) { "Saved routine contains removed equipment." }
                require(item.sets.isNotEmpty()) { "An exercise needs at least one planned set." }
                item.sets.forEach {
                    require(it.completedAt == null) { "Routine targets cannot be completed results." }
                    row(it, item.loadScale ?: machine.scale, item.durationOnly)
                }
            }
        }

        fun checkPlan(gymId: String, items: List<SessionItem>, start: Instant, end: Instant? = null) {
            ids(items.map { it.id }, "session items")
            ids(items.flatMap { it.sets }.map { it.id }, "session sets")
            items.forEach { item ->
                val machine = checkPair(gymId, item.equipmentId, item.exerciseId)
                require(end != null || !machine.archived) { "Active workout contains removed equipment." }
                require(end != null || item.scale == machine.scale) { "Active workout units must match this machine." }
                text(item.exerciseName, "Historical exercise name")
                text(item.equipmentName, "Historical machine name")
                require(item.sets.isNotEmpty()) { "An exercise needs at least one planned set." }
                item.sets.forEach { set ->
                    row(set, item.scale, item.durationOnly)
                    set.completedAt?.let {
                        val time = instant(it)
                        require(time >= start && (end == null || time <= end)) {
                            "Set completion must fall within the workout."
                        }
                    }
                }
            }
        }

        state.draft?.let { draft ->
            require(draft.addedSessionItemIds.distinct().size == draft.addedSessionItemIds.size && draft.addedSessionItemIds.all { id -> draft.items.any { it.id == id } }) { "Invalid added-exercise tracking." }
            require(draft.addedEquipmentIds.distinct().size == draft.addedEquipmentIds.size && draft.addedEquipmentIds.all { id -> draft.items.any { it.equipmentId == id } }) { "Invalid added-machine tracking." }
            text(draft.id, "Draft ID")
            require(draft.id !in state.sessions.map { it.id }) { "Draft ID already belongs to a finished workout." }
            require(gyms[draft.gymId]?.archived == false) { "Draft gym must be active." }
            require(state.selectedGymId == draft.gymId) { "Draft must belong to the selected gym." }
            require(routines[draft.routineId]?.gymId == draft.gymId) { "Invalid draft routine reference." }
            text(draft.gymName, "Historical gym name")
            checkPlan(draft.gymId, draft.items, instant(draft.startedAt))
        }
        state.sessions.forEach { session ->
            require(session.gymId in gyms) { "Workout refers to a missing gym." }
            require(routines[session.routineId]?.gymId == session.gymId) { "Invalid workout routine reference." }
            text(session.gymName, "Historical gym name")
            val start = instant(session.startedAt)
            val end = instant(session.finishedAt)
            require(end >= start) { "Workout cannot finish before it starts." }
            checkPlan(session.gymId, session.plan, start, end)
            ids(session.completed.map { it.id }, "completed sets")
            require(session.completed.isNotEmpty()) { "Finished workouts must contain completed sets." }
            require(session.completed == completedEntries(session.plan)) {
                "Completed results must exactly match checked planned rows in workout order."
            }
        }
    }

    fun addGym(state: GymState, name: String, address: String, notes: String = ""): GymState {
        validate(state)
        require(state.draft == null) { "Finish or discard the current workout before changing gyms." }
        val gym = Gym(newId(), text(name, "Gym name"), text(address, "Gym address"), notes.trim())
        return valid(state.copy(selectedGymId = gym.id, gyms = state.gyms + gym))
    }

    fun updateGym(state: GymState, id: String, name: String, address: String, notes: String = ""): GymState {
        validate(state)
        require(state.gyms.any { it.id == id }) { "Gym does not exist." }
        val updatedName = text(name, "Gym name")
        val updatedAddress = text(address, "Gym address")
        return valid(state.copy(gyms = state.gyms.map {
            if (it.id == id) it.copy(name = updatedName, address = updatedAddress, notes = notes.trim()) else it
        }))
    }

    fun selectGym(state: GymState, id: String): GymState {
        validate(state)
        require(state.gyms.any { it.id == id && !it.archived }) { "Choose an active gym." }
        require(state.draft == null || state.draft.gymId == id) {
            "Finish or discard the current workout before changing gyms."
        }
        return valid(state.copy(selectedGymId = id))
    }

    fun addEquipment(
        state: GymState,
        name: String,
        exerciseName: String,
        scale: LoadScale,
        notes: String = "",
        area: String = "",
    ): GymState {
        validate(state)
        val gym = currentGym(state)
        val movement = text(exerciseName, "Exercise name")
        val exercise = state.exercises.firstOrNull { it.name.equals(movement, ignoreCase = true) }
            ?: Exercise(newId(), movement)
        val machine = Equipment(newId(), gym.id, text(name, "Machine name"), exercise.id, scale, notes.trim(), area.trim())
        return valid(state.copy(
            equipment = state.equipment + machine,
            exercises = if (exercise in state.exercises) state.exercises else state.exercises + exercise,
        ))
    }

    fun exerciseIds(machine: Equipment): List<String> = listOf(machine.exerciseId) + machine.additionalExerciseIds

    fun addEquipmentExercise(state: GymState, equipmentId: String, name: String, bodyArea: String = "", category: String = ""): GymState {
        validate(state)
        val machine = requireNotNull(state.equipment.find { it.id == equipmentId && !it.archived && it.gymId == state.selectedGymId })
        val label = text(name, "Exercise name")
        val exercise = state.exercises.find { it.name.equals(label,true) } ?: Exercise(newId(),label)
        val classified = exercise.copy(bodyArea = exercise.bodyArea.ifBlank { bodyArea }, category = exercise.category.ifBlank { category })
        if (classified == exercise && exercise.id in exerciseIds(machine)) return state
        return valid(state.copy(schemaVersion = 3,
            exercises = if (exercise in state.exercises) state.exercises.map { if (it.id == exercise.id) classified else it } else state.exercises + classified,
            equipment = state.equipment.map { if (it.id == machine.id && exercise.id !in exerciseIds(it)) it.copy(additionalExerciseIds = it.additionalExerciseIds + exercise.id) else it }))
    }

    /** Personal reminders follow the physical machine; active/completed snapshots and sets are untouched. */
    fun setEquipmentWorkoutNotes(state: GymState, equipmentId: String, notes: String): GymState {
        validate(state)
        require(notes.length <= 4000) { "Use at most 4,000 characters for equipment notes." }
        require(state.equipment.any { it.id == equipmentId && it.gymId == state.selectedGymId && !it.archived }) { "Select active equipment in this gym." }
        return valid(state.copy(equipment = state.equipment.map { if (it.id == equipmentId) it.copy(workoutNotes = notes) else it }))
    }

    fun removeEquipment(state: GymState, id: String): GymState {
        validate(state)
        val machine = requireNotNull(state.equipment.find { it.id == id }) { "Machine does not exist." }
        require(currentGym(state).id == machine.gymId) { "Select this machine's gym first." }
        require(state.draft?.items.orEmpty().none { it.equipmentId == id }) {
            "Remove this exercise from the active workout, or finish/discard the workout, before removing the machine from this gym."
        }
        return valid(state.copy(equipment = state.equipment.map { if (it.id == id) it.copy(archived = true) else it },
            routines = state.routines.map { it.copy(items = it.items.filterNot { item -> item.equipmentId == id }) }))
    }

    fun restoreEquipment(state: GymState, id: String): GymState {
        validate(state)
        val machine = requireNotNull(state.equipment.find { it.id == id }) { "Machine does not exist." }
        require(currentGym(state).id == machine.gymId) { "Select this machine's gym first." }
        return valid(state.copy(equipment = state.equipment.map { if (it.id == id) it.copy(archived = false) else it }))
    }

    /** Edits this physical machine; completed workouts and active workout snapshots retain their context. */
    fun updateEquipment(
        state: GymState,
        id: String,
        name: String,
        notes: String,
        area: String,
        scale: LoadScale,
    ): GymState {
        validate(state)
        val machine = requireNotNull(state.equipment.firstOrNull { it.id == id }) { "Machine does not exist." }
        val updatedName = text(name, "Machine name")
        val scaleChanged = machine.scale != scale
        require(!scaleChanged || canChangeEquipmentScale(state, id)) {
            "This workout has entered values for this equipment. Finish it before changing units; entered values keep their original units."
        }
        // Preserve targets with their original units; never reinterpret an old load in a new scale.
        val routines = if (scaleChanged) state.routines.map { routine ->
            routine.copy(items = routine.items.map { item ->
                if (item.equipmentId == id) item.copy(loadScale = item.loadScale ?: machine.scale) else item
            })
        } else state.routines
        return valid(state.copy(
            equipment = state.equipment.map {
                if (it.id == id) it.copy(name = updatedName, notes = notes.trim(), area = area.trim(), scale = scale) else it
            },
            routines = routines,
            draft = if (scaleChanged) state.draft?.let { d -> d.copy(items = d.items.map { if (it.equipmentId == id) it.copy(scale = scale) else it }) } else state.draft,
        ))
    }

    fun canChangeEquipmentScale(state: GymState, id: String): Boolean =
        state.draft?.items.orEmpty().filter { it.equipmentId == id }.all { item ->
            item.sets.all { it.load.isBlank() && it.reps.isBlank() && it.completedAt == null }
        }

    /** Corrects a shared exercise label. Every linked machine keeps its mapping and stable history key. */
    fun renameExercise(state: GymState, id: String, name: String): GymState {
        validate(state)
        require(state.exercises.any { it.id == id }) { "Exercise does not exist." }
        val updatedName = text(name, "Exercise name")
        return valid(state.copy(exercises = state.exercises.map {
            if (it.id == id) it.copy(name = updatedName) else it
        }))
    }

    fun createRoutine(state: GymState, name: String): GymState {
        validate(state)
        require(state.draft == null) { "Finish or discard the current workout first." }
        val routine = Routine(newId(), text(name, "Routine name"), currentGym(state).id)
        return startRoutine(state.copy(routines = state.routines + routine), routine.id, Instant.now().toString())
    }

    fun renameRoutine(state: GymState, id: String, name: String): GymState {
        validate(state)
        require(state.routines.any { it.id == id }) { "Routine does not exist." }
        val updatedName = text(name, "Routine name")
        return valid(state.copy(routines = state.routines.map { if (it.id == id) it.copy(name = updatedName) else it }))
    }

    fun startRoutine(state: GymState, id: String, now: String): GymState {
        validate(state)
        require(state.draft == null) { "Finish or discard the current workout first." }
        val gym = currentGym(state)
        val routine = requireNotNull(state.routines.firstOrNull { it.id == id }) { "Routine does not exist." }
        require(routine.gymId == gym.id) { "Select this routine's gym first." }
        instant(now)
        val items = routine.items.map { item ->
            val machine = state.equipment.first { it.id == item.equipmentId }
            val exercise = state.exercises.first { it.id == item.exerciseId }
            val timed = item.durationOnly || EllipticalLogging.matches(machine.name, exercise.name)
            val previous = previousRows(state, machine.id, exercise.id).takeIf { rows ->
                rows.all { it.scale == machine.scale }
            }.orEmpty()
            snapshot(item.id, machine, exercise, (if (timed && !item.durationOnly) listOf(SetRow(newId())) else item.sets).mapIndexed { index, target ->
                SetRow(
                    newId(),
                    if (timed) "" else target.load.takeIf { item.loadScale == null || item.loadScale == machine.scale }.orEmpty().ifBlank { previous.getOrNull(index)?.load.orEmpty() },
                    if (timed) "" else target.reps.ifBlank { previous.getOrNull(index)?.reps.orEmpty() },
                    durationSeconds = null,
                )
            }, timed)
        }
        return valid(state.copy(draft = DraftSession(newId(), gym.id, gym.name, routine.id, now, items)))
    }

    fun addToSession(state: GymState, equipmentId: String, permanent: Boolean, exerciseId: String? = null): GymState {
        validate(state)
        val draft = draft(state)
        val machine = requireNotNull(state.equipment.firstOrNull { it.id == equipmentId }) { "Machine does not exist." }
        require(!machine.archived) { "Restore this removed machine before adding it to a workout." }
        require(machine.gymId == draft.gymId) { "Choose a machine at the current gym." }
        val movementId = exerciseId ?: machine.exerciseId
        require(movementId in exerciseIds(machine)) { "Exercise does not match this machine." }
        require(draft.items.none { it.equipmentId == equipmentId && it.exerciseId == movementId }) { "That exercise on this machine is already in this workout." }
        val exercise = state.exercises.first { it.id == movementId }
        val existing = state.routines.first { it.id == draft.routineId }.items.firstOrNull { it.equipmentId == equipmentId && it.exerciseId == exercise.id }
        val timed = existing?.durationOnly == true || EllipticalLogging.matches(machine.name, exercise.name)
        val targets = if (timed && existing?.durationOnly != true) listOf(SetRow(newId())) else
            existing?.sets?.map { if (existing.loadScale != null && existing.loadScale != machine.scale) it.copy(load = "") else it } ?: List(3) { SetRow(newId()) }
        val item = snapshot(existing?.id ?: newId(), machine, exercise, targets.mapIndexed { index, target ->
            if (timed) target.copy(id = newId(), completedAt = null, durationSeconds = null) else previousDefault(state,machine.id,exercise.id,machine.scale,index,target.copy(id = newId(),completedAt = null))
        }, timed)
        val routines = if (permanent && existing == null) state.routines.map { routine ->
            if (routine.id == draft.routineId) routine.copy(sessionOnly = false, items = (if (routine.sessionOnly) routineTargets(draft.items) else routine.items) + RoutineItem(
                item.id, item.exerciseId, item.equipmentId, targets.map { it.copy(id = newId(),completedAt = null) },
                durationOnly = timed, loadScale = machine.scale,
            )) else routine
        } else state.routines
        val earlierAdditions = if (draft.addedSessionItemIds.isEmpty()) draft.items.filter { it.equipmentId in draft.addedEquipmentIds }.map { it.id } else draft.addedSessionItemIds
        return valid(state.copy(routines = routines, draft = draft.copy(items = draft.items + item,addedEquipmentIds = (draft.addedEquipmentIds + equipmentId).distinct(),addedSessionItemIds = earlierAdditions + item.id)))
    }

    fun removeFromSession(state: GymState, itemId: String, permanent: Boolean): GymState {
        validate(state)
        val draft = draft(state)
        val item = requireNotNull(draft.items.firstOrNull { it.id == itemId }) { "Exercise is not in this workout." }
        require(item.sets.none { it.completedAt != null }) { "Uncheck completed sets before removing this exercise." }
        val routines = if (permanent) state.routines.map {
            if (it.id == draft.routineId) it.copy(sessionOnly = false, items = (if (it.sessionOnly) routineTargets(draft.items) else it.items).filterNot { planned -> planned.id == itemId }) else it
        } else state.routines
        val remainingAddedItems = draft.addedSessionItemIds.filterNot { it == itemId }
        val remainingAddedEquipment = if (draft.addedSessionItemIds.isNotEmpty()) draft.items.filter { it.id in remainingAddedItems }.map { it.equipmentId }.distinct()
            else draft.addedEquipmentIds.filter { id -> draft.items.any { it.id != itemId && it.equipmentId == id } }
        return valid(state.copy(routines = routines, draft = draft.copy(items = draft.items.filterNot { it.id == itemId },addedEquipmentIds = remainingAddedEquipment,addedSessionItemIds = remainingAddedItems)))
    }

    fun updateSet(state: GymState, itemId: String, setId: String, load: String, reps: String): GymState =
        changeSet(state, itemId, setId) {
            require(it.completedAt == null) { "Uncheck this completed set before editing its values." }
            it.copy(load = load.trim(), reps = reps.trim())
        }

    /** Explicit repair of today's equipment reference. Completed results are never moved. */
    fun correctSessionEquipment(state: GymState, itemId: String, equipmentId: String, updateRoutine: Boolean): GymState {
        validate(state)
        val draft = draft(state)
        val item = requireNotNull(draft.items.find { it.id == itemId }) { "Exercise is no longer in this workout." }
        val target = requireNotNull(state.equipment.find { it.id == equipmentId && !it.archived && it.gymId == draft.gymId }) { "Choose active equipment at this gym." }
        if (target.id == item.equipmentId) return state
        require(item.sets.none { it.completedAt != null }) { "Completed entries cannot be moved to another machine. Uncheck the affected entries first; finished history is kept." }
        require(target.scale == item.scale || item.sets.all { it.load.isBlank() }) { "Entered loads use ${item.scale}. Clear those unchecked loads before choosing equipment with different units; no values were changed." }
        require(draft.items.none { it.id != itemId && it.equipmentId == target.id && it.exerciseId == item.exerciseId }) { "This exercise is already on that equipment in today's workout." }
        val exercise = state.exercises.first { it.id == item.exerciseId }
        require(item.durationOnly == EllipticalLogging.matches(target.name, exercise.name)) { "Choose equipment with the same logging type." }
        val routine = state.routines.first { it.id == draft.routineId }
        val original = routine.items.find { it.equipmentId == item.equipmentId && it.exerciseId == item.exerciseId }
        require(!updateRoutine || original != null) { "This entry is not in the saved routine. Correct it for today first." }
        require(!updateRoutine || routine.items.none { it.id != original?.id && it.equipmentId == target.id && it.exerciseId == item.exerciseId }) { "The saved routine already has this exercise on that equipment." }
        // Preserve the old mapping: historical sessions may still refer to that exact pair.
        val linked = if (item.exerciseId in exerciseIds(target)) target else target.copy(additionalExerciseIds = target.additionalExerciseIds + item.exerciseId)
        val oldMachine = state.equipment.first { it.id == item.equipmentId }
        // Today's alternate entry must not reuse a saved item ID if Finish later keeps additions.
        val nextId = if (!updateRoutine && routine.items.any { it.id == item.id }) newId() else item.id
        val corrected = item.copy(id = nextId, equipmentId = target.id, equipmentName = target.name, scale = target.scale,
            notes = EquipmentNotes.snapshot(linked, exercise), area = target.area)
        val items = draft.items.map { if (it.id == itemId) corrected else it }
        val addedIds = (if (draft.addedSessionItemIds.isNotEmpty()) draft.addedSessionItemIds else draft.items.filter { it.equipmentId in draft.addedEquipmentIds }.map { it.id })
            .map { if (it == itemId) nextId else it }
        val routines = if (!updateRoutine) state.routines else state.routines.map { r -> if (r.id != routine.id) r else r.copy(items = r.items.map {
            if (it.id != original!!.id) it else it.copy(equipmentId = target.id, loadScale = it.loadScale ?: oldMachine.scale)
        }) }
        return valid(state.copy(equipment = state.equipment.map { if (it.id == target.id) linked else it }, routines = routines,
            draft = draft.copy(items = items, addedSessionItemIds = addedIds, addedEquipmentIds = items.filter { it.id in addedIds }.map { it.equipmentId }.distinct())))
    }

    fun checkSet(state: GymState, itemId: String, setId: String, checked: Boolean, now: String): GymState =
        changeSet(state, itemId, setId) {
            if (checked) {
                instant(now)
                if (draft(state).items.first { item -> item.id == itemId }.durationOnly)
                    require(it.durationSeconds != null) { "Enter a duration before completing this entry." }
                else require(it.load.isNotBlank() && it.reps.isNotBlank()) { "Enter a load and repetitions before completing a set." }
                it.copy(completedAt = it.completedAt ?: now)
            } else it.copy(completedAt = null)
        }

    fun addSet(state: GymState, itemId: String): GymState = changeItem(state, itemId) {
        it.copy(sets = it.sets + if (it.durationOnly) SetRow(newId()) else previousDefault(state,it.equipmentId,it.exerciseId,it.scale,it.sets.size,SetRow(newId())))
    }

    fun updateDuration(state: GymState, itemId: String, setId: String, seconds: Int?): GymState = changeItem(state, itemId) { item ->
        require(item.durationOnly) { "This exercise uses strength fields." }
        require(item.sets.any { it.id == setId }) { "Entry does not exist." }
        item.copy(sets = item.sets.map { row -> if (row.id != setId) row else {
            require(row.completedAt == null) { "Uncheck this entry before editing its duration." }
            row.copy(durationSeconds = seconds)
        } })
    }

    /** Explicit conversion only for untouched legacy drafts. Never discard entered strength values. */
    fun useEllipticalTime(state: GymState, itemId: String): GymState = changeItem(state, itemId) { item ->
        require(EllipticalLogging.matches(item.equipmentName, item.exerciseName))
        require(item.sets.all { it.completedAt == null && it.load.isBlank() && it.reps.isBlank() }) { "Finish this existing entry before switching to time logging. Entered values are preserved." }
        item.copy(durationOnly = true, sets = listOf(SetRow(newId())))
    }

    /** Explicit backfill for already-open drafts; never replaces typed or checked values. */
    fun usePreviousValues(state: GymState, itemId: String): GymState = changeItem(state,itemId) { item ->
        require(!item.durationOnly) { "Previous duration is a reference, not today's performance." }
        item.copy(sets = item.sets.mapIndexed { index,row -> previousDefault(state,item.equipmentId,item.exerciseId,item.scale,index,row) })
    }

    private fun previousDefault(state: GymState, machineId: String, exerciseId: String, scale: LoadScale, index: Int, row: SetRow): SetRow {
        if (row.completedAt != null) return row
        val previous = previousRows(state,machineId,exerciseId).takeIf { rows -> rows.all { it.scale == scale } }?.getOrNull(index) ?: return row
        return row.copy(load = row.load.ifBlank { previous.load },reps = row.reps.ifBlank { previous.reps })
    }

    fun removeSet(state: GymState, itemId: String, setId: String): GymState = changeItem(state, itemId) { item ->
        val set = requireNotNull(item.sets.firstOrNull { it.id == setId }) { "Set does not exist." }
        require(set.completedAt == null) { "Uncheck this completed set before removing it." }
        require(item.sets.size > 1) { "Keep at least one set, or remove the exercise." }
        item.copy(sets = item.sets.filterNot { it.id == setId })
    }

    fun temporaryAdditions(state: GymState): List<SessionItem> {
        validate(state)
        val draft = state.draft ?: return emptyList()
        val routine = state.routines.first { it.id == draft.routineId }
        return draft.items.filter { item -> routine.items.none { it.equipmentId == item.equipmentId && it.exerciseId == item.exerciseId } && (!routine.sessionOnly || item.id in draft.addedSessionItemIds || (draft.addedSessionItemIds.isEmpty() && item.equipmentId in draft.addedEquipmentIds)) }
    }

    fun finish(state: GymState, now: String, keepAdditions: Boolean = false): GymState {
        validate(state)
        val draft = draft(state)
        instant(now)
        val completed = completedEntries(draft.items)
        require(completed.isNotEmpty()) { "Check at least one completed set, or discard this workout." }
        val session = FinishedSession(
            draft.id, draft.gymId, draft.gymName, draft.routineId, draft.startedAt, now, draft.items.toList(), completed,
        )
        val additions = temporaryAdditions(state)
        val routines = if (keepAdditions && additions.isNotEmpty()) state.routines.map { routine ->
            if (routine.id == draft.routineId) routine.copy(sessionOnly = false,items = if (routine.sessionOnly) routineTargets(draft.items)
                else routine.items + routineTargets(additions)) else routine
        } else state.routines
        return valid(state.copy(routines = routines,sessions = state.sessions + session, draft = null))
    }

    fun discardDraft(state: GymState): GymState {
        validate(state)
        return valid(state.copy(draft = null))
    }

    fun archiveGym(state: GymState, id: String, archived: Boolean): GymState {
        validate(state)
        require(state.gyms.any { it.id == id }) { "Gym does not exist." }
        require(!archived || state.draft?.gymId != id) { "Finish or discard this gym's workout before archiving it." }
        val gyms = state.gyms.map { if (it.id == id) it.copy(archived = archived) else it }
        val selected = state.selectedGymId?.takeIf { selectedId -> gyms.any { it.id == selectedId && !it.archived } }
            ?: gyms.firstOrNull { !it.archived }?.id
        return valid(state.copy(gyms = gyms, selectedGymId = selected))
    }

    /** Most recent actual performance for this exact physical-machine/exercise pair, in planned set order. */
    fun previous(state: GymState, equipmentId: String, exerciseId: String): List<CompletedEntry> {
        validate(state)
        return previousRows(state, equipmentId, exerciseId)
    }

    private fun previousRows(state: GymState, equipmentId: String, exerciseId: String): List<CompletedEntry> =
        state.sessions.map { session -> session.completed.filter { it.equipmentId == equipmentId && it.exerciseId == exerciseId } }
            .filter { it.isNotEmpty() }
            .maxByOrNull { rows -> rows.maxOf { instant(it.completedAt) } }
            .orEmpty()

    private fun changeSet(state: GymState, itemId: String, setId: String, change: (SetRow) -> SetRow): GymState =
        changeItem(state, itemId) { item ->
            require(item.sets.any { it.id == setId }) { "Set does not exist." }
            item.copy(sets = item.sets.map { if (it.id == setId) change(it) else it })
        }

    private fun changeItem(state: GymState, itemId: String, change: (SessionItem) -> SessionItem): GymState {
        validate(state)
        val draft = draft(state)
        require(draft.items.any { it.id == itemId }) { "Exercise is not in this workout." }
        return valid(state.copy(draft = draft.copy(items = draft.items.map { if (it.id == itemId) change(it) else it })))
    }

    private fun routineTargets(items: List<SessionItem>) = items.map { item ->
        RoutineItem(item.id, item.exerciseId, item.equipmentId, item.sets.map { it.copy(id = newId(), completedAt = null) }, item.durationOnly, item.scale)
    }

    private fun snapshot(id: String, machine: Equipment, exercise: Exercise, sets: List<SetRow>, timed: Boolean) = SessionItem(
        id, exercise.id, machine.id, exercise.name, machine.name, machine.scale, EquipmentNotes.snapshot(machine, exercise), machine.area, sets,
        durationOnly = timed,
    )

    private fun completedEntries(plan: List<SessionItem>): List<CompletedEntry> = plan.flatMap { item ->
        item.sets.mapNotNull { set -> set.completedAt?.let { time ->
            CompletedEntry(set.id, item.id, item.exerciseId, item.equipmentId, item.exerciseName,
                item.equipmentName, item.scale, set.load, set.reps, time, set.durationSeconds)
        } }
    }

    private fun row(set: SetRow, scale: LoadScale, durationOnly: Boolean = false) {
        if (durationOnly) {
            require(set.load.isEmpty() && set.reps.isEmpty()) { "Time entries cannot contain load or repetitions." }
            require(set.durationSeconds == null || set.durationSeconds in 1..86_400) { "Enter a duration between 1 second and 24 hours." }
            set.completedAt?.let { require(set.durationSeconds != null) { "Completed time entries require a duration." }; instant(it) }
            return
        }
        require(set.durationSeconds == null) { "Strength sets cannot contain a duration." }
        SetValueValidation.loadError(set.load, scale)?.let { throw IllegalArgumentException(it) }
        SetValueValidation.repsError(set.reps)?.let { throw IllegalArgumentException(it) }
        set.completedAt?.let {
            require(set.load.isNotBlank() && set.reps.isNotBlank()) { "Completed sets require load and repetitions." }
            instant(it)
        }
    }

    private fun currentGym(state: GymState): Gym = requireNotNull(state.gyms.firstOrNull {
        it.id == state.selectedGymId && !it.archived
    }) { "Select an active gym first." }

    private fun draft(state: GymState): DraftSession = requireNotNull(state.draft) { "Start a workout first." }
    private fun valid(state: GymState): GymState = RestTimers.reconcile(state).also(::validate)
    private fun newId(): String = UUID.randomUUID().toString()
    private fun text(value: String, label: String): String = value.trim().also { require(it.isNotEmpty()) { "$label is required." } }
    private fun ids(values: List<String>, label: String) {
        require(values.all { it.isNotBlank() } && values.distinct().size == values.size) { "Invalid or duplicate IDs in $label." }
    }
    private fun instant(value: String): Instant = try {
        Instant.parse(value)
    } catch (_: DateTimeException) {
        throw IllegalArgumentException("Invalid timestamp: $value")
    }
}
