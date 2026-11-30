package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*

/** Read-only discussion may continue while set entry changes; no executable workout proposal is returned. */
object WorkoutQuestions {
    private val json = Json { encodeDefaults = true }
    fun context(state: GymState, minutes: Int?): String {
        val base = Json.parseToJsonElement(WorkoutPlanning.context(state, minutes)).jsonObject
        val equipment = state.equipment.filter { it.gymId == state.selectedGymId && !it.archived }
        return buildJsonObject {
            base.forEach { (key, value) -> put(key, value) }
            // Questions may discuss cardio equipment, although duration logging remains unavailable.
            put("equipment", json.encodeToJsonElement(equipment))
            put("exercises", json.encodeToJsonElement(state.exercises.filter { e -> equipment.any { e.id in GymDomain.exerciseIds(it) } }))
            put("inventoryScope", "Confirmed saved records only; the gym may contain equipment that has not been recorded.")
            state.draft?.let { draft -> putJsonObject("activeWorkout") {
                put("name", state.routines.first { it.id == draft.routineId }.name)
                put("exercises", buildJsonArray { draft.items.forEach { item -> addJsonObject {
                    put("equipmentId", item.equipmentId); put("equipmentName", item.equipmentName)
                    put("exerciseId", item.exerciseId); put("exerciseName", item.exerciseName)
                } } })
            } }
        }.toString().also { require(it.length <= 65_000) { "Gym context is too large for questions. Your training data was preserved." } }
    }

    fun parse(response: String, state: GymState, minutes: Int?): WorkoutProposal =
        WorkoutPlanning.parse(response, state, minutes).also {
            require(it.items.isEmpty() && it.estimatedMinutes == 0) {
                "The assistant returned a workout instead of an answer. Nothing was changed; ask again."
            }
        }
}
