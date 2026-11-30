package com.petegym.companion.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable internal fun NotificationSettingsControl() {
    val context = LocalContext.current
    TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }) { Text("Notification settings") }
}

@Composable internal fun AppHelpDialog(close: () -> Unit) {
    AlertDialog(onDismissRequest = close, title = { Text("Help") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Saving and reports", style = MaterialTheme.typography.titleMedium)
            Text("Edits are saved on this phone. A failed save shows an error; use Retry saving before closing the app.", style = MaterialTheme.typography.bodyMedium)
            Text("The shared report folder receives a desktop/web copy after Finish, or when you choose Update desktop report copy. Syncthing copies that folder to your computer. It is a folder location, not a website. Changes there do not edit your phone data.", style = MaterialTheme.typography.bodyMedium)
            Text("Uninstalling or clearing app data removes phone training data. A report copy contains completed workouts, not an in-progress draft.", style = MaterialTheme.typography.bodyMedium)
            Text("Workout assistant", style = MaterialTheme.typography.titleMedium)
            Text("Prepare with AI or Send shares this gym's confirmed equipment, recent completed workouts, routines, available time and daily notes with the selected ChatGPT model. Photos and other gyms are not sent for workout planning. Replies stay in the current conversation. Review before choosing Use for today or Save as new routine and start. No existing routine is overwritten, and no set is marked completed by AI. Duration is an estimate; review targets and limitations before training.", style = MaterialTheme.typography.bodyMedium)
            Text("Equipment and photos", style = MaterialTheme.typography.titleMedium)
            Text("Delete photo is available in photo review, including Saved originals. Confirmation removes its proposals and location-photo links while keeping confirmed equipment and workout history. The private image is cleaned up after the phone save, unless another import shares it. Gallery originals and existing desktop/report copies remain. Retry photo cleanup is available if image cleanup fails.", style = MaterialTheme.typography.bodyMedium)
            Text("The catalogue is a starting point. Use Create custom for an item not listed. Photo proposals can also be corrected and added directly without a catalogue match. Confirm the exact physical machine, exercise and resistance units before saving.", style = MaterialTheme.typography.bodyMedium)
            Text("During a workout, Add exercise lets you choose This workout or Saved routine once, then tap the exact machine. Full equipment list lets you register another machine: Add to workout saves it to this gym and today's workout together. Saved routine also updates the routine for future workouts. Cancel keeps your existing equipment and workout unchanged.", style = MaterialTheme.typography.bodyMedium)
            Text("Save and Cancel return to the equipment catalogue with its search, filters and scroll position preserved. In the Gym tab, open a machine and choose Remove from gym to hide it and remove it from saved routines. Completed workouts and original photo associations remain. Remove it from the active workout first if it is in use. Removed equipment → Restore brings back the same physical record and history, without re-adding it to routines.", style = MaterialTheme.typography.bodyMedium)
            Text("A room photo may contain several machines. Settings → Photo analysis offers Manual (choose Analyze per photo) or Automatic (new imports are queued and sent to your selected ChatGPT model using your plan allowance). Proposed machines appear on the Gym screen; review and confirm each one. Show in photo highlights its region. Existing imports are not automatically resent when you enable Automatic.", style = MaterialTheme.typography.bodyMedium)
            Text("Analysis runs without keeping photo review open. Requests start while the app is open, one at a time for the selected gym. Return to that gym to continue queued work. If Android stops the app during a request, use Retry analysis; uncertain requests are never silently resent. Completed results are saved before being applied. Direct camera capture is not available yet.", style = MaterialTheme.typography.bodyMedium)
            Text("Workouts and rests", style = MaterialTheme.typography.titleMedium)
            Text("At Finish, machines added for today that are not already saved in the routine are listed for your choice: Add permanently and finish, Today only and finish, or Keep working out. Saving keeps their routine membership and targets; completed results remain in workout history. Machines already added permanently are not offered again. Keeping additions to a one-off AI workout saves that whole workout as a reusable routine.", style = MaterialTheme.typography.bodyMedium)
            Text("New manual workout sets recall weight and reps from the corresponding completed set for that exact machine and matching units. Explicit routine targets and AI rep targets take precedence. Sets remain unchecked until you confirm them. No matching previous set means blank fields. Use previous fills blank, unchecked fields in an already-open workout without replacing entered values.", style = MaterialTheme.typography.bodyMedium)
            Text("Locate sits beside Add set and Remove exercise. It shows the machine's current floor/area and saved location photos, and lets you add or edit the area. Photo surroundings and close-up views use the saved original.", style = MaterialTheme.typography.bodyMedium)
            Text("An active workout keeps a Workout in progress notification visible, including between rests. Tap it to return to Workout and finish or discard. Android chooses its exact position. Settings → Workout reminders controls a repeating inactivity tone (default five minutes; custom 1–120). Workout changes restart the countdown; rest ticks, navigation and photo viewing do not. Off stops reminder tones while retaining the workout notification. Finish/Discard clears both. Notification volume, permission and Do Not Disturb apply.", style = MaterialTheme.typography.bodyMedium)
            Text("Android may delay reminder alarms in deep idle or battery-saving modes. Reopening the app restores the active workout notification and starts a fresh reminder interval after process restart or reboot; no catch-up sound burst is sent. Force-stopping the app prevents background reminders until it is opened again. This is a forgotten-workout reminder, not an exact alarm clock.", style = MaterialTheme.typography.bodyMedium)
            Text("Tap a numeric cell to select its value for replacement. Only checked sets become completed results. Rest warns at five seconds remaining; entering another set, adding a set or moving to another exercise clears the previous rest. Notification volume and Do Not Disturb apply.", style = MaterialTheme.typography.bodyMedium)
        }
    }, confirmButton = { TextButton(onClick = close) { Text("Close") } })
}
