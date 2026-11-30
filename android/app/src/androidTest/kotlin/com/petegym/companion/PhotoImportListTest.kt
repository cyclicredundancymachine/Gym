package com.petegym.companion

import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.PhotoImportList
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhotoImportListTest {
    @get:Rule val compose = createComposeRule()
    private fun fixture(): GymState {
        var state = GymDomain.addGym(GymState(), "Synthetic gym", "Synthetic address")
        for (i in 1..4) {
            val hash = i.toString().repeat(64)
            state = PhotoDomain.importPhoto(state, PhotoAsset("p$i", state.selectedGymId!!, "media-$hash.png", hash, "image/png", 10, 10, "", "2026-11-24T00:00:00Z", false))
            if (i > 1) state = PhotoDomain.propose(state, "p$i", listOf(CandidateSuggestion("Machine $i", "Movement $i", "", PhotoBox(0f, 0f, 1f, 1f))))
        }
        state = PhotoDomain.confirm(state, state.candidates.first { it.photoId == "p3" }.id, "Machine 3", "Movement 3", LoadScale.LB)
        return PhotoDomain.ignore(state, state.candidates.first { it.photoId == "p4" }.id)
    }
    @Test fun completedAndIgnoredImportsLeaveMainListButOriginalsRemainAccessible() {
        val state = fixture(); var opened: String? = null
        compose.setContent { CompanionTheme { Column { PhotoImportList(state) { opened = it } } } }
        compose.onNodeWithText("Import 1").assertIsDisplayed()
        compose.onNodeWithText("Import 2 · 1 pending").assertIsDisplayed()
        compose.onNodeWithTag("photo_import_p3").assertDoesNotExist()
        compose.onNodeWithTag("photo_import_p4").assertDoesNotExist()
        compose.onNodeWithTag("saved_originals_toggle").performClick()
        compose.onNodeWithText("Import 3").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("p3", opened); assertEquals(1, state.equipment.size); assertEquals(1, state.regions.size) }
        compose.onNodeWithText("Import 4").assertIsDisplayed()
    }
    @Test fun confirmingLastPendingMachineRemovesItsImportWithoutRenumberingOthers() {
        val current = mutableStateOf(fixture())
        compose.setContent { CompanionTheme { Column { PhotoImportList(current.value) {} } } }
        compose.onNodeWithTag("photo_import_p2").assertIsDisplayed()
        compose.runOnIdle { val s = current.value; current.value = PhotoDomain.confirm(s, s.candidates.first { it.photoId == "p2" }.id, "Machine 2", "Movement 2", LoadScale.LEVEL) }
        compose.onNodeWithTag("photo_import_p2").assertDoesNotExist()
        compose.onNodeWithText("Import 1").assertIsDisplayed()
        compose.onNodeWithText("Saved originals (3)").assertIsDisplayed()
        compose.runOnIdle { assertEquals(2, current.value.equipment.size); assertEquals(2, current.value.regions.size) }
    }
}
