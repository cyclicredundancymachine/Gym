package com.petegym.companion

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.*
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.test.core.app.ApplicationProvider
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.WorkflowApp
import org.junit.Before
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var restoration: StateRestorationTester

    @Before fun isolatedScreen() {
        // UI tests must never open or edit the user's configured training folder.
        val controller = GymController(ApplicationProvider.getApplicationContext(), false)
        restoration = StateRestorationTester(compose)
        restoration.setContent { CompanionTheme { WorkflowApp(controller) } }
    }

    @Test
    fun threeTabsShowTheirOwnEmptyState() {
        compose.onNodeWithTag("workout_screen").assertIsDisplayed()
        compose.onNodeWithTag("tab_gym").performClick()
        compose.onNodeWithTag("gym_screen").assertIsDisplayed()
        compose.onNodeWithTag("tab_gym").assertIsSelected()
        compose.onNodeWithTag("add_gym").assertDoesNotExist() // Add now lives in the closed gym menu.
        compose.onNodeWithTag("tab_assistant").performClick()
        compose.onNodeWithTag("assistant_screen").assertIsDisplayed()
        compose.onNodeWithTag("tab_workout").performClick()
        compose.onNodeWithTag("workout_screen").assertIsDisplayed()
    }

    @Test
    fun workoutNotesSurviveTabNavigation() {
        compose.onNodeWithTag("daily_condition").performTextInput("Take it easy on shoulders")
        compose.onNodeWithTag("daily_condition").performImeAction()
        compose.onNodeWithTag("tab_assistant").performClick()
        compose.onNodeWithTag("tab_workout").performClick()
        compose.onNodeWithTag("daily_condition").assertTextContains("Take it easy on shoulders")
    }

    @Test fun assistantEditorSurvivesBothOtherTabsAndRestorationWhileHidden() {
        compose.onNodeWithTag("tab_assistant").performClick()
        compose.onNodeWithTag("assistant_request").performTextInput("Use the cable station for several movements")
        compose.onNodeWithTag("tab_gym").performClick()
        compose.onNodeWithTag("tab_workout").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("tab_assistant").performClick()
        compose.onNodeWithTag("assistant_request").assertTextContains("Use the cable station for several movements")
        compose.onNodeWithText("Clear conversation").performScrollTo().performClick()
        compose.onNodeWithTag("tab_gym").performClick()
        compose.onNodeWithTag("tab_assistant").performClick()
        compose.onNodeWithTag("assistant_request").assert(SemanticsMatcher.expectValue(
            androidx.compose.ui.semantics.SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString("")))
    }

    @Test
    fun selectedTabAndNotesSurviveActivityRecreation() {
        compose.onNodeWithTag("daily_condition").performTextInput("Feeling rested")
        compose.onNodeWithTag("daily_condition").performImeAction()
        compose.onNodeWithTag("go_to_gym").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("gym_screen").assertIsDisplayed()
        compose.onNodeWithTag("tab_workout").performClick()
        compose.onNodeWithTag("daily_condition").assertTextContains("Feeling rested")
    }

    @Test
    fun settingsReturnsToTheExistingTab() {
        compose.onNodeWithTag("tab_assistant").performClick()
        compose.onNodeWithTag("open_settings").performClick()
        compose.onNodeWithTag("settings_dialog").assertIsDisplayed()
        compose.onNodeWithTag("close_settings").performClick()
        compose.onNodeWithTag("assistant_screen").assertIsDisplayed()
    }
}
