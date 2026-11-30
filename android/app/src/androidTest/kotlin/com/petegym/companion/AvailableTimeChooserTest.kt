package com.petegym.companion

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.ui.AvailableTimeChooser
import com.petegym.companion.ui.CompanionTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AvailableTimeChooserTest {
    @get:Rule val compose = createComposeRule()
    private fun screen() {
        compose.setContent {
            var minutes by remember { mutableStateOf<Int?>(null) }
            CompanionTheme { AvailableTimeChooser(minutes) { minutes = it } }
        }
    }
    @Test fun chooserActuallyOpensSelectsAndResetsTime() {
        screen()
        compose.onNodeWithTag("available_time").performClick()
        compose.onNodeWithText("30 min").performClick()
        compose.onNodeWithTag("available_time").assertTextContains("30 min")
        compose.onNodeWithTag("available_time").performClick()
        compose.onNodeWithText("No time limit").performClick()
        compose.onNodeWithTag("available_time").assertTextContains("No time limit")
    }
    @Test fun customTimeRejectsInvalidRangeAndAcceptsMinutes() {
        screen()
        compose.onNodeWithTag("available_time").performClick()
        compose.onNodeWithText("Custom…").performClick()
        compose.onNodeWithText("Minutes (1–1440)").performTextInput("0")
        compose.onNodeWithText("Set time").assertIsNotEnabled()
        compose.onNodeWithText("Minutes (1–1440)").performTextReplacement("75")
        compose.onNodeWithText("Set time").performClick()
        compose.onNodeWithTag("available_time").assertTextContains("75 min")
    }
}
