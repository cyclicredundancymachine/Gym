package com.petegym.companion

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.MachineLocationDialog
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MachineLocationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun locateShowsPhysicalMachineAreaAndSelectsExactSavedPhoto() {
        val machine = Equipment("m", "g", "Row by windows", "e", LoadScale.LB, area = "Second floor")
        val regions = listOf(MachinePhotoRegion("r1", "p1", "m", PhotoBox(0f,0f,.5f,.5f)),
            MachinePhotoRegion("r2", "p2", "m", PhotoBox(.5f,.5f,.5f,.5f)))
        var chosen: MachinePhotoRegion? = null
        compose.setContent { CompanionTheme { MachineLocationDialog(machine, "Fixture gym", regions, true,
            onPhoto = { chosen = it }, onEdit = {}, onClose = {}) } }
        compose.onNodeWithText("Row by windows").assertIsDisplayed()
        compose.onNodeWithText("Floor / area: Second floor").assertIsDisplayed()
        compose.onNodeWithTag("location_photo_r1").assertIsDisplayed()
        compose.onNodeWithTag("location_photo_r2").performClick()
        compose.runOnIdle { assertEquals(regions[1], chosen) }
    }
}
