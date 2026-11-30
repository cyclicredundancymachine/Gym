package com.petegym.companion

import androidx.compose.runtime.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.NumericSetCell
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumericSetCellTest {
    @get:Rule val compose = createComposeRule()
    @Test fun firstTapReplacesWholeValueWithoutBackspacing() {
        screen()
        compose.onNodeWithContentDescription("Load").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Load").performTextInput("45")
        compose.onNodeWithContentDescription("Load").assertTextEquals("45")
    }
    @Test fun anotherTapInFocusedCellSelectsWholeValueAgain() {
        screen()
        val cell = compose.onNodeWithContentDescription("Load")
        cell.performClick(); compose.waitForIdle(); cell.performTextInput("45")
        cell.performClick(); compose.waitForIdle(); cell.performTextInput("6")
        cell.assertTextEquals("6")
    }
    private fun screen() { compose.setContent {
        var value by remember { mutableStateOf(TextFieldValue("123")) }
        CompanionTheme { NumericSetCell(value, { value = it }, "Load", true, KeyboardOptions(keyboardType = KeyboardType.Decimal)) }
    } }
}
