package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class EllipticalLoggingTest {
    private val start = "2026-12-02T08:00:00Z"
    private val end = "2026-12-02T09:00:00Z"
    private fun fixture(): GymState {
        var s = GymDomain.addGym(GymState(), "Fixture", "Synthetic")
        s = GymDomain.addEquipment(s, "Elliptical 1", "Elliptical", LoadScale.LEVEL)
        s = GymDomain.createRoutine(s, "Time")
        s = s.copy(draft = s.draft!!.copy(startedAt = start))
        return GymDomain.addToSession(s, s.equipment.single().id, true)
    }

    @Test fun durationOnlyCompletesRoundTripsAndKeepsStrengthFieldsEmpty() {
        var s = fixture()
        val item = s.draft!!.items.single(); val row = item.sets.single()
        assertTrue(item.durationOnly)
        assertThrows(IllegalArgumentException::class.java) { GymDomain.checkSet(s, item.id, row.id, true, start) }
        assertThrows(IllegalArgumentException::class.java) { GymDomain.updateSet(s, item.id, row.id, "0", "45") }
        s = GymDomain.updateDuration(s, item.id, row.id, 1275)
        val before = s
        s = GymDomain.checkSet(s, item.id, row.id, true, end)
        s = RestTimers.afterCheck(before, s, item.id, row.id, true, 1, 0)
        assertNull(s.rest)
        val checked = s
        assertThrows(IllegalArgumentException::class.java) { GymDomain.updateDuration(checked, item.id, row.id, 60) }
        s = GymDomain.finish(s, end)
        val json = Json { encodeDefaults = true }
        s = Json.decodeFromString<GymState>(json.encodeToString(s)).also(GymDomain::validate)
        val result = s.sessions.single().completed.single()
        assertEquals(1275, result.durationSeconds); assertEquals("", result.load); assertEquals("", result.reps)
        val history = s.sessions
        s = GymDomain.startRoutine(s, s.routines.single().id, end)
        assertTrue(s.draft!!.items.single().durationOnly)
        assertNull(s.draft!!.items.single().sets.single().durationSeconds)
        assertEquals(history, s.sessions)
        assertEquals(1275, GymDomain.previous(s, item.equipmentId, item.exerciseId).single().durationSeconds)
    }

    @Test fun checkedDurationCannotBeForgedOrSilentlyChanged() {
        val s = fixture(); val item = s.draft!!.items.single(); val row = item.sets.single()
        listOf(0, -1, 86_401).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) { GymDomain.updateDuration(s, item.id, row.id, invalid) }
        }
        val completed = GymDomain.finish(GymDomain.checkSet(GymDomain.updateDuration(s, item.id, row.id, 900), item.id, row.id, true, end), end)
        assertThrows(IllegalArgumentException::class.java) { GymDomain.validate(completed.copy(sessions = completed.sessions.map { session -> session.copy(completed = session.completed.map { it.copy(durationSeconds = 901) }) })) }
        val checked = GymDomain.checkSet(GymDomain.updateDuration(s, item.id, row.id, 900), item.id, row.id, true, end)
        assertThrows(IllegalArgumentException::class.java) { GymDomain.validate(checked.copy(rest = RestTimer("t", checked.draft!!.id, item.id, row.id, RestKind.BETWEEN_SETS, RestMode.RUNNING, 60000, 60000, 0))) }
    }

    @Test fun parserSupportsMinutesAndSecondsWithoutAllowingZeroOrOverflow() {
        assertNull(EllipticalLogging.parse("")); assertEquals(1200, EllipticalLogging.parse("20"))
        assertEquals(1275, EllipticalLogging.parse("21:15")); assertEquals("21:15", EllipticalLogging.format(1275))
        listOf("0", "00:00", "1:60", "-1", "1.5", "99999999999", "1440:01", "1:2").forEach {
            assertThrows(IllegalArgumentException::class.java) { EllipticalLogging.parse(it) }
        }
    }

    @Test fun onlyEllipticalIsEnabledInTheCardioCatalogueAndAiCannotUseStrengthFields() {
        var s = fixture(); s = GymDomain.discardDraft(s); s = GymDomain.createRoutine(s, "Another")
        val choice = ExercisePicker.choices(s).first { it.name == "Elliptical" }
        assertTrue(choice.loggingSupported)
        assertFalse(ExercisePicker.choices(s).first { it.name == "Treadmill" }.loggingSupported)
        s = ExercisePicker.add(s, choice, s.equipment.single().id, false)
        assertTrue(s.draft!!.items.single().durationOnly)
        val ready = GymDomain.discardDraft(s)
        assertThrows(IllegalArgumentException::class.java) { WorkoutPlanning.validate(WorkoutProposal("Exercise", "Routine", 20, listOf(PlannedMachine(ready.equipment.single().id, 3, 12, "Elliptical"))), ready, 30) }
    }

    @Test fun legacyDraftWithEnteredValuesIsPreservedAndUntouchedLegacyDraftCanSwitch() {
        val s = fixture()
        val legacy = s.copy(draft = s.draft!!.copy(items = s.draft.items.map { it.copy(durationOnly = false, sets = it.sets.map { row -> row.copy(load = "4", reps = "10") }) }))
        val json = Json { encodeDefaults = true }
        val loaded = GymDomain.migrate(Json.decodeFromString<GymState>(json.encodeToString(legacy)))
        assertEquals(legacy, loaded)
        assertThrows(IllegalArgumentException::class.java) { GymDomain.useEllipticalTime(loaded, loaded.draft!!.items.single().id) }
        val item = loaded.draft!!.items.single()
        val empty = GymDomain.updateSet(loaded, item.id, item.sets.single().id, "", "")
        assertTrue(GymDomain.useEllipticalTime(empty, item.id).draft!!.items.single().durationOnly)
    }

    @Test fun unitCorrectionCanUpdateUntouchedDraftButNeverReinterpretsEnteredValues() {
        var s = GymDomain.addEquipment(GymDomain.addGym(GymState(), "Fixture", "Synthetic"), "Press", "Press", LoadScale.LB)
        s = GymDomain.addToSession(GymDomain.createRoutine(s, "Routine"), s.equipment.single().id, true)
        val machine = s.equipment.single(); val item = s.draft!!.items.single()
        assertTrue(GymDomain.canChangeEquipmentScale(s, machine.id))
        val targets = s.routines.single().items.single().sets
        s = GymDomain.updateEquipment(s, machine.id, machine.name, "", "", LoadScale.KG)
        assertEquals(LoadScale.KG, s.draft!!.items.single().scale)
        assertEquals(targets, s.routines.single().items.single().sets)
        assertEquals(LoadScale.LB, s.routines.single().items.single().loadScale)
        s = GymDomain.updateSet(s, item.id, item.sets.first().id, "10", "")
        assertFalse(GymDomain.canChangeEquipmentScale(s, machine.id))
        val typed = s
        assertThrows(IllegalArgumentException::class.java) { GymDomain.updateEquipment(typed, machine.id, machine.name, "", "", LoadScale.LEVEL) }
        assertEquals("10", typed.draft!!.items.single().sets.first().load)
    }

    @Test fun screenshotNeedsConfirmationAndRoundTripsIndependentlyOfWorkoutData() {
        val s = fixture()
        val reading = EllipticalResults.parse("""{"activity":"Elliptical","displayedDate":"Today","device":"Fixture watch","values":{"duration":"21:15","energy":"123","distance":"1.2 km","peak":"30% / 6 min"}}""")
        assertEquals("", reading.workoutDate) // never turn Today into an inferred calendar date
        assertTrue(s.ellipticalResults.isEmpty())
        val result = EllipticalResult("ref", end, "a".repeat(64), "fixture-model", reading)
        val saved = EllipticalResults.save(s, result)
        assertEquals(s.draft, saved.draft); assertEquals(s.sessions, saved.sessions); assertEquals(s.photos, saved.photos)
        val loaded = Json.decodeFromString<GymState>(Json.encodeToString(saved)).also(GymDomain::validate)
        assertEquals(result, EllipticalResults.latest(loaded))
        val otherGym = GymDomain.addGym(GymDomain.discardDraft(loaded), "Another gym", "Elsewhere")
        assertEquals(result, EllipticalResults.latest(otherGym))
        val newer = result.copy(id = "new", savedAt = "2026-12-03T09:00:00Z", reading = reading.copy(workoutDate = "2026-11-01"))
        assertEquals(newer, EllipticalResults.latest(EllipticalResults.save(otherGym, newer)))
    }

    @Test fun screenshotRejectsUnsupportedActivityDatesUnknownFieldsAndInvalidProvenance() {
        val s = fixture(); val reading = EllipticalReading(values = mapOf("duration" to "10:00"))
        listOf(reading.copy(activity = "Running"), reading.copy(workoutDate = "Today"), reading.copy(workoutDate = "2026-02-30"),
            reading.copy(values = mapOf("overlay" to "99")), reading.copy(values = emptyMap()), reading.copy(values = mapOf("duration" to "0"))).forEach {
            assertThrows(IllegalArgumentException::class.java) { EllipticalResults.validateReading(it) }
        }
        assertThrows(IllegalArgumentException::class.java) { EllipticalResults.save(s, EllipticalResult("x", end, "bad", "fixture", reading)) }
        assertThrows(Exception::class.java) { EllipticalResults.parse("""{"activity":"Elliptical","values":{"duration":"10"},"commands":["finish"]}""") }
    }
}
