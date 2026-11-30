package com.petegym.companion.core

/** Legacy setup blocks remain saved verbatim. Read them by movement without rewriting old records. */
object EquipmentNotes {
    private val header = Regex("^Exercise setup: (.+?) — (.*)$")
    private data class Legacy(val personal: String, val setups: Map<String, String>)
    private fun legacy(notes: String): Legacy {
        val personal = mutableListOf<String>()
        val setups = linkedMapOf<String, MutableList<String>>()
        var current: MutableList<String>? = null
        notes.lines().forEach { line ->
            val match = header.matchEntire(line)
            if (match != null) {
                val key = match.groupValues[1].trim().lowercase()
                current = setups.getOrPut(key) { mutableListOf() }
                current!!.add(match.groupValues[2])
            } else if (current == null) personal.add(line) else current!!.add(line)
        }
        return Legacy(personal.joinToString("\n").trimEnd(), setups.mapValues { it.value.joinToString("\n").trimEnd() })
    }
    fun personal(machine: Equipment): String = machine.workoutNotes ?: legacy(machine.notes).personal
    fun setup(machine: Equipment, exerciseId: String, exerciseName: String): String =
        machine.exerciseSetups[exerciseId] ?: legacy(machine.notes).setups[exerciseName.trim().lowercase()].orEmpty()
    fun workoutSetup(item: SessionItem, machine: Equipment?): String =
        legacy(item.notes).setups[item.exerciseName.trim().lowercase()]
            ?: machine?.let { setup(it, item.exerciseId, item.exerciseName) }.orEmpty()
    fun snapshot(machine: Equipment, exercise: Exercise): String = listOf(
        personal(machine), setup(machine, exercise.id, exercise.name).takeIf { it.isNotBlank() }
            ?.let { "Exercise setup: ${exercise.name} — $it" }.orEmpty()
    ).filter { it.isNotBlank() }.joinToString("\n")
}
