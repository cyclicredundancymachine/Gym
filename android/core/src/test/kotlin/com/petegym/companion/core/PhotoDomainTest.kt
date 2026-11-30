package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PhotoDomainTest {
    private val box = PhotoBox(0.1f, 0.2f, 0.3f, 0.4f)
    private val now = "2026-11-23T03:00:00Z"

    @Test fun DAT03_v1MigrationPreservesHistoryIdsAndDoesNotRewriteOriginal() {
        var old = GymDomain.addGym(GymState(schemaVersion = 1), "Gym", "Address")
        old = GymDomain.addEquipment(old, "Machine", "Press", LoadScale.LEVEL)
        old = GymDomain.createRoutine(old, "Routine")
        old = old.copy(draft = old.draft!!.copy(startedAt = now))
        old = GymDomain.addToSession(old, old.equipment.single().id, true)
        val item = old.draft!!.items.single(); val set = item.sets.first()
        old = GymDomain.updateSet(old, item.id, set.id, "0", "10")
        old = GymDomain.checkSet(old, item.id, set.id, true, "2026-11-23T03:01:00Z")
        old = GymDomain.finish(old, "2026-11-23T03:10:00Z")
        val codec = Json { encodeDefaults = true }
        val original = codec.encodeToString(old)
        val migrated = GymDomain.migrate(Json.decodeFromString<GymState>(original))
        assertEquals(1, old.schemaVersion)
        assertEquals(3, migrated.schemaVersion)
        assertEquals(old.copy(schemaVersion = 3), migrated)
        assertEquals(original, codec.encodeToString(old))
        assertEquals(old.sessions.single().completed.single().id, migrated.sessions.single().completed.single().id)
        assertEquals("0", migrated.sessions.single().completed.single().load)
        assertThrows(IllegalArgumentException::class.java) { GymDomain.migrate(old.copy(schemaVersion = 4)) }
    }

    @Test fun AT08_multipleMachinesPerPhotoStayPendingUntilExplicitConfirmation() {
        var state = imported()
        val photo = state.photos.single()
        state = PhotoDomain.propose(state, photo.id, listOf(
            CandidateSuggestion("Press A", "Press", "", box),
            CandidateSuggestion("Press B", "Press", "Show the nameplate", PhotoBox(0.5f, 0f, 0.5f, 1f)),
        ))
        assertTrue(state.equipment.isEmpty())
        assertTrue(state.regions.isEmpty())
        assertTrue(state.candidates.all { it.state == CandidateState.PENDING })
        val pending = state.candidates.last()
        assertEquals(state, PhotoDomain.resolveLater(state, pending.id))
        state = PhotoDomain.confirm(state, state.candidates.first().id, "Press A", "Press", LoadScale.LEVEL)
        assertEquals(1, state.equipment.size)
        assertEquals(LoadScale.LEVEL, state.equipment.single().scale)
        assertEquals(photo.area, state.equipment.single().area)
        assertEquals(pending, state.candidates.last())
        assertEquals(box, state.regions.single().box)
        assertTrue(photo.sample)
        state = PhotoDomain.confirm(state, pending.id, "Press B", "Press", LoadScale.KG)
        assertEquals(2, state.equipment.size)
        assertNotEquals(state.equipment.first().id, state.equipment.last().id)
        assertEquals(2, state.regions.size)
        assertEquals(1, state.exercises.size)
    }

    @Test fun AT02_explicitDuplicateLinkKeepsExistingUnitsNamesAndStableIdentity() {
        var state = imported()
        state = GymDomain.addEquipment(state, "Original machine", "Original exercise", LoadScale.LB, "Keep note", "Keep area")
        val original = state.equipment.single()
        state = PhotoDomain.propose(state, state.photos.single().id, listOf(CandidateSuggestion("AI label", "AI exercise", "Same machine?", box)))
        val candidate = state.candidates.single()
        state = PhotoDomain.confirm(state, candidate.id, "Different label", "Different exercise", LoadScale.KG, original.id)
        assertEquals(listOf(original), state.equipment)
        assertEquals(original.id, state.regions.single().equipmentId)
        assertEquals(original.id, state.candidates.single().equipmentId)
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.confirm(state, candidate.id, "Again", "Again", LoadScale.KG) }
    }

    @Test fun confirmedLevelMachineAcceptsBodyweightLevelZeroWithoutMassConversion() {
        var state = imported()
        state = PhotoDomain.propose(state, state.photos.single().id, listOf(CandidateSuggestion("Station", "Bodyweight movement", "", box)))
        state = PhotoDomain.confirm(state, state.candidates.single().id, "Station", "Bodyweight movement", LoadScale.LEVEL)
        val machine = state.equipment.single()
        state = GymDomain.createRoutine(state, "Routine")
        state = state.copy(draft = state.draft!!.copy(startedAt = now))
        state = GymDomain.addToSession(state, machine.id, true)
        val item = state.draft!!.items.single(); val set = item.sets.first()
        state = GymDomain.updateSet(state, item.id, set.id, "0", "12")
        state = GymDomain.checkSet(state, item.id, set.id, true, "2026-11-23T03:01:00Z")
        state = GymDomain.finish(state, "2026-11-23T03:10:00Z")
        val completed = state.sessions.single().completed.single()
        assertEquals(machine.id, completed.equipmentId)
        assertEquals(LoadScale.LEVEL, completed.scale)
        assertEquals("0", completed.load)
    }

    @Test fun AT08_ignoredItemsNeverBecomeInventoryAndInvalidCoordinatesFail() {
        var state = imported()
        for (invalid in listOf(PhotoBox(-0.1f, 0f, 1f, 1f), PhotoBox(0.9f, 0f, 0.2f, 1f),
            PhotoBox(0f, 0f, 0f, 1f), PhotoBox(0f, Float.NaN, 1f, 1f), PhotoBox(0f, 0f, 1f, Float.POSITIVE_INFINITY))) {
            assertThrows(IllegalArgumentException::class.java) { PhotoDomain.propose(state, state.photos.single().id,
                listOf(CandidateSuggestion("Machine", "Exercise", "", invalid))) }
        }
        state = PhotoDomain.propose(state, state.photos.single().id, listOf(CandidateSuggestion("", "", "Show the handles", box)))
        state = PhotoDomain.ignore(state, state.candidates.single().id)
        assertEquals(CandidateState.IGNORED, state.candidates.single().state)
        assertTrue(state.equipment.isEmpty()); assertTrue(state.regions.isEmpty())
    }

    @Test fun AT07_archivedAndOtherGymsCannotReceivePhotoChangesOrDuplicateLinks() {
        var state = imported()
        val gymId = state.selectedGymId!!; val photo = state.photos.single()
        state = PhotoDomain.propose(state, photo.id, listOf(CandidateSuggestion("Machine", "Exercise", "", box)))
        val candidate = state.candidates.single()
        state = GymDomain.addGym(state, "Other gym", "Other address")
        state = GymDomain.addEquipment(state, "Other machine", "Exercise", LoadScale.KG)
        val otherMachine = state.equipment.single()
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.importPhoto(state, photo.copy(id = "different-photo")) }
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.propose(state, photo.id, emptyList()) }
        state = GymDomain.selectGym(state, gymId)
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.confirm(state, candidate.id, "Machine", "Exercise", LoadScale.KG, otherMachine.id) }
        state = GymDomain.archiveGym(state, gymId, true)
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.ignore(state, candidate.id) }
        assertEquals(photo, state.photos.single())
        val invalid = state.copy(candidates = state.candidates.map { it.copy(photoId = "missing") })
        assertThrows(IllegalArgumentException::class.java) { GymDomain.validate(invalid) }
    }

    @Test fun AI07_analysisRejectsUnknownFieldsQuotedCoordinatesAndOutOfBounds() {
        val valid = """{"candidates":[{"name":"Press","exerciseName":"Press","question":"","box":{"x":0.1,"y":0.2,"width":0.3,"height":0.4}}]}"""
        assertEquals(box, PhotoDomain.parseAnalysis(valid).single().box)
        assertEquals(emptyList<CandidateSuggestion>(), PhotoDomain.parseAnalysis("""{"candidates":[]}"""))
        for (invalid in listOf(valid.replace("\"x\":0.1", "\"x\":\"0.1\""),
            valid.replace("\"x\":0.1", "\"x\":0.9"), valid.replace("\"question\":\"\"", "\"question\":\"\",\"equipmentId\":\"invented\""),
            valid.replace("\"candidates\":", "\"confidence\":0.9,\"candidates\":"))) {
            assertThrows(IllegalArgumentException::class.java) { PhotoDomain.parseAnalysis(invalid) }
        }
    }

    @Test fun samplePhotoCannotEnterRealGymInventory() {
        val real = GymDomain.addGym(GymState(), "Real gym", "Address")
        val photo = imported().photos.single().copy(gymId = real.selectedGymId!!)
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.importPhoto(real, photo) }
        val sample = real.copy(gyms = real.gyms.map { it.copy(sample = true) })
        assertEquals(photo, PhotoDomain.importPhoto(sample, photo).photos.single())
    }

    @Test fun multifunctionProposalRoundTripsAndOnlyCheckedMovementsShareOneMachine() {
        val row = PhotoExerciseSuggestion("Seated cable row", "Low pulley and row handle")
        val curl = PhotoExerciseSuggestion("Cable curl", "Low pulley and suitable handle")
        val unverified = PhotoExerciseSuggestion("Standing cable leg curl", "Verify ankle cuff is available")
        var state = imported()
        val photo = state.photos.single()
        state = PhotoDomain.propose(state, photo.id, listOf(CandidateSuggestion("Cable station", row.exerciseName, "", box, listOf(curl, unverified))))
        state = Json.decodeFromString(Json.encodeToString(state))
        assertTrue(state.exercises.isEmpty())
        assertEquals(listOf(curl, unverified), state.candidates.single().additionalExercises)
        state = PhotoDomain.confirm(state, state.candidates.single().id, "Cable station", row.exerciseName, LoadScale.KG, additionalExercises = listOf(curl))
        state = Json.decodeFromString(Json.encodeToString(state))
        val machine = state.equipment.single()
        assertEquals(setOf(row.exerciseName, curl.exerciseName), state.exercises.filter { it.id in GymDomain.exerciseIds(machine) }.map { it.name }.toSet())
        assertFalse(state.exercises.any { it.name == unverified.exerciseName })
        assertEquals(curl.requirements, machine.exerciseSetups[state.exercises.first { it.name == curl.exerciseName }.id])
        assertEquals(photo, state.photos.single())
        assertEquals(machine.id, state.regions.single().equipmentId)
        assertTrue(WorkoutPlanning.context(state, null).contains(curl.requirements))
    }

    @Test fun explicitCapabilitiesOnExistingMachinePreserveTrainingAndUnrelatedRecords() {
        var state = imported()
        state = GymDomain.addEquipment(state, "Recorded cable", "Seated cable row", LoadScale.KG, "Keep my notes", "Keep area")
        state = GymDomain.setEquipmentWorkoutNotes(state, state.equipment.single().id, "Keep my workout reminder")
        val original = state.equipment.single()
        state = GymDomain.createRoutine(state, "Recorded workout")
        state = state.copy(draft = state.draft!!.copy(startedAt = now))
        state = GymDomain.addToSession(state, original.id, true)
        val item = state.draft!!.items.single()
        state = GymDomain.updateSet(state, item.id, item.sets.first().id, "25", "10")
        state = GymDomain.checkSet(state, item.id, item.sets.first().id, true, now)
        state = GymDomain.finish(state, "2026-11-23T03:10:00Z")
        val before = state
        val extra = PhotoExerciseSuggestion("Triceps pushdown", "Verify high pulley and rope/bar")
        state = PhotoDomain.propose(state, state.photos.single().id, listOf(CandidateSuggestion("New AI name", "Cable curl", "", box, listOf(extra))))
        state = PhotoDomain.confirm(state, state.candidates.single().id, "Do not rename", "Do not replace", LoadScale.LB, original.id, listOf(extra))
        val updated = state.equipment.single()
        assertEquals(original.copy(additionalExerciseIds = updated.additionalExerciseIds, exerciseSetups = updated.exerciseSetups), updated)
        assertTrue(updated.notes.startsWith("Keep my notes"))
        assertEquals(extra.requirements, updated.exerciseSetups[state.exercises.first { it.name == extra.exerciseName }.id])
        assertEquals(before.sessions, state.sessions)
        assertEquals(before.routines, state.routines)
        assertEquals(before.photos, state.photos)
        assertEquals(before.draft, state.draft)
        assertEquals(2, GymDomain.exerciseIds(updated).size)
        assertEquals("25", GymDomain.previous(state, original.id, original.exerciseId).single().load)
        assertTrue(GymDomain.previous(state, original.id, updated.additionalExerciseIds.single()).isEmpty())
    }

    @Test fun analysisParsesBoundedCapabilitiesAndRejectsMalformedSuggestions() {
        val valid = """{"candidates":[{"name":"Cable station","exerciseName":"Seated cable row","question":"","additionalExercises":[{"exerciseName":"Cable curl","requirements":"Verify handle"}],"box":{"x":0.1,"y":0.2,"width":0.3,"height":0.4}}]}"""
        assertEquals(listOf(PhotoExerciseSuggestion("Cable curl", "Verify handle")), PhotoDomain.parseAnalysis(valid).single().additionalExercises)
        for (invalid in listOf(valid.replace("\"Cable curl\"", "\"\""), valid.replace("\"Verify handle\"", "42"),
            valid.replace("\"requirements\":", "\"invented\":true,\"requirements\":"),
            valid.replace("\"additionalExercises\":[", "\"additionalExercises\":null,\"unknown\":["))) {
            assertThrows(IllegalArgumentException::class.java) { PhotoDomain.parseAnalysis(invalid) }
        }
        val tooMany = List(31) { PhotoExerciseSuggestion("Movement $it") }
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.propose(imported(), "photo", listOf(CandidateSuggestion("Machine", "Row", "", box, tooMany))) }
        val duplicates = listOf(PhotoExerciseSuggestion("Curl"), PhotoExerciseSuggestion(" curl "))
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.propose(imported(), "photo", listOf(CandidateSuggestion("Machine", "Row", "", box, duplicates))) }
    }

    @Test fun legacyPhotoRecordsAndQueueResultsStillDecodeWithoutNewFields() {
        val candidate = """{"id":"old","gymId":"gym","photoId":"photo","name":"Cable","exerciseName":"Row","question":"","box":{"x":0.1,"y":0.2,"width":0.3,"height":0.4}}"""
        assertTrue(Json.decodeFromString<PhotoCandidate>(candidate).additionalExercises.isEmpty())
        assertTrue(Json.decodeFromString<PhotoAnalysisJob>("""{"photoId":"photo","automatic":false}""").previousCandidateIds.isEmpty())
    }

    private fun imported(): GymState {
        val state = GymDomain.addGym(GymState(), "Gym", "Address").let {
            it.copy(gyms = it.gyms.map { gym -> gym.copy(sample = true) })
        }
        val hash = "a".repeat(64)
        return PhotoDomain.importPhoto(state, PhotoAsset("photo", state.selectedGymId!!, "media-$hash.jpg", hash,
            "image/jpeg", 4000, 3000, "2F rear windows", now, true))
    }
}
