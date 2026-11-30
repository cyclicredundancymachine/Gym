package com.petegym.companion.rest

import android.app.*
import android.content.*
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.*
import android.provider.Settings
import com.petegym.companion.MainActivity
import com.petegym.companion.R
import com.petegym.companion.core.*
import com.petegym.companion.storage.PrivateTrainingFile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant
import java.util.concurrent.Executors

/** Separate scheduling metadata; training-live.json remains the only training authority. */
object WorkoutReminderRuntime {
    const val CHANNEL = "active-workout-v1"
    private const val REMINDER_CHANNEL = "workout-inactivity-v1"
    private const val REMINDER = 4202
    private const val ALARM = 4203
    private val handler = Handler(Looper.getMainLooper())
    private val lock = Any()
    private var loaded = false
    private var clock: InactivityClock? = null
    private var pendingSchedule: Runnable? = null
    @Volatile var error: String? = null; private set
    private fun prefs(c: Context) = c.getSharedPreferences("workout-reminder-runtime", 0)
    fun boot(c: Context) = Settings.Global.getInt(c.contentResolver, Settings.Global.BOOT_COUNT, 0)
    private fun load(c: Context) {
        if (!loaded) { clock = runCatching { prefs(c).getString("clock", null)?.let { Json.decodeFromString<InactivityClock>(it) } }.getOrNull()
            ?.takeIf { it.sessionId.isNotBlank() && it.dueElapsed >= 0 && it.intervalMillis in 60_000L..7_200_000L && it.boot >= 0 }; loaded = true }
    }
    fun channels(c: Context) {
        c.getSystemService(NotificationManager::class.java).apply {
            createNotificationChannel(NotificationChannel(CHANNEL, "Workout in progress", NotificationManager.IMPORTANCE_HIGH).apply { setSound(null,null); enableVibration(false) })
            createNotificationChannel(NotificationChannel(REMINDER_CHANNEL, "Workout inactivity reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).build())
            })
        }
    }
    fun openApp(c: Context): PendingIntent = PendingIntent.getActivity(c, 4200,
        Intent(c,MainActivity::class.java).putExtra("showWorkout",true).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    fun notification(c: Context, state: GymState): Notification {
        val draft = requireNotNull(state.draft)
        val routine = state.routines.find { it.id == draft.routineId }?.name ?: "Workout"
        val done = draft.items.sumOf { it.sets.count { row -> row.completedAt != null } }
        val total = draft.items.sumOf { it.sets.size }
        return Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.ic_workout_notification).setColor(Color.rgb(0,170,235))
            .setContentTitle("Workout in progress").setContentText("${draft.gymName} · $routine · $done/$total sets")
            .setStyle(Notification.BigTextStyle().bigText("${draft.gymName} · $routine\n$done of $total sets complete. Tap to return and finish your workout."))
            .setWhen(Instant.parse(draft.startedAt).toEpochMilli()).setUsesChronometer(true)
            .setOngoing(true).setOnlyAlertOnce(true).setCategory(Notification.CATEGORY_SERVICE).setContentIntent(openApp(c)).build()
    }
    fun sync(c: Context, before: GymState, after: GymState, minutes: Int, restart: Boolean = false) = synchronized(lock) {
        load(c)
        val next = WorkoutInactivity.update(if (restart) null else clock,before,after,minutes,SystemClock.elapsedRealtime(),boot(c))
        if (next == clock) return@synchronized
        clock = next
        c.getSystemService(NotificationManager::class.java).cancel(REMINDER)
        // Coalesce typing; the in-memory deadline changes immediately, before the old alarm can alert.
        pendingSchedule?.let(handler::removeCallbacks)
        val task = Runnable { synchronized(lock) { persistAndSchedule(c) } }
        pendingSchedule = task
        if (next == null) { persistAndSchedule(c); pendingSchedule = null } else handler.postDelayed(task,350)
    }
    private fun alarm(c: Context) = PendingIntent.getBroadcast(c, ALARM, Intent(c,WorkoutReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun persistAndSchedule(c: Context) {
        val edit = prefs(c).edit(); val current = clock
        if (current == null) edit.remove("clock") else edit.putString("clock",Json.encodeToString(current))
        edit.apply()
        val alarms = c.getSystemService(AlarmManager::class.java)
        runCatching {
            if (current == null) alarms.cancel(alarm(c)) else alarms.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,current.dueElapsed,alarm(c))
        }.onSuccess { error = null }.onFailure { error = "Android could not schedule the background workout reminder. Keep the app open and check notification settings." }
    }
    fun untilDue(c: Context): Long = synchronized(lock) { load(c); ((clock?.dueElapsed ?: Long.MAX_VALUE) - SystemClock.elapsedRealtime()).coerceIn(1000L,60_000L) }
    fun check(c: Context, activeSession: String?) = synchronized(lock) {
        load(c); val current = clock ?: return@synchronized
        if (current.sessionId != activeSession || current.boot != boot(c)) { clock = null; persistAndSchedule(c); c.getSystemService(NotificationManager::class.java).cancel(REMINDER); return@synchronized }
        val now = SystemClock.elapsedRealtime()
        if (!WorkoutInactivity.due(current,activeSession,now,boot(c))) return@synchronized
        channels(c)
        runCatching { c.getSystemService(NotificationManager::class.java).notify(REMINDER,Notification.Builder(c,REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_workout_notification).setContentTitle("Workout still in progress")
            .setContentText("No changes for ${current.intervalMillis/60_000} minutes. Tap to continue or finish.")
            .setCategory(Notification.CATEGORY_REMINDER).setContentIntent(openApp(c)).setAutoCancel(true).setOnlyAlertOnce(false).build()) }.onFailure { error = "Workout reminders could not be posted. Check notification settings." }
        clock = WorkoutInactivity.delivered(current,now); persistAndSchedule(c)
    }
    /** Cold alarm validates the durable workout without initializing accounts or starting a service. */
    fun fromAlarm(c: Context) {
        val observed = synchronized(lock) { load(c); clock } ?: return
        val saved = runCatching { LiveTrainingStore(PrivateTrainingFile(File(c.filesDir,"training-live.json"))).load() }.getOrNull() ?: return
        synchronized(lock) {
            if (clock != observed) return@synchronized
            check(c,saved.draft?.id)
            if (clock?.sessionId == saved.draft?.id && saved.draft != null && !RestTimerService.isActive()) {
                runCatching { c.getSystemService(NotificationManager::class.java).notify(4101,notification(c,saved)) }
            }
        }
    }
}

class WorkoutReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val result = goAsync()
        executor.execute { try { WorkoutReminderRuntime.fromAlarm(context.applicationContext) } finally { result.finish() } }
    }
    companion object { private val executor = Executors.newSingleThreadExecutor() }
}
