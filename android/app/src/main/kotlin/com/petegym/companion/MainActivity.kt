package com.petegym.companion

import android.os.Bundle
import android.os.Build
import android.app.ActivityManager.TaskDescription
import android.graphics.Color
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.petegym.companion.ui.WorkflowApp
import com.petegym.companion.ui.CompanionTheme

class MainActivity : ComponentActivity() {
    private lateinit var controller: GymController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureTaskIdentity()
        controller = (application as GymApplication).controller
        if (savedInstanceState == null && intent?.getBooleanExtra("showWorkout",false) == true) controller.openWorkoutFromNotification()
        setContent {
            CompanionTheme {
                WorkflowApp(controller)
            }
        }
    }

    @Suppress("DEPRECATION") // Legacy constructors are needed before API33.
    private fun configureTaskIdentity() {
        val label = getString(R.string.app_name)
        val color = Color.rgb(12, 18, 25)
        // Keep the packaged adaptive icon as a resource on modern Android, rather
        // than supplying a flattened bitmap through the legacy task-icon path.
        val description = if (Build.VERSION.SDK_INT >= 33) {
            TaskDescription.Builder().setLabel(label).setIcon(R.mipmap.ic_launcher).setPrimaryColor(color).build()
        } else if (Build.VERSION.SDK_INT >= 28) {
            TaskDescription(label, R.mipmap.ic_launcher, color)
        } else {
            val icon = applicationInfo.loadIcon(packageManager)
            val bitmap = android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888)
            icon.setBounds(0, 0, 96, 96)
            icon.draw(android.graphics.Canvas(bitmap))
            TaskDescription(label, bitmap, color)
        }
        setTaskDescription(description)
    }

    override fun onResume() {
        super.onResume()
        configureTaskIdentity()
        controller.setAppResumed(true)
    }

    override fun onPause() {
        controller.setAppResumed(false)
        super.onPause()
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("showWorkout",false)) controller.openWorkoutFromNotification()
    }
}
