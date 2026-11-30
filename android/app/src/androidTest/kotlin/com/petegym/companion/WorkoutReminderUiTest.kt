package com.petegym.companion

import android.app.Application
import android.app.Notification
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.core.*
import com.petegym.companion.rest.WorkoutReminderRuntime
import com.petegym.companion.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WorkoutReminderUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun settingsCanDisableToneAndChooseCustomInterval() {
        val enabled=mutableStateOf(true);val minutes=mutableStateOf(5)
        compose.setContent { CompanionTheme { androidx.compose.foundation.layout.Column {
            WorkoutReminderSettings(enabled.value,minutes.value){e,m->enabled.value=e;minutes.value=m}
        } } }
        compose.onNodeWithTag("workout_reminders_enabled").performClick().assertIsOff()
        compose.onNodeWithText("Custom (5 min)").performClick()
        compose.onNodeWithTag("workout_reminder_custom").performTextClearance()
        compose.onNodeWithTag("workout_reminder_custom").performTextInput("7")
        compose.onNodeWithText("Save").performClick()
        compose.runOnIdle { assertFalse(enabled.value);assertEquals(7,minutes.value) }
        compose.onNodeWithTag("workout_reminders_enabled").performClick().assertIsOn()
    }
    @Test fun workoutNotificationIsOngoingClearlyLabelledAndOpensApp() {
        val context=ApplicationProvider.getApplicationContext<Application>()
        val s=GymDomain.createRoutine(GymDomain.addGym(GymState(),"Fixture gym","Address"),"Fixture routine")
        val n=WorkoutReminderRuntime.notification(context,s)
        assertEquals("Workout in progress",n.extras.getString(Notification.EXTRA_TITLE))
        assertTrue(n.extras.getString(Notification.EXTRA_TEXT)!!.contains("Fixture gym"))
        assertTrue(n.flags and Notification.FLAG_ONGOING_EVENT != 0)
        assertTrue(n.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
        assertNotNull(n.contentIntent)
        assertEquals(WorkoutReminderRuntime.CHANNEL,n.channelId)
    }
    @Test fun reminderSettingsPersistWithoutStartingRuntimeInIsolatedFixture() {
        val base=ApplicationProvider.getApplicationContext<Application>();val id=UUID.randomUUID().toString()
        val folder=File(base.cacheDir,"reminder-prefs-$id").apply{mkdirs()}
        val app=object:Application(){init{attachBaseContext(base)};override fun getFilesDir()=folder
            override fun getSharedPreferences(name:String,mode:Int)=base.getSharedPreferences("reminder-prefs-$id-$name",mode)}
        compose.runOnIdle {
            val c=GymController(app,false);c.configureWorkoutReminders(false,7)
            val reopened=GymController(app,false)
            assertFalse(reopened.workoutRemindersEnabled);assertEquals(7,reopened.workoutReminderMinutes)
            assertFalse(reopened.workoutNotificationsAvailable)
        }
    }
}
