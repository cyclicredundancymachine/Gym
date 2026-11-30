package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class PhotoMatchingTest {
    private val box = PhotoBox(.1f, .1f, .4f, .7f)
    private val targetBox = PhotoBox(.5f, .2f, .4f, .6f)
    private val now = "2026-11-25T00:00:00Z"

    private fun addPhoto(state: GymState, id: String, area: String = "Main room", importedAt: String = now): GymState {
        val hash = "a".repeat(64)
        return PhotoDomain.importPhoto(state, PhotoAsset(id, state.selectedGymId!!, "media-$hash.jpg", hash,
            "image/jpeg", 1200, 1600, area, importedAt, false))
    }

    private fun pendingPair(): GymState {
        var state = GymDomain.addGym(GymState(), "Main gym", "Synthetic address")
        state = addPhoto(addPhoto(state, "earlier"), "new")
        return PhotoDomain.propose(state, "earlier", listOf(CandidateSuggestion("Cable station", "Seated cable row", "", box)))
    }

    private fun confirmedPair(): GymState {
        val state = pendingPair()
        return PhotoDomain.confirm(state, state.candidates.single().id, "Recorded cable", "Seated cable row", LoadScale.KG)
    }

    @Test fun modelKeysAreBoundToActualSuppliedViewsAndCannotSupplyEquipmentIds() {
        val state = confirmedPair()
        val ref = PhotoMatching.references(state, "new").single()
        val valid = """{"candidates":[{"name":"Cable station","exerciseName":"Seated cable row","question":"","additionalExercises":[],"matchReferenceKey":"${ref.key}","matchReason":"Same frame and nearby pillar; compare the seat","box":{"x":0.5,"y":0.2,"width":0.4,"height":0.6}}]}"""
        val parsed = PhotoDomain.parseAnalysis(valid, listOf(ref)).single()
        assertEquals(ref.suggestion("Same frame and nearby pillar; compare the seat"), parsed.possibleMatch)
        for (bad in listOf(valid.replace(ref.key, "invented"), valid.replace(ref.key, ""),
            valid.replace("\"question\":\"\"", "\"question\":\"\",\"equipmentId\":\"invented\""),
            valid.replace("Same frame and nearby pillar; compare the seat", "x".repeat(501)))) {
            assertThrows(IllegalArgumentException::class.java) { PhotoDomain.parseAnalysis(bad, listOf(ref)) }
        }
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.parseAnalysis(valid) }
        val noMatch = valid.replace(ref.key, "").replace("Same frame and nearby pillar; compare the seat", "")
        assertNull(PhotoDomain.parseAnalysis(noMatch).single().possibleMatch)
    }

    @Test fun proposedVisualMatchDoesNothingUntilExplicitConfirmationAndPreservesTraining() {
        var state = confirmedPair()
        val machine = state.equipment.single()
        state = GymDomain.updateEquipment(state, machine.id, machine.name, "My notes\n\nKeep spacing", "My area", machine.scale)
        state = GymDomain.createRoutine(state, "Recorded routine")
        state = state.copy(draft = state.draft!!.copy(startedAt = now))
        state = GymDomain.addToSession(state, machine.id, true)
        val item = state.draft!!.items.single(); val set = item.sets.first()
        state = GymDomain.updateSet(state, item.id, set.id, "35", "8")
        state = GymDomain.checkSet(state, item.id, set.id, true, now)
        state = GymDomain.finish(state, "2026-11-25T00:10:00Z")
        state = GymDomain.startRoutine(state, state.routines.single().id, "2026-11-25T01:00:00Z")
        val before = state
        val reference = PhotoMatching.references(state, "new").single()
        state = PhotoDomain.propose(state, "new", listOf(CandidateSuggestion("AI label", "Cable curl", "", targetBox,
            possibleMatch = reference.suggestion("Distinctive frame and pillar"))))
        assertEquals(before.equipment, state.equipment)
        assertEquals(before.regions, state.regions)
        assertEquals(before.routines, state.routines)
        val candidate = state.candidates.last()
        assertEquals(CandidateState.PENDING, candidate.state)
        state = Json.decodeFromString(Json.encodeToString(state))
        state = PhotoDomain.confirmSuggestedMatch(state, candidate.id)
        assertEquals(before.equipment, state.equipment)
        assertEquals(before.routines, state.routines)
        assertEquals(before.sessions, state.sessions)
        assertEquals(before.draft, state.draft)
        assertEquals(before.rest, state.rest)
        assertEquals(before.photos, state.photos)
        assertEquals(2, state.regions.size)
        assertEquals(machine.id, state.candidates.last().equipmentId)
        assertEquals(1, state.equipment.size)
        assertEquals("35", GymDomain.previous(state, machine.id, machine.exerciseId).single().load)
    }

    @Test fun overlappingUnconfirmedPhotosResolveToOneMachineAfterEarlierReview() {
        var state = pendingPair()
        val earlierId = state.candidates.single().id
        val ref = PhotoMatching.references(state, "new").single()
        assertEquals(earlierId, ref.candidateId)
        state = PhotoDomain.propose(state, "new", listOf(CandidateSuggestion("Another angle", "Row", "", targetBox,
            possibleMatch = ref.suggestion("Same frame at another angle"))))
        val laterId = state.candidates.last().id
        assertThrows(IllegalArgumentException::class.java) { PhotoDomain.confirmSuggestedMatch(state, laterId) }
        state = PhotoDomain.confirm(state, earlierId, "My cable station", "Seated cable row", LoadScale.LB)
        val resolved = PhotoMatching.resolve(state, state.selectedGymId!!, state.candidates.last().possibleMatch!!)!!
        assertEquals(state.equipment.single().id, resolved.equipment!!.id)
        state = PhotoDomain.confirmSuggestedMatch(state, laterId)
        assertEquals(1, state.equipment.size)
        assertEquals(2, state.regions.size)
        assertEquals(1, state.candidates.map { it.equipmentId }.distinct().size)
    }

    @Test fun rejectingAPossibleMatchCreatesADistinctMachineWithoutMergingPriorTraining() {
        var state = confirmedPair()
        val original = state.equipment.single()
        val ref = PhotoMatching.references(state, "new").single()
        state = PhotoDomain.propose(state, "new", listOf(CandidateSuggestion("Different cable model", "Row", "", targetBox,
            possibleMatch = ref.suggestion("A possible but uncertain match"))))
        state = PhotoDomain.confirm(state, state.candidates.last().id, "Different cable model", "Cable row", LoadScale.LB)
        assertEquals(original, state.equipment.first())
        assertEquals(2, state.equipment.size)
        assertNotEquals(original.id, state.candidates.last().equipmentId)
        assertEquals(original.id, state.regions.first().equipmentId)
    }

    @Test fun ignoredDeletedAndRemovedReferencesCannotBeLinkedAndDoNotBreakSavedTraining() {
        val pending = pendingPair()
        val pendingRef = PhotoMatching.references(pending, "new").single()
        val ignored = PhotoDomain.ignore(pending, pending.candidates.single().id)
        assertNull(PhotoMatching.resolve(ignored, ignored.selectedGymId!!, pendingRef.suggestion("Same frame")))
        for (kind in listOf("deleted", "removed")) {
            var state = confirmedPair()
            val ref = PhotoMatching.references(state, "new").single()
            state = PhotoDomain.propose(state, "new", listOf(CandidateSuggestion("Cable", "Row", "", targetBox,
                possibleMatch = ref.suggestion("Compare frame"))))
            val id = state.candidates.last().id
            state = if (kind == "deleted") PhotoDomain.deletePhoto(state, "earlier")
                else GymDomain.removeEquipment(state, state.equipment.single().id)
            state = Json.decodeFromString(Json.encodeToString(state))
            GymDomain.validate(state)
            assertNull(PhotoMatching.resolve(state, state.selectedGymId!!, state.candidates.last().possibleMatch!!))
            assertThrows(IllegalArgumentException::class.java) { PhotoDomain.confirmSuggestedMatch(state, id) }
            assertEquals(1, state.equipment.size)
        }
    }

    @Test fun staleOrForeignAnalysisEvidenceDegradesToUnmatchedProposal() {
        var state = confirmedPair()
        val mainGym = state.selectedGymId!!
        val old = PhotoMatching.references(state, "new").single()
        val stale = PhotoDomain.deletePhoto(state, "earlier")
        val staleResult = PhotoDomain.propose(stale, "new", listOf(CandidateSuggestion("Cable", "Row", "", targetBox,
            possibleMatch = old.suggestion("Reference removed during inference"))))
        assertNull(staleResult.candidates.single().possibleMatch)
        state = GymDomain.addGym(state, "Other gym", "Other address")
        state = addPhoto(state, "foreign")
        state = PhotoDomain.propose(state, "foreign", listOf(CandidateSuggestion("Other machine", "Row", "", box)))
        state = PhotoDomain.confirm(state, state.candidates.last().id, "Other machine", "Row", LoadScale.LB)
        val foreign = PhotoMatchSuggestion("foreign", box, "Wrong gym", equipmentId = state.equipment.last().id)
        state = GymDomain.selectGym(state, mainGym)
        state = PhotoDomain.propose(state, "new", listOf(CandidateSuggestion("Cable", "Row", "", targetBox, possibleMatch = foreign)))
        assertNull(state.candidates.last().possibleMatch)
        assertTrue(PhotoMatching.references(state, "new").none { it.photoId == "foreign" })
    }

    @Test fun referencesAreBoundedDeduplicatedAndExcludeIgnoredRemovedAndOtherGyms() {
        var state = GymDomain.addGym(GymState(), "Gym", "Synthetic address")
        state = addPhoto(addPhoto(state, "source"), "target")
        state = PhotoDomain.propose(state, "source", (1..40).map { CandidateSuggestion("Machine $it", "Movement", "", box) })
        val ids = state.candidates.map { it.id }
        ids.forEach { id -> state = PhotoDomain.confirm(state, id, "Machine $id", "Movement", LoadScale.KG) }
        val removedId = state.equipment.first().id
        state = GymDomain.removeEquipment(state, removedId)
        state = state.copy(regions = state.regions + state.regions.last().copy(id = "other-view-of-same-machine"))
        state = PhotoDomain.propose(state, "source", listOf(CandidateSuggestion("Ignore me", "Movement", "", targetBox)))
        val ignoredId = state.candidates.last().id
        state = PhotoDomain.ignore(state, ignoredId)
        val refs = PhotoMatching.references(state, "target")
        assertEquals(36, refs.size)
        assertEquals(36, refs.map { it.equipmentId }.distinct().size)
        assertTrue(refs.none { it.equipmentId == removedId || it.candidateId == ignoredId })
        assertEquals((1..36).map { "view$it" }, refs.map { it.key })
        assertEquals(10, refs.last().imageNumber)
        val prompt = PhotoMatching.prompt("Gym", state.photos.last(), refs)
        assertTrue(prompt.contains("image 1 ONLY"))
        assertTrue(prompt.contains("\"imageNumber\":10"))
        assertFalse(prompt.contains(refs.first().equipmentId!!))
    }

    @Test fun reanalysisOfTheSameViewReusesItsRegionAndQueuedEvidenceSurvivesRecovery() {
        var state = confirmedPair()
        val ref = PhotoMatching.references(state, "earlier").single()
        val result = PhotoAnalysisJob("earlier", false, AnalysisPhase.SAVING,
            listOf(CandidateSuggestion("Cable", "Row", "", box, possibleMatch = ref.suggestion("Same saved view"))),
            previousCandidateIds = state.candidates.map { it.id })
        val recovered = PhotoAnalysisQueue.recover(Json.decodeFromString(Json.encodeToString(listOf(result)))).single()
        state = PhotoAnalysisQueue.applySavedResult(state, recovered)
        assertEquals(ref.suggestion("Same saved view"), state.candidates.last().possibleMatch)
        state = PhotoDomain.confirmSuggestedMatch(state, state.candidates.last().id)
        assertEquals(1, state.equipment.size)
        assertEquals(1, state.regions.size)
        assertEquals(state, PhotoAnalysisQueue.applySavedResult(state, recovered))
    }
}
