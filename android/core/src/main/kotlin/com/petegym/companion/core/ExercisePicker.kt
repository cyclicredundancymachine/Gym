package com.petegym.companion.core

data class ExerciseEquipmentLink(val equipmentId: String, val exerciseId: String, val alreadyAdded: Boolean)
data class ExerciseChoice(val key: String, val name: String, val bodyArea: String, val category: String,
    val loggingSupported: Boolean, val links: List<ExerciseEquipmentLink> = emptyList())

/** Availability is confirmed equipment/movement evidence, not a guess from a machine's name. */
object ExercisePicker {
    const val UNCLASSIFIED = "Unclassified"
    fun choices(state: GymState): List<ExerciseChoice> {
        GymDomain.validate(state)
        val gymId = state.draft?.gymId ?: state.selectedGymId
        val choices = EquipmentCatalogue.entries.associate { e -> e.id to ExerciseChoice(e.id, e.name, e.bodyArea, e.category, e.loggingSupported) }.toMutableMap()
        state.equipment.filter { it.gymId == gymId && !it.archived }.forEach { machine ->
            GymDomain.exerciseIds(machine).forEach { exerciseId ->
                val exercise = state.exercises.first { it.id == exerciseId }
                val matches = EquipmentCatalogue.matches(exercise.name)
                val entry = matches.singleOrNull()
                val key = entry?.id ?: "exercise:${exercise.id}"
                val body = exercise.bodyArea.ifBlank { matches.map { it.bodyArea }.distinct().singleOrNull().orEmpty() }.ifBlank { UNCLASSIFIED }
                val category = exercise.category.ifBlank { matches.map { it.category }.distinct().singleOrNull().orEmpty() }.ifBlank { UNCLASSIFIED }
                val old = choices[key] ?: ExerciseChoice(key, exercise.name, body, category,
                    EllipticalLogging.matches(machine.name, exercise.name) || category !in setOf("Cardio", "Duration"))
                choices[key] = old.copy(links = old.links + ExerciseEquipmentLink(machine.id, exerciseId,
                    state.draft?.items?.any { it.equipmentId == machine.id && it.exerciseId == exerciseId } == true))
            }
        }
        return choices.values.sortedWith(compareBy<ExerciseChoice> { it.name.lowercase() }.thenBy { it.key })
    }

    fun search(choices: List<ExerciseChoice>, state: GymState, query: String, gymOnly: Boolean,
        areas: Set<String> = emptySet(), categories: Set<String> = emptySet(), descending: Boolean = false): List<ExerciseChoice> {
        fun tokens(s: String) = s.lowercase().replace(Regex("[^a-z0-9]+"), " ").split(Regex("\\s+")).filter(String::isNotBlank)
        val queryTokens = tokens(query)
        return choices.filter { choice ->
            (!gymOnly || choice.links.isNotEmpty()) && (areas.isEmpty() || choice.bodyArea in areas) &&
                (categories.isEmpty() || choice.category in categories) && queryTokens.all { token ->
                val machines = choice.links.mapNotNull { link -> state.equipment.find { it.id == link.equipmentId }?.name }
                tokens("${choice.name} ${choice.bodyArea} ${choice.category} ${machines.joinToString(" ")}").any { it.startsWith(token) }
            }
        }.let { if (descending) it.reversed() else it }
    }

    /** Reuse an existing alias/history pair on this machine before adding any new mapping. */
    fun add(state: GymState, choice: ExerciseChoice, equipmentId: String, permanent: Boolean): GymState {
        val fresh = choices(state).find { it.key == choice.key } ?: error("Exercise is no longer available.")
        require(fresh.loggingSupported) { "Duration logging is not available yet." }
        val link = fresh.links.firstOrNull { it.equipmentId == equipmentId && !it.alreadyAdded }
        if (link != null) return GymDomain.addToSession(state, equipmentId, permanent, link.exerciseId)
        require(fresh.links.none { it.equipmentId == equipmentId && it.alreadyAdded }) { "This exercise is already added on that equipment." }
        val linked = GymDomain.addEquipmentExercise(state, equipmentId, fresh.name,
            fresh.bodyArea.takeUnless { it == UNCLASSIFIED }.orEmpty(), fresh.category.takeUnless { it == UNCLASSIFIED }.orEmpty())
        return GymDomain.addToSession(linked, equipmentId, permanent, linked.exercises.first { it.name.equals(fresh.name, true) }.id)
    }
}
