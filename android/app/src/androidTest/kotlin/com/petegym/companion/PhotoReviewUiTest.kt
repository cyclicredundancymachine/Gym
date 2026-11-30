package com.petegym.companion

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.storage.PrivateTrainingFile
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.PhotoReviewDialog
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PhotoReviewUiTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var controller: GymController
    private lateinit var photoId: String
    private var reviewedMatchPhoto: String? = null

    @Test fun mediaCleanupRejectsOtherPathsKeepsReferencesAndIsIdempotent() {
        val photo=controller.state.photos.single();val root=controller.getApplication<Application>().filesDir
        val folder=File(root,"cleanup-safety");val media=com.petegym.companion.storage.PrivateMediaFolder(folder)
        val bytes=File(root,"training-media/${photo.fileName}").readBytes();media.writeNew(photo.fileName,bytes)
        val unrelated=File(folder,"unrelated.txt").apply{writeText("Keep")}
        media.deleteUnreferenced(photo.fileName,setOf(photo.fileName))
        assertTrue(File(folder,photo.fileName).exists())
        assertThrows(IllegalArgumentException::class.java){media.deleteUnreferenced("../training-live.json",emptySet())}
        media.deleteUnreferenced(photo.fileName,emptySet());media.deleteUnreferenced(photo.fileName,emptySet())
        assertFalse(File(folder,photo.fileName).exists());assertEquals("Keep",unrelated.readText())
    }

    @Test fun cancelDeletionPreservesPhotoAndAllRecords() {
        val before=controller.state
        compose.onNodeWithTag("delete_photo").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {assertEquals(before,controller.state)}
    }
    @Test fun deleteSavesMetadataBeforeCleaningPrivateOriginalAndKeepsMachine() {
        val photo=controller.state.photos.single();val machines=controller.state.equipment
        val root=controller.getApplication<Application>().filesDir
        val unrelated=File(root,"unrelated.txt").apply{writeText("Keep")}
        compose.onNodeWithTag("delete_photo").performScrollTo().performClick()
        compose.onNodeWithTag("confirm_delete_photo").performClick()
        compose.waitUntil(10_000){controller.state.photos.isEmpty()&&controller.pending==0&&!File(root,"training-media/${photo.fileName}").exists()}
        compose.runOnIdle {assertEquals(machines,controller.state.equipment);assertTrue(controller.state.candidates.isEmpty());assertTrue(controller.state.regions.isEmpty())}
        val saved=LiveTrainingStore(PrivateTrainingFile(File(root,"training-live.json"))).load()!!
        assertTrue(saved.photos.isEmpty());assertEquals(machines,saved.equipment);assertEquals("Keep",unrelated.readText())
    }
    @Test fun sharedPrivateOriginalSurvivesFirstDeletionButNotLast() {
        val original=controller.state.photos.single();val root=controller.getApplication<Application>().filesDir
        compose.runOnIdle {controller.change {PhotoDomain.importPhoto(it,original.copy(id="shared"))}}
        compose.waitUntil(10_000){controller.pending==0}
        compose.runOnIdle {assertTrue(controller.deletePhoto(original.id))}
        compose.waitUntil(10_000){controller.state.photos.size==1&&controller.pending==0&&controller.photoDeletionMessage?.startsWith("Photo cleanup complete") == true}
        assertTrue(File(root,"training-media/${original.fileName}").exists())
        compose.runOnIdle {assertTrue(controller.deletePhoto("shared"))}
        compose.waitUntil(10_000){controller.state.photos.isEmpty()&&controller.pending==0&&!File(root,"training-media/${original.fileName}").exists()}
    }
    @Test fun failedMetadataSaveKeepsOriginalForRecovery() {
        val original=controller.state.photos.single();val root=controller.getApplication<Application>().filesDir
        val metadata=File(root,"training-live.json")
        check(metadata.delete());check(metadata.mkdir()) // Only this isolated cache fixture.
        File(metadata,"block-save").writeText("Nonempty directory prevents AtomicFile replacement")
        compose.runOnIdle {assertTrue(controller.deletePhoto(original.id))}
        compose.waitUntil(10_000){!controller.writable}
        assertTrue(File(root,"training-media/${original.fileName}").exists())
    }

    @Before fun isolatedPhotoFixture() {
        val base = ApplicationProvider.getApplicationContext<Application>()
        val fixtureId = UUID.randomUUID().toString()
        val root = File(base.cacheDir, "photo-review-$fixtureId").apply { mkdirs() }
        val app = object : Application() {
            init { attachBaseContext(base) }
            override fun getFilesDir() = root
            override fun getSharedPreferences(name: String, mode: Int) =
                base.getSharedPreferences("photo-review-$fixtureId-$name", mode)
        }
        val bitmap = Bitmap.createBitmap(320, 240, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.BLUE) }
        val bytes = ByteArrayOutputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it); it.toByteArray() }
        bitmap.recycle()
        val hash = PortableStore.hash(bytes)
        val fileName = "media-$hash.png"
        File(root, "training-media").apply { mkdirs() }.resolve(fileName).writeBytes(bytes)
        var state = GymDomain.addGym(GymState(), "Photo UI fixture", "Synthetic address")
        photoId = UUID.randomUUID().toString()
        state = PhotoDomain.importPhoto(state, PhotoAsset(photoId, state.selectedGymId!!, fileName, hash, "image/png", 320, 240, "", "2026-11-23T00:00:00Z", false))
        state = PhotoDomain.propose(state, photoId, listOf(
            CandidateSuggestion("Confirmed machine", "Press", "", PhotoBox(.1f, .1f, .2f, .3f)),
            CandidateSuggestion("Ignored machine", "Press", "", PhotoBox(.4f, .1f, .2f, .3f)),
            CandidateSuggestion("Uncatalogued synth rig", "Test movement", "", PhotoBox(.7f, .1f, .2f, .3f)),
        ))
        state = PhotoDomain.confirm(state, state.candidates[0].id, "Confirmed machine", "Press", LoadScale.LB)
        state = PhotoDomain.ignore(state, state.candidates[1].id)
        LiveTrainingStore(PrivateTrainingFile(File(root, "training-live.json"))).save(state)
        compose.runOnIdle { controller = GymController(app, false); controller.open(null) }
        compose.waitUntil(10_000) { controller.writable && !controller.loading }
        reviewedMatchPhoto = null
        compose.setContent { CompanionTheme { PhotoReviewDialog(controller, photoId, onReviewPhoto = { reviewedMatchPhoto = it }) {} } }
    }

    @Test fun confirmedAndIgnoredItemsStayOutOfReviewAndIgnorePersists() {
        val originalNumber = controller.state.candidates.filter { it.photoId == photoId }.indexOfFirst { it.name == "Uncatalogued synth rig" } + 1
        // The number follows the original proposal order, including reviewed items.
        compose.onNodeWithText("$originalNumber. Uncatalogued synth rig").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Confirmed", substring = false).assertDoesNotExist()
        compose.onNodeWithText("Confirmed machine", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Ignored machine", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Ignore").performScrollTo().performClick()
        compose.onNodeWithTag("photo_review_complete").performScrollTo().assertIsDisplayed()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle { controller.open(null) }
        compose.waitUntil(10_000) { !controller.loading }
        compose.onNodeWithTag("photo_review_complete").assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(listOf("Confirmed machine"), controller.state.equipment.map { it.name })
            assertEquals(1, controller.state.regions.size)
            assertEquals(2, controller.state.candidates.count { it.state == CandidateState.IGNORED })
        }
    }

    @Test fun customConfirmationLeavesReviewAndKeepsInventoryAndPhotoLink() {
        compose.onNodeWithText("Confirm / edit").performScrollTo().performClick()
        compose.onNodeWithTag("save_equipment").performClick()
        compose.onNodeWithTag("photo_review_complete").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Uncatalogued synth rig", substring = true).assertDoesNotExist()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle { controller.open(null) }
        compose.waitUntil(10_000) { !controller.loading }
        compose.runOnIdle {
            assertEquals(setOf("Confirmed machine", "Uncatalogued synth rig"), controller.state.equipment.map { it.name }.toSet())
            assertEquals(2, controller.state.regions.size)
        }
    }

    @Test fun additionalExercisesRequireOptInAndSurviveNewMachineConfirmation() {
        val curl = PhotoExerciseSuggestion("Cable curl", "Low pulley and handle")
        val legCurl = PhotoExerciseSuggestion("Standing cable leg curl", "Verify ankle cuff")
        compose.runOnIdle { controller.change { state -> state.copy(candidates = state.candidates.map {
            if (it.state == CandidateState.PENDING) it.copy(additionalExercises = listOf(curl, legCurl)) else it
        }) } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.onNodeWithText("Confirm / edit").performScrollTo().performClick()
        compose.onNodeWithTag("photo_exercise_Cable curl").performScrollTo().assertIsOff().performClick()
        compose.onNodeWithTag("photo_exercise_Standing cable leg curl").performScrollTo().assertIsOff()
        compose.onNodeWithTag("save_equipment").performClick()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle { controller.open(null) }
        compose.waitUntil(10_000) { !controller.loading }
        compose.runOnIdle {
            val saved = controller.state
            val machine = saved.equipment.first { it.name == "Uncatalogued synth rig" }
            assertEquals(2, saved.equipment.size)
            assertEquals(setOf("Test movement", curl.exerciseName), saved.exercises.filter { it.id in GymDomain.exerciseIds(machine) }.map { it.name }.toSet())
            assertEquals(curl.requirements, machine.exerciseSetups[saved.exercises.first { it.name == curl.exerciseName }.id])
            assertFalse(saved.exercises.any { it.name == legCurl.exerciseName })
        }
    }

    @Test fun selectedCapabilitiesCanBeLinkedWithoutDuplicatingRecordedEquipment() {
        val curl = PhotoExerciseSuggestion("Cable curl", "Verify handle")
        compose.runOnIdle { controller.change { state -> state.copy(candidates = state.candidates.map {
            if (it.state == CandidateState.PENDING) it.copy(additionalExercises = listOf(curl)) else it
        }) } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val original = controller.state.equipment.single()
        compose.onNodeWithText("Link existing…").performScrollTo().performClick()
        compose.onNodeWithTag("photo_exercise_Cable curl").performScrollTo().assertIsOff().performClick()
        compose.onNodeWithText(original.name, substring = false).performScrollTo().performClick()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle {
            val saved = controller.state
            val machine = saved.equipment.single()
            assertEquals(original.id, machine.id)
            assertEquals(original.exerciseId, machine.exerciseId)
            assertEquals(original.scale, machine.scale)
            assertEquals(2, saved.regions.size)
            assertEquals(curl.exerciseName, saved.exercises.first { it.id == machine.additionalExerciseIds.single() }.name)
        }
    }

    @Test fun suggestedVisualLinkRequiresComparisonAndExplicitConfirmation() {
        val original = controller.state.equipment.single()
        compose.runOnIdle { controller.change { state ->
            var next = PhotoDomain.importPhoto(state, state.photos.single().copy(id = "reference-photo"))
            val reference = state.regions.single()
            next = next.copy(regions = next.regions + reference.copy(id = "reference-region", photoId = "reference-photo"))
            next.copy(candidates = next.candidates.map {
                if (it.state == CandidateState.PENDING) it.copy(possibleMatch = PhotoMatchSuggestion("reference-photo", reference.box,
                    "Same frame and room pillar", equipmentId = original.id)) else it
            })
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val before = controller.state
        val candidate = before.candidates.last()
        compose.onNodeWithTag("compare_photo_match_${candidate.id}").performScrollTo().performClick()
        compose.onNodeWithTag("photo_match_comparison").assertIsDisplayed()
        compose.runOnIdle { assertEquals(before, controller.state) }
        compose.onNodeWithTag("confirm_suggested_photo_match").performClick()
        compose.waitUntil(10_000) { controller.pending == 0 }
        compose.runOnIdle { controller.open(null) }
        compose.waitUntil(10_000) { !controller.loading }
        compose.runOnIdle {
            assertEquals(listOf(original), controller.state.equipment)
            assertEquals(3, controller.state.regions.size)
            assertEquals(original.id, controller.state.candidates.last().equipmentId)
            assertEquals(before.photos, controller.state.photos)
        }
    }

    @Test fun pendingVisualReferenceOffersEarlierReviewWithoutCreatingEquipment() {
        compose.runOnIdle { controller.change { state ->
            var next = PhotoDomain.importPhoto(state, state.photos.single().copy(id = "pending-reference-photo"))
            next = PhotoDomain.propose(next, "pending-reference-photo", listOf(CandidateSuggestion("Earlier cable proposal", "Row", "", PhotoBox(.1f,.1f,.4f,.6f))))
            val source = next.candidates.last()
            next.copy(candidates = next.candidates.map {
                if (it.photoId == photoId && it.state == CandidateState.PENDING) it.copy(possibleMatch = PhotoMatchSuggestion(source.photoId, source.box,
                    "Compare the same pulley frame", candidateId = source.id)) else it
            })
        } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val before = controller.state
        val current = before.candidates.first { it.photoId == photoId && it.state == CandidateState.PENDING }
        compose.onNodeWithTag("compare_photo_match_${current.id}").performScrollTo().performClick()
        compose.onNodeWithTag("confirm_suggested_photo_match").assertDoesNotExist()
        compose.onNodeWithTag("review_match_source").performClick()
        compose.runOnIdle {
            assertEquals("pending-reference-photo", reviewedMatchPhoto)
            assertEquals(before, controller.state)
        }
    }

    @Test fun enlargeOpensFullScreenZoomsAndReturnsToReview() {
        compose.onNodeWithTag("enlarge_photo").performScrollTo().performClick()
        compose.onNodeWithTag("enlarged_photo_dialog").assertIsDisplayed()
        compose.onNodeWithTag("photo_zoom").assertTextEquals("100%")
        compose.onNodeWithTag("photo_zoom_in").performClick()
        compose.onNodeWithTag("photo_zoom").assertTextEquals("150%")
        compose.onNodeWithTag("photo_zoom_reset").performClick()
        compose.onNodeWithTag("photo_zoom").assertTextEquals("100%")
        compose.onNodeWithTag("close_enlarged_photo").performClick()
        compose.onNodeWithTag("enlarged_photo_dialog").assertDoesNotExist()
        compose.onNodeWithTag("enlarge_photo").assertIsDisplayed()
    }
    @Test fun selectingAnotherProposalOpensItsOriginalNumberAndName() {
        compose.runOnIdle { controller.change { PhotoDomain.propose(it,photoId,listOf(
            CandidateSuggestion("Second machine","Seated row","",PhotoBox(.6f,.1f,.3f,.4f)))) } }
        compose.waitUntil(10_000) { controller.pending == 0 }
        val all = controller.state.candidates.filter { it.photoId == photoId }
        val first = all.first { it.state == CandidateState.PENDING }
        val firstNumber = all.indexOf(first)+1
        compose.onNodeWithText("Highlighted: $firstNumber. ${first.name}").performScrollTo().assertIsDisplayed()
        compose.onAllNodesWithText("Show in photo")[1].performScrollTo().performClick()
        val number = all.indexOfFirst { it.name == "Second machine" }+1
        compose.onNode(hasText("$number. Second machine") and hasAnyAncestor(hasTestTag("enlarged_photo_dialog"))).assertIsDisplayed()
        compose.waitUntil(10_000) { compose.onAllNodes(hasTestTag("original_photo") and hasAnyAncestor(hasTestTag("enlarged_photo_dialog"))).fetchSemanticsNodes().size == 1 }
        val base = ApplicationProvider.getApplicationContext<Application>()
        File(base.cacheDir,"validated-numbered-photo.png").outputStream().use {
            compose.onNodeWithTag("enlarged_photo_dialog").captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG,100,it)
        }
    }
}
