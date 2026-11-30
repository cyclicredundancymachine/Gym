package com.petegym.companion

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.LoadScale
import com.petegym.companion.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EquipmentUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun cancellingNewEquipmentUsesCatalogueReturnCallback() {
        var returned = false; var saved = false
        compose.setContent { CompanionTheme { EquipmentEditor(EquipmentFields("Bench", "Press"), false,
            onSave = { true }, onClose = { saved = true }, onCancel = { returned = true }) } }
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle { assertTrue(returned); assertFalse(saved) }
    }
    @Test fun savingNewEquipmentClosesInsteadOfReturningToCatalogue() {
        var returned = false; var saved = false
        compose.setContent { CompanionTheme { EquipmentEditor(EquipmentFields("Bench", "Press"), false,
            onSave = { true }, onClose = { saved = true }, onCancel = { returned = true }) } }
        compose.onNodeWithTag("save_equipment").performClick()
        compose.runOnIdle { assertTrue(saved); assertFalse(returned) }
    }

    @Test fun resistanceButtonsSelectLevelAndExplainZero() {
        compose.setContent { CompanionTheme { EquipmentEditor(EquipmentFields(), false, onSave = { true }, onClose = {}) } }
        compose.onNodeWithTag("scale_lb").performScrollTo().assertIsSelected()
        compose.onNodeWithTag("scale_level").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("level_zero_hint").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("scale_kg").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("level_zero_hint").assertDoesNotExist()
    }

    @Test fun saveKeepsPhysicalNameAndExerciseDistinctWithButtonSelectedUnits() {
        var result: EquipmentFields? = null
        compose.setContent { CompanionTheme { EquipmentEditor(EquipmentFields(), false, onSave = { result = it; true }, onClose = {}) } }
        compose.onNodeWithTag("equipment_name").performScrollTo().performTextInput("Back extension by windows")
        compose.onNodeWithTag("exercise_name").performScrollTo().performTextInput("Back extension")
        compose.onNodeWithTag("scale_level").performScrollTo().performClick()
        compose.onNodeWithTag("equipment_notes").performScrollTo().performTextInput("Start slowly")
        compose.onNodeWithTag("save_equipment").performClick()
        compose.runOnIdle {
            assertEquals("Back extension by windows", result?.name)
            assertEquals("Back extension", result?.exerciseName)
            assertEquals("Start slowly", result?.notes)
            assertEquals(LoadScale.LEVEL, result?.scale)
        }
    }

    @Test fun rejectedEditRetainsEnteredTextAndDoesNotClose() {
        var closed = false
        compose.setContent { CompanionTheme { EquipmentEditor(EquipmentFields("Press typo", "Chest press"), true,
            error = "Check this correction", onSave = { false }, onClose = { closed = true }) } }
        compose.onNodeWithTag("equipment_name").performScrollTo().performTextClearance()
        compose.onNodeWithTag("equipment_name").performTextInput("Press corrected")
        compose.onNodeWithTag("save_equipment").performClick()
        compose.onNodeWithTag("equipment_name").performScrollTo().assertTextContains("Press corrected")
        compose.runOnIdle { assertFalse(closed) }
    }

    @Test fun equipmentRowShowsOnlyNameAndOpensDetailsAction() {
        var opened = false
        compose.setContent { CompanionTheme { EquipmentNameRow("Back extension by windows") { opened = true } } }
        compose.onNodeWithText("Back extension by windows").assertIsDisplayed().performClick()
        compose.onNodeWithText("Edit reminders").assertDoesNotExist()
        compose.onNodeWithText("Exercise:", substring = true).assertDoesNotExist()
        compose.runOnIdle { assertTrue(opened) }
    }
}
