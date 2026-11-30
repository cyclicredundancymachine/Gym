package com.petegym.companion

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.storage.PrivateTrainingFile
import com.petegym.companion.ui.CompanionTheme
import com.petegym.companion.ui.WorkflowApp
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class EquipmentRemovalUiTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var controller: GymController
    private fun fixture(active: Boolean) {
        val base = ApplicationProvider.getApplicationContext<Application>(); val id=UUID.randomUUID().toString()
        val folder=File(base.cacheDir,"remove-$id").apply{mkdirs()}
        val app=object:Application(){init{attachBaseContext(base)};override fun getFilesDir()=folder
            override fun getSharedPreferences(name:String,mode:Int)=base.getSharedPreferences("remove-$id-$name",mode)}
        var s=GymDomain.addEquipment(GymDomain.addGym(GymState(),"Gym","Address"),"Fixture machine","Movement",LoadScale.LB)
        s=GymDomain.createRoutine(s,"Routine");s=GymDomain.addToSession(s,s.equipment.single().id,true)
        if(!active)s=GymDomain.discardDraft(s)
        LiveTrainingStore(PrivateTrainingFile(File(folder,"training-live.json"))).save(s)
        compose.runOnIdle { controller=GymController(app,false);controller.open(null) }
        compose.waitUntil(10_000){controller.writable&&!controller.loading}
        compose.setContent { CompanionTheme { WorkflowApp(controller) } }
        compose.onNodeWithTag("tab_gym").performClick()
        compose.onNodeWithText("Fixture machine").performScrollTo().performClick()
    }
    @Test fun confirmationCancelRemoveAndRestorePreserveIdentity() {
        fixture(false);val id=controller.state.equipment.single().id
        compose.onNodeWithTag("remove_machine").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {assertFalse(controller.state.equipment.single().archived)}
        compose.onNodeWithTag("remove_machine").performScrollTo().performClick()
        compose.onNodeWithTag("confirm_remove_machine").performClick()
        compose.waitUntil(10_000){controller.pending==0}
        compose.onNodeWithText("Removed equipment (1)").performScrollTo().performClick()
        compose.onNodeWithText("Restore").performScrollTo().performClick()
        compose.waitUntil(10_000){controller.pending==0}
        compose.runOnIdle {assertEquals(id,controller.state.equipment.single().id);assertFalse(controller.state.equipment.single().archived);assertTrue(controller.state.routines.single().items.isEmpty())}
    }
    @Test fun removalIsDisabledWhileMachineIsInActiveWorkout() {
        fixture(true)
        compose.onNodeWithTag("remove_machine").performScrollTo().assertIsNotEnabled()
    }
}
