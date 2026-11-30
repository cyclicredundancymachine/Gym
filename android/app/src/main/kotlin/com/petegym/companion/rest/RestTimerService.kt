package com.petegym.companion.rest

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.net.Uri
import android.os.*
import android.util.Log
import com.petegym.companion.GymApplication
import com.petegym.companion.MainActivity
import com.petegym.companion.core.*

/** Main-thread commands share the app-owned controller and its single portable-store writer. */
class RestTimerService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val controller get() = (application as GymApplication).controller
    private val notices get() = getSystemService(NotificationManager::class.java)
    private var wake: PowerManager.WakeLock? = null
    private val emitted = mutableSetOf<String>()
    private var shownId: String? = null
    private var deliberateStop = false
    private var preview: RestTimer? = null
    private var lastWorkoutText: String? = null
    private val current get() = preview ?: controller.state.rest
    private fun updateTimer(action: (RestTimer) -> RestTimer?) {
        val p = preview
        if (p != null) { preview = action(p); if (preview == null) finishService() }
        else controller.updateRest(action)
    }
    private val pulse = object : Runnable {
        override fun run() {
            handler.removeCallbacks(this)
            val t = current
            if (t == null || t.mode !in setOf(RestMode.RUNNING, RestMode.PAUSED)) {
                releaseWake(); notices.cancel(WARNING)
                val draft = controller.state.draft ?: return finishService()
                WorkoutReminderRuntime.check(this@RestTimerService,draft.id)
                WorkoutReminderRuntime.error?.let(controller::reportWorkoutNotice)
                val n = WorkoutReminderRuntime.notification(this@RestTimerService,controller.state)
                val text = n.extras.getString(Notification.EXTRA_TEXT)
                if (text != lastWorkoutText) { notices.notify(ONGOING,n); lastWorkoutText = text }
                handler.postDelayed(this,WorkoutReminderRuntime.untilDue(this@RestTimerService))
                return
            }
            lastWorkoutText = null
            WorkoutReminderRuntime.check(this@RestTimerService,controller.state.draft?.id)
            if (shownId != t.id) { shownId = t.id; notices.cancel(WARNING) }
            val now = SystemClock.elapsedRealtime()
            controller.restPulse(now)
            val left = RestTimers.remaining(t, now)
            if (t.mode == RestMode.RUNNING && left == 0L) {
                updateTimer { if (it.id == t.id) it.copy(mode = RestMode.FINISHED, remainingMillis = 0) else it }
                schedule(); return
            }
            if (t.mode == RestMode.RUNNING) {
                if (wake?.isHeld != true) wake?.acquire(minOf(left, 598_000) + 2000)
                if (t.warned && left > 5000) notices.cancel(WARNING)
                if (RestTimers.warningDue(t, now) && emitted.add(t.id)) {
                    updateTimer { if (it.id == t.id) it.copy(warned = true) else it }
                    notices.notify(WARNING, Notification.Builder(this@RestTimerService, SOUND_CHANNEL)
                        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Rest nearly complete")
                        .setContentText("${(left + 999) / 1000} seconds remaining")
                        .setContentIntent(openApp()).setAutoCancel(true).setCategory(Notification.CATEGORY_ALARM).build())
                    Log.i("GymRest", "warning targetElapsed=${t.deadlineElapsed - 5000};actualElapsed=$now;remaining=$left;notifications=${notices.areNotificationsEnabled()};interruptionFilter=${notices.currentInterruptionFilter}")
                }
            } else releaseWake()
            notices.notify(ONGOING, notification(t, left))
            if (t.mode == RestMode.RUNNING) {
                val untilWarning = if (!t.warned) (left - 5000).coerceAtLeast(1) else left
                handler.postDelayed(this, minOf(1000L, left, untilWarning))
            } else if (controller.state.draft != null) handler.postDelayed(this,WorkoutReminderRuntime.untilDue(this@RestTimerService))
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannels(this)
        WorkoutReminderRuntime.channels(this)
        active = this
        wake = getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "GymCompanion:Rest").apply { setReferenceCounted(false) }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getIntExtra("previewSeconds", 0) ?: 0
        if (seconds in setOf(10, 60, 120) && controller.state.rest?.mode !in setOf(RestMode.RUNNING, RestMode.PAUSED)) {
            val now = SystemClock.elapsedRealtime()
            preview = RestTimer(java.util.UUID.randomUUID().toString(), "preview", "preview", "preview",
                if (seconds == 120) RestKind.BETWEEN_EXERCISES else RestKind.BETWEEN_SETS,
                RestMode.RUNNING, seconds * 1000L, now + seconds * 1000L, controller.timerBoot())
        }
        val t = current
        if ((t == null || t.mode !in setOf(RestMode.RUNNING, RestMode.PAUSED)) && controller.state.draft == null) { finishService(); return START_NOT_STICKY }
        deliberateStop = false
        active = this
        if (shownId != t?.id) { shownId = t?.id; notices.cancel(WARNING) }
        try {
            val n = if (t != null && t.mode in setOf(RestMode.RUNNING,RestMode.PAUSED)) notification(t, RestTimers.remaining(t, SystemClock.elapsedRealtime()))
                else WorkoutReminderRuntime.notification(this,controller.state)
            if (Build.VERSION.SDK_INT >= 34) startForeground(ONGOING, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            else startForeground(ONGOING, n)
        } catch (_: Exception) {
            controller.reportWorkoutNotice("Android could not show the workout notification. Reopen the app and check notification settings.")
            if (t != null) updateTimer { RestTimers.recover(it, SystemClock.elapsedRealtime(), controller.timerBoot()) }
            finishService(); return START_NOT_STICKY
        }
        intent?.getStringExtra("action")?.let { action ->
            if (preview != null && intent.getStringExtra("timer") == preview?.id) {
                val now = SystemClock.elapsedRealtime()
                updateTimer { when (action) { "pause" -> RestTimers.pause(it, now); "resume" -> RestTimers.resume(it, now, controller.timerBoot()); "skip" -> null; else -> it } }
            } else if (preview == null) controller.timerAction(action, intent.getStringExtra("timer"))
        }
        if (!notices.areNotificationsEnabled()) controller.reportWorkoutNotice("Workout is active, but notifications are disabled. Enable notifications for workout reminders and rest warnings.")
        schedule()
        return START_NOT_STICKY
    }
    private fun notification(t: RestTimer, left: Long): Notification {
        val workout = preview == null && controller.state.draft != null
        val b = Notification.Builder(this, if (workout) WorkoutReminderRuntime.CHANNEL else QUIET_CHANNEL).setSmallIcon(com.petegym.companion.R.drawable.ic_workout_notification)
            .setContentTitle((if (preview != null) "Test · " else if (workout) "Workout in progress · " else "") + if (t.kind == RestKind.BETWEEN_SETS) "Between-set rest" else "Between-exercise rest")
            .setContentText(if (t.mode == RestMode.PAUSED) "Paused · ${time(left)}" else time(left))
            .setContentIntent(openApp()).setOngoing(true).setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
        if (t.mode == RestMode.RUNNING) b.setWhen(System.currentTimeMillis() + left).setUsesChronometer(true).setChronometerCountDown(true)
        for ((label, action) in listOf((if (t.mode == RestMode.PAUSED) "Resume" else "Pause") to (if (t.mode == RestMode.PAUSED) "resume" else "pause"), "Skip" to "skip")) {
            val i = Intent(this, RestTimerService::class.java).setData(Uri.parse("petegym-rest:${t.id}:$action")).putExtra("timer", t.id).putExtra("action", action)
            b.addAction(Notification.Action.Builder(null, label, PendingIntent.getService(this, action.hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build())
        }
        return b.build()
    }
    private fun openApp() = WorkoutReminderRuntime.openApp(this)
    private fun schedule() { handler.removeCallbacks(pulse); handler.post(pulse) }
    private fun releaseWake() { if (wake?.isHeld == true) wake?.release() }
    private fun finishService() {
        deliberateStop = true
        if (active === this) active = null
        handler.removeCallbacks(pulse); releaseWake(); notices.cancel(WARNING); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
    }
    override fun onDestroy() {
        val ownedRuntime = active === this
        if (ownedRuntime) active = null
        handler.removeCallbacks(pulse); releaseWake()
        if (ownedRuntime && !deliberateStop && preview == null) controller.updateRest { RestTimers.recover(it, SystemClock.elapsedRealtime(), controller.timerBoot()) }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?) = null

    companion object {
        private var active: RestTimerService? = null
        private const val ONGOING = 4101
        private const val WARNING = 4102
        private const val QUIET_CHANNEL = "rest-countdown-v1"
        private const val SOUND_CHANNEL = "rest-five-second-v2"
        fun isActive() = active != null
        fun refreshWorkout() { active?.let { it.lastWorkoutText = null; it.schedule() } }
        fun createChannels(context: Context) {
            context.getSystemService(NotificationManager::class.java).apply {
                createNotificationChannel(NotificationChannel(QUIET_CHANNEL, "Rest countdown", NotificationManager.IMPORTANCE_LOW).apply { setSound(null, null) })
                val old = getNotificationChannel("rest-five-second-v1")
                createNotificationChannel(NotificationChannel(SOUND_CHANNEL, "Five-second rest warning", old?.importance ?: NotificationManager.IMPORTANCE_HIGH).apply {
                    setSound(Uri.parse("android.resource://${context.packageName}/raw/rest_warning"), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).build())
                    if (old != null) { enableVibration(old.shouldVibrate()); vibrationPattern = old.vibrationPattern; enableLights(old.shouldShowLights()); lightColor = old.lightColor }
                })
            }
        }
        fun sync(context: Context, timer: RestTimer?) {
            val workout = (context.applicationContext as? GymApplication)?.controller?.state?.draft != null
            if ((timer == null || timer.mode !in setOf(RestMode.RUNNING, RestMode.PAUSED)) && !workout) {
                active?.finishService(); return
            }
            active?.let { it.preview = null; it.schedule(); return }
            try { context.startForegroundService(Intent(context, RestTimerService::class.java)) }
            catch (_: Exception) {
                (context.applicationContext as? GymApplication)?.controller?.apply {
                    reportWorkoutNotice("Workout/rest service could not start. Keep the app open; background notifications are unavailable.")
                    if (timer != null) updateRest { RestTimers.recover(it, SystemClock.elapsedRealtime(), timerBoot()) }
                }
            }
        }
        fun time(ms: Long): String { val seconds = ms / 1000 + if (ms % 1000 > 0) 1 else 0; return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}" }
    }
}
