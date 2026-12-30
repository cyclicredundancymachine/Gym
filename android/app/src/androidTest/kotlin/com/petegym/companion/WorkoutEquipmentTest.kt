package com.petegym.companion

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.storage.PrivateTrainingFile
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.WorkflowApp
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WorkoutEquipmentTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var controller: GymController
    private lateinit var folder: File

    @Before fun isolatedWorkout() {
        val base = ApplicationProvider.getApplicationContext<Application>()
        val id = UUID.randomUUID().toString()
        folder = File(base.cacheDir, "workout-equipment-$id").apply { mkdirs() }
        val app = object : Application() {
            init { attachBaseContext(base) }
            override fun getFilesDir() = folder
            override fun getSharedPreferences(name: String, mode: Int) = base.getSharedPreferences("workout-equipment-$id-$name", mode)
        }
        val state = GymDomain.createRoutine(GymDomain.addGym(GymState(), "Fixture gym", "Synthetic address"), "Fixture routine")
        LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).save(state)
        compose.runOnIdle { controller = GymController(app, false); controller.open(null) }
        compose.waitUntil(10_000) { controller.writable && !controller.loading }
        compose.setContent { CompanionTheme { WorkflowApp(controller) } }
        compose.onNodeWithText("Add exercise").performScrollTo().performClick()
    }

    private fun addFromCatalogue(permanent: Boolean) {
        compose.onNodeWithTag(if (permanent) "add_scope_routine" else "add_scope_workout").performClick().assertIsSelected()
        compose.onNodeWithTag("open_full_equipment_list").performClick()
        compose.onNodeWithText("Create custom").performClick()
        compose.onNodeWithTag("equipment_name").performTextInput("New physical machine")
        compose.onNodeWithTag("exercise_name").performTextInput("New movement")
        compose.onNodeWithTag("save_equipment").performClick()
        compose.waitUntil(10_000) { controller.pending == 0 && controller.state.draft?.items?.size == 1 }
        val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
        val machine = saved.equipment.single()
        assertEquals(saved.selectedGymId, machine.gymId)
        assertEquals(machine.id, saved.draft!!.items.single().equipmentId)
        assertEquals(if (permanent) 1 else 0, saved.routines.single().items.size)
        compose.onNodeWithTag("equipment_editor").assertDoesNotExist()
        compose.onNodeWithTag("catalogue_search").assertIsDisplayed()
    }

    @Test fun catalogueAdditionRegistersMachineInGymAndAddsOnlyToToday() = addFromCatalogue(false)
    @Test fun catalogueAdditionCanAlsoUpdateSavedRoutine() = addFromCatalogue(true)

    @Test fun latUnitsIdentifySharedCalfLinkAndCorrectionRegistersSeparateEquipment() {
        compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { s ->
            var added = GymDomain.addEquipment(s, "Calf equipment", "Calf raise", LoadScale.LB)
            val machine = added.equipment.single()
            added = GymDomain.addEquipmentExercise(added, machine.id, "Lat pulldown")
            added = GymDomain.addToSession(added, machine.id, true)
            GymDomain.addToSession(added, machine.id, true, added.exercises.first { it.name == "Lat pulldown" }.id)
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val before = controller.state; val calf = before.draft!!.items.first()
        compose.onAllNodesWithTag("change_workout_units")[1].performScrollTo().performClick()
        compose.onNodeWithText("Units for Lat pulldown").assertExists()
        compose.onNodeWithText("Equipment: Calf equipment").assertExists()
        compose.onNodeWithTag("correct_equipment_from_units").performClick()
        compose.onNodeWithTag("correct_equipment_new").performScrollTo().performClick()
        compose.onNodeWithTag("correct_equipment_name").performScrollTo().performTextInput("Actual lat machine")
        compose.onNodeWithTag("scale_level").performScrollTo().performClick()
        compose.onNodeWithTag("correct_equipment_routine").performScrollTo().performClick()
        compose.onNodeWithTag("confirm_equipment_correction").performClick()
        compose.waitUntil(10_000) { controller.pending == 0 && controller.state.equipment.size == 2 }
        compose.runOnIdle {
            val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
            assertEquals(calf, saved.draft!!.items.first())
            assertEquals("Actual lat machine", saved.draft!!.items.last().equipmentName)
            assertEquals(LoadScale.LEVEL, saved.draft!!.items.last().scale)
            assertEquals(saved.equipment.last().id, saved.routines.single().items.last().equipmentId)
            assertEquals(before.sessions, saved.sessions)
        }
    }

    @Test fun ellipticalTimePersistsWithoutStrengthFieldsOrRestAndPreviousShowsConfirmedReference() {
        compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { s ->
            val added = GymDomain.addEquipment(s, "Fixture elliptical", "Elliptical", LoadScale.LEVEL)
            val timed = GymDomain.addToSession(added, added.equipment.single().id, true)
            EllipticalResults.save(timed, EllipticalResult("fixture-reference", timed.draft!!.startedAt, "a".repeat(64), "fixture-model",
                EllipticalReading(device = "Fixture watch", values = mapOf("duration" to "21:15", "energy" to "123"))))
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val item = controller.state.draft!!.items.single(); val row = item.sets.single()
        val field = compose.onNodeWithTag("duration_${row.id}")
        field.performScrollTo().performTextInput("0")
        compose.onNodeWithText("Enter a duration between 1 second and 24 hours.").assertExists()
        compose.runOnIdle { assertNull(controller.state.draft!!.items.single().sets.single().durationSeconds); assertNull(controller.error) }
        field.performTextReplacement("21:15")
        compose.onNodeWithTag("duration_complete_${row.id}").performScrollTo().performClick()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle {
            val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
            val result = saved.draft!!.items.single().sets.single()
            assertEquals(1275, result.durationSeconds); assertNotNull(result.completedAt)
            assertEquals("", result.load); assertEquals("", result.reps); assertNull(saved.rest)
        }
        compose.onNodeWithTag("elliptical_previous").performScrollTo().performClick()
        compose.onNodeWithText("Latest confirmed screenshot · any elliptical").assertExists()
        compose.onNodeWithText("Energy (kcal): 123").assertExists()
        compose.onNodeWithText("Workout date not specified").assertExists()
    }

    @Test fun workoutUnitCorrectionUpdatesAnUntouchedEntryAndKeepsExistingTargets() {
        compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { s ->
            val added = GymDomain.addEquipment(s, "Fixture press", "Press", LoadScale.LEVEL)
            GymDomain.addToSession(added, added.equipment.single().id, true)
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val targets = controller.state.routines.single().items.single().sets
        compose.onNodeWithTag("change_workout_units").performScrollTo().performClick()
        compose.onNodeWithTag("scale_kg").performScrollTo().performClick()
        compose.onNodeWithTag("save_equipment").performScrollTo().performClick()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle {
            val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
            assertEquals(LoadScale.KG, saved.equipment.single().scale)
            assertEquals(LoadScale.KG, saved.draft!!.items.single().scale)
            assertEquals(targets, saved.routines.single().items.single().sets)
            assertEquals(LoadScale.LEVEL, saved.routines.single().items.single().loadScale)
        }
    }

    @Test fun newMovementUsesExistingPhysicalMachineAndLeavesPrimaryHistoryKeyIntact() {
        compose.runOnIdle { controller.change { GymDomain.addEquipment(it,"Cable station","Cable exercises",LoadScale.LB) } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val original = controller.state.equipment.single()
        compose.onNodeWithText("Create custom").performClick()
        compose.onNodeWithTag("new_machine_movement").performTextInput("Cable squat")
        compose.onNodeWithText("Choose equipment").performClick()
        compose.onNodeWithTag("exercise_equipment_${original.id}").performClick()
        compose.onNodeWithTag("confirm_machine_movement").performClick()
        compose.waitUntil(10_000) { controller.pending == 0 && controller.state.draft!!.items.size == 1 }
        val saved = LiveTrainingStore(PrivateTrainingFile(File(folder,"training-live.json"))).load()!!
        assertEquals(original.id,saved.equipment.single().id)
        assertEquals(original.exerciseId,saved.equipment.single().exerciseId)
        assertEquals("Cable squat",saved.draft!!.items.single().exerciseName)
        assertEquals(original.id,saved.draft!!.items.single().equipmentId)
        assertTrue(saved.sessions.isEmpty())
    }

    @Test fun exercisePickerCombinesSearchBodyCategoryAndGymAvailabilityWithoutDuplicatingMachine() {
        compose.runOnIdle { controller.change { GymDomain.addEquipment(it, "Yellow cable station", "Seated cable row", LoadScale.LB) } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val machine = controller.state.equipment.single()
        compose.onNodeWithTag("exercise_picker_search").performTextInput("row")
        compose.onNodeWithText("Filters (0)").performClick()
        compose.onNodeWithText("Back").performScrollTo().performClick()
        compose.onNodeWithText("Cable").performScrollTo().performClick()
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithTag("exercise_picker_gym_only").performClick().assertIsSelected()
        compose.onNodeWithTag("exercise_choice_seated-row-cable").performScrollTo().performClick()
        compose.waitUntil(10_000) { controller.pending == 0 && controller.state.draft!!.items.size == 1 }
        compose.runOnIdle {
            assertEquals(listOf(machine), controller.state.equipment)
            assertEquals(machine.exerciseId, controller.state.draft!!.items.single().exerciseId)
            assertTrue(controller.state.routines.single().items.isEmpty())
        }
    }

    @Test fun equipmentReminderSurvivesReopenAndNextWorkoutAndOtherSetupTextStaysHidden() {
        compose.runOnIdle { controller.change { s ->
            val added = GymDomain.addEquipment(s, "Cable station", "Seated cable row", LoadScale.LB,
                "Exercise setup: Triceps pushdown — High pulley and rope\nExercise setup: Seated cable row — Low pulley and row handle")
            GymDomain.addToSession(added, added.equipment.single().id, true)
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.onNodeWithText("Close").performClick()
        val before = controller.state.draft
        val machine = controller.state.equipment.single().id
        compose.onNodeWithTag("workout_equipment_notes_$machine").performScrollTo().performTextInput("Start heavier next time.")
        compose.onNodeWithText("Exercise setup").performScrollTo().performClick()
        compose.onNodeWithText("Low pulley and row handle").assertExists()
        compose.onNodeWithText("High pulley and rope", substring = true).assertDoesNotExist()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle {
            assertEquals(before, controller.state.draft)
            controller.open(null)
        }
        compose.waitUntil(10_000) { !controller.loading && controller.writable }
        compose.onNodeWithTag("workout_equipment_notes_$machine").performScrollTo().assertTextContains("Start heavier next time.")
        compose.runOnIdle { controller.change { s ->
            GymDomain.startRoutine(GymDomain.discardDraft(s), s.routines.single().id, s.draft!!.startedAt)
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.onNodeWithTag("workout_equipment_notes_$machine").performScrollTo().assertTextContains("Start heavier next time.")
        assertEquals("Start heavier next time.", LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!.equipment.single().workoutNotes)
    }

    @Test fun askAiLinkKeepsActiveSetsAndTypedQuestionAcrossReturnToWorkout() {
        compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { s ->
            val added = GymDomain.addEquipment(s, "Hack squat machine", "Hack Squat", LoadScale.LB)
            val workout = GymDomain.addToSession(added, added.equipment.single().id, true)
            val item = workout.draft!!.items.single()
            GymDomain.updateSet(workout, item.id, item.sets.first().id, "40", "8")
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val before = controller.state
        val question = "Which machine here supports squats without barbells or dumbbells?"
        compose.onNodeWithTag("ask_ai_during_workout").performScrollTo().performClick()
        compose.onNodeWithTag("assistant_request").performScrollTo().performTextInput(question)
        compose.onNodeWithText("Finish or discard your active workout before preparing another.").assertDoesNotExist()
        compose.onNodeWithTag("return_to_workout").performScrollTo().performClick()
        compose.onNodeWithTag("workout_screen").assertIsDisplayed()
        compose.onNodeWithTag("ask_ai_during_workout").performScrollTo().performClick()
        compose.onNodeWithTag("assistant_request").performScrollTo().assertTextContains(question)
        compose.runOnIdle { assertEquals(before, controller.state); assertTrue(controller.planningTurns.isEmpty()) }
        assertEquals(before, LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load())
    }

    @Test fun zeroRepsFarDownShowsOnlyLocalRepsErrorAndPreservesSavedSets() {
        compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { initial ->
            var s = initial
            repeat(12) { i ->
                s = GymDomain.addEquipment(s, "Fixture machine ${i + 1}", "Movement ${i + 1}", LoadScale.LEVEL)
                s = GymDomain.addToSession(s, s.equipment.last().id, true)
            }
            val item = s.draft!!.items.last()
            GymDomain.updateSet(s, item.id, item.sets.first().id, "0", "8")
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val before = controller.state
        val reps = compose.onNodeWithContentDescription("Movement 12 set 1 repetitions")
        reps.performScrollTo().performTextReplacement("0")
        reps.assertIsDisplayed().assertTextEquals("8")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Whole reps, 1 or more."))
        compose.runOnIdle { assertNull(controller.error); assertEquals(before, controller.state) }
        assertEquals(before, LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load())
        reps.performTextReplacement("8")
        reps.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        reps.performTextReplacement("10")
        compose.waitUntil(10_000) { controller.pending == 0 }
        val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
        assertEquals("10", saved.draft!!.items.last().sets.first().reps)
        assertEquals(before.draft!!.items.dropLast(1), saved.draft!!.items.dropLast(1))
        assertEquals(before.routines, saved.routines)
    }

    @Test fun levelAndMissingRepsErrorsStayAtTheirOwnFieldsAndDoNotStartRest() {
        compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { s ->
            val added = GymDomain.addEquipment(s, "Level machine", "Movement", LoadScale.LEVEL)
            val workout = GymDomain.addToSession(added, added.equipment.single().id, true)
            val item = workout.draft!!.items.single()
            GymDomain.updateSet(workout, item.id, item.sets.first().id, "0", "8")
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val load = compose.onNodeWithContentDescription("Movement set 1 load in level")
        val reps = compose.onNodeWithContentDescription("Movement set 1 repetitions")
        load.performScrollTo().performTextReplacement("0.5")
        load.assertTextEquals("0").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Whole level, 0 or more."))
        load.performTextReplacement("0")
        load.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        reps.performScrollTo().performTextClearance()
        compose.onNodeWithContentDescription("Movement, Level machine, set 1 completed").performScrollTo().performClick().assertIsOff()
        reps.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter reps."))
        compose.runOnIdle {
            assertNull(controller.error); assertNull(controller.state.rest)
            assertTrue(controller.state.draft!!.items.single().sets.all { it.completedAt == null })
        }
    }

    private fun finishPrompt() {
        addFromCatalogue(false)
        compose.onNodeWithText("Close").performClick();compose.onNodeWithText("Close").performClick()
        compose.runOnIdle { controller.change { s ->
            val item=s.draft!!.items.single();val row=item.sets.first()
            GymDomain.checkSet(GymDomain.updateSet(s,item.id,row.id,"10","8"),item.id,row.id,true,s.draft!!.startedAt)
        } }
        compose.waitUntil(10_000){controller.pending==0}
        compose.onNodeWithText("Finish").performClick()
        compose.onNodeWithTag("finish_keep_additions").assertIsDisplayed()
    }
    @Test fun finishCanKeepAddedMachinePermanently() {
        finishPrompt();compose.onNodeWithTag("finish_keep_additions").performClick()
        compose.waitUntil(10_000){controller.pending==0&&controller.state.draft==null}
        compose.runOnIdle {assertEquals(1,controller.state.routines.single().items.size);assertEquals(1,controller.state.sessions.size)}
    }
    @Test fun finishCanCancelThenKeepAdditionForTodayOnly() {
        finishPrompt();compose.onNodeWithText("Keep working out").performClick()
        compose.runOnIdle {assertNotNull(controller.state.draft);assertTrue(controller.state.routines.single().items.isEmpty())}
        compose.onNodeWithText("Finish").performClick();compose.onNodeWithTag("finish_today_only").performClick()
        compose.waitUntil(10_000){controller.pending==0&&controller.state.draft==null}
        compose.runOnIdle {assertTrue(controller.state.routines.single().items.isEmpty());assertEquals(1,controller.state.sessions.size)}
    }

    @Test fun notificationNavigationIsConsumedAndCanBeRequestedAgain() {
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("tab_gym").performClick()
        compose.runOnIdle { controller.openWorkoutFromNotification() }
        compose.onNodeWithTag("workout_screen").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0,controller.workoutNavigation) }
        compose.onNodeWithTag("tab_gym").performClick()
        compose.onNodeWithTag("gym_screen").assertIsDisplayed()
        compose.runOnIdle { controller.openWorkoutFromNotification() }
        compose.onNodeWithTag("workout_screen").assertIsDisplayed()
    }

    @Test fun workoutLocateCanRecordAndReadCurrentAreaWithoutChangingSets() {
        addFromCatalogue(false)
        compose.onNodeWithText("Close").performClick() // Catalogue to workout picker.
        compose.onNodeWithText("Close").performClick()
        val id = controller.state.equipment.single().id
        val before = controller.state.draft
        compose.onNodeWithTag("locate_$id").performScrollTo().performClick()
        compose.onNodeWithText("Floor / area: Not recorded").assertIsDisplayed()
        compose.onNodeWithTag("edit_machine_location").performClick()
        compose.onNodeWithTag("equipment_area").performScrollTo().performTextInput("Upstairs by the windows")
        compose.onNodeWithTag("save_equipment").performClick()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.onNodeWithTag("locate_$id").performScrollTo().performClick()
        compose.onNodeWithText("Floor / area: Upstairs by the windows").assertIsDisplayed()
        compose.runOnIdle { assertEquals(before, controller.state.draft) }
        val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
        assertEquals("Upstairs by the windows", saved.equipment.single().area)
    }

    @Test fun cancelReturnsThroughCatalogueToWorkoutPickerWithoutSaving() {
        compose.onNodeWithTag("open_full_equipment_list").performClick()
        compose.onNodeWithTag("catalogue_search").performTextInput("press")
        compose.onNodeWithText("Create custom").performClick()
        compose.onNodeWithTag("equipment_name").performTextInput("Unsaved machine")
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithTag("catalogue_search").assertIsDisplayed().assertTextContains("press")
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithTag("add_scope_workout").assertIsSelected()
        compose.runOnIdle {
            assertTrue(controller.state.equipment.isEmpty())
            assertTrue(controller.state.draft!!.items.isEmpty())
        }
    }

    @Test fun repeatedSavesKeepSearchFiltersSortAndWorkoutScope() {
        compose.onNodeWithTag("add_scope_routine").performClick()
        compose.onNodeWithTag("open_full_equipment_list").performClick()
        val entry = EquipmentCatalogue.entries.first { it.loggingSupported }
        compose.onNodeWithTag("catalogue_search").performTextInput(entry.name)
        compose.onNodeWithText("Filters (0)").performClick()
        compose.onNodeWithText(entry.bodyArea).performScrollTo().performClick()
        compose.onNodeWithText(entry.category).performScrollTo().performClick()
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("A–Z").performClick()
        for (i in 1..2) {
            compose.onNode(hasText(entry.name) and hasAnyAncestor(hasTestTag("catalogue_list"))).performScrollTo().performClick()
            compose.onNodeWithTag("equipment_name").performTextClearance()
            compose.onNodeWithTag("equipment_name").performTextInput("Physical machine $i")
            compose.onNodeWithTag("save_equipment").performClick()
            compose.waitUntil(10_000) { controller.pending == 0 && controller.state.equipment.size == i }
            compose.onNodeWithTag("catalogue_search").assertTextContains(entry.name)
            compose.onNodeWithText("Filters (2)").assertIsDisplayed()
            compose.onNodeWithText("Z–A").assertIsDisplayed()
        }
        val saved = LiveTrainingStore(PrivateTrainingFile(File(folder, "training-live.json"))).load()!!
        assertEquals(2, saved.equipment.size)
        assertEquals(2, saved.draft!!.items.size)
        assertEquals(2, saved.routines.single().items.size)
    }
}
