package com.petegym.companion

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.GymDomain
import com.petegym.companion.core.GymState
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.GymChooser
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GymChooserTest {
    @get:Rule val compose = createComposeRule()

    @Test fun emptyGymMenuOffersCreation() {
        var opened = false
        compose.setContent { CompanionTheme {
            GymChooser(GymState(), true, onSelect = {}, onAdd = { opened = true })
        } }
        compose.onNodeWithTag("gym_chooser").performClick()
        compose.onNodeWithTag("add_gym").assertIsDisplayed().assertIsEnabled().performClick()
        compose.runOnIdle { assertTrue(opened) }
    }

    @Test fun activeWorkoutKeepsCreationVisibleAndExplainsHowToEnableIt() {
        val state = GymDomain.createRoutine(GymDomain.addGym(GymState(), "Test gym", "Test address"), "Test routine")
        var opened = false
        compose.setContent { CompanionTheme {
            GymChooser(state, true, onSelect = {}, onAdd = { opened = true })
        } }
        compose.onNodeWithTag("gym_chooser").performClick()
        compose.onNodeWithTag("add_gym").assertIsDisplayed().assertIsNotEnabled()
        compose.onNodeWithTag("add_gym_unavailable_reason").assertIsDisplayed()
            .assertTextContains("finish or discard your workout", substring = true)
        compose.runOnIdle { assertFalse(opened) }
    }
}
