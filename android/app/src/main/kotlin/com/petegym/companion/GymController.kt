package com.petegym.companion

import android.app.Application
import android.net.Uri
import android.net.ConnectivityManager
import android.os.SystemClock
import android.provider.Settings
import com.petegym.companion.rest.RestTimerService
import com.petegym.companion.rest.WorkoutReminderRuntime
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.petegym.companion.core.*
import com.petegym.companion.storage.SafFolder
import com.petegym.companion.storage.PrivateTrainingFile
import com.petegym.companion.storage.PrivateMediaFolder
import java.io.File
import com.petegym.companion.photos.PhotoSelectionException
import com.petegym.companion.photos.PhotoMedia
import com.petegym.companion.ai.*
import java.util.concurrent.Executors
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class GymController(application: Application, restoreSavedFolder: Boolean) : AndroidViewModel(application) {
    constructor(application: Application) : this(application, true)
    companion object { private val writer = Executors.newSingleThreadExecutor() }
    private val network = Executors.newSingleThreadExecutor()
    private val photoReads = Executors.newSingleThreadExecutor()
    private val foregroundRequests = ForegroundRequestGate()
    private var appResumed by mutableStateOf(false)
    @Volatile private var connectionProbe: RequestCancellation? = null
    private val ai by lazy { ChatGptClient(getApplication<Application>()) }
    var state by mutableStateOf(GymState()); private set
    var folderLabel by mutableStateOf<String?>(null); private set
    var error by mutableStateOf<String?>(null); private set
    var pending by mutableIntStateOf(0); private set
    var writable by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    var generation by mutableIntStateOf(0); private set
    var importing by mutableStateOf(false); private set
    var planningTurns by mutableStateOf<List<PlanningTurn>>(emptyList()); private set
    var workoutProposal by mutableStateOf<WorkoutProposal?>(null); private set
    var planningError by mutableStateOf<String?>(null); private set
    private var proposalContext: String? = null
    private var conversationGym: String? = null
    @Volatile private var planningEpoch = 0L
    private var planningInFlight = false
    var aiBusy by mutableStateOf(false); private set
    var ellipticalReview by mutableStateOf<EllipticalResult?>(null); private set
    var ellipticalBusy by mutableStateOf(false); private set
    var ellipticalMessage by mutableStateOf<String?>(null); private set
    @Volatile private var ellipticalEpoch = 0L
    @Volatile private var ellipticalPreparation: RequestCancellation? = null
    private var ellipticalGeneration = -1
    var auth by mutableStateOf(AuthStatus(false, "Not connected")); private set
    var models by mutableStateOf<List<AiModel>>(emptyList()); private set
    var modelId by mutableStateOf<String?>(null); private set
    var aiMessage by mutableStateOf<String?>(null); private set
    var restNow by mutableLongStateOf(SystemClock.elapsedRealtime()); private set
    var timerMessage by mutableStateOf<String?>(null); private set
    var workoutNoticeMessage by mutableStateOf<String?>(null); private set
    var workoutNavigation by mutableIntStateOf(0); private set
    private val main = Handler(Looper.getMainLooper())
    private val requestHistorySweep = object : Runnable {
        override fun run() { if (appResumed) { refreshRequestHistory(); main.postDelayed(this,60_000) } }
    }
    private val executor = writer
    private val prefs = application.getSharedPreferences("working-folder", 0)
    private val modelPrefs = application.getSharedPreferences("assistant-ui", 0)
    private val requestHistoryPrefs = application.getSharedPreferences("assistant-request-history", 0)
    var recentAiRequests by mutableStateOf<List<RecentAiRequest>>(emptyList()); private set
    var requestHistoryWarning by mutableStateOf<String?>(null); private set
    fun refreshRequestHistory() {
        try {
            val raw = requestHistoryPrefs.getString("requests",null)
            val stored = raw?.let { Json.decodeFromString<List<RecentAiRequest>>(it) }.orEmpty()
            recentAiRequests = RecentAiRequests.current(stored,System.currentTimeMillis())
            if (stored != recentAiRequests) requestHistoryPrefs.edit().putString("requests",Json.encodeToString(recentAiRequests)).apply()
            requestHistoryWarning = null
        } catch (_: Exception) { requestHistoryWarning = "Recent requests could not be loaded."; recentAiRequests = emptyList() }
    }
    private fun rememberAiRequest(request: String) {
        refreshRequestHistory()
        if (requestHistoryWarning != null) return
        val gym = state.gyms.find { it.id == state.selectedGymId } ?: return
        val now = System.currentTimeMillis()
        recentAiRequests = RecentAiRequests.current(listOf(RecentAiRequest(java.util.UUID.randomUUID().toString(),gym.id,gym.name,request,now))+recentAiRequests,now)
        requestHistoryPrefs.edit().putString("requests",Json.encodeToString(recentAiRequests)).apply()
    }
    var workoutRemindersEnabled by mutableStateOf(modelPrefs.getBoolean("workout-reminders-enabled",true)); private set
    var workoutReminderMinutes by mutableIntStateOf(modelPrefs.getInt("workout-reminder-minutes",5).coerceIn(1,120)); private set
    private val workoutRuntimeEnabled = restoreSavedFolder && application is GymApplication
    val workoutNotificationsAvailable get() = workoutRuntimeEnabled
    fun configureWorkoutReminders(enabled: Boolean, minutes: Int) {
        require(minutes in 1..120)
        workoutRemindersEnabled = enabled; workoutReminderMinutes = minutes
        modelPrefs.edit().putBoolean("workout-reminders-enabled",enabled).putInt("workout-reminder-minutes",minutes).apply()
        syncWorkoutRuntime(state,state)
    }
    fun openWorkoutFromNotification() { workoutNavigation++ }
    fun consumeWorkoutNavigation() { workoutNavigation = 0 }
    fun reportWorkoutNotice(message: String) { workoutNoticeMessage = message }
    fun refreshWorkoutNotifications() { workoutNoticeMessage = null; syncWorkoutRuntime(state,state); RestTimerService.refreshWorkout() }
    private fun syncWorkoutRuntime(before: GymState, after: GymState, restart: Boolean = false) {
        if (!workoutRuntimeEnabled) return
        WorkoutReminderRuntime.sync(getApplication(),before,after,if (workoutRemindersEnabled) workoutReminderMinutes else 0,restart)
        RestTimerService.sync(getApplication(),after.rest)
    }
    var automaticPhotoAnalysis by mutableStateOf(modelPrefs.getBoolean("automatic-photo-analysis", false)); private set
    var photoAnalysisJobs by mutableStateOf<List<PhotoAnalysisJob>>(emptyList()); private set
    var photoAnalysisMessage by mutableStateOf<String?>(null); private set
    var deletingPhoto by mutableStateOf(false); private set
    var photoDeletionMessage by mutableStateOf<String?>(null); private set
    private val cleanupFile = PrivateTrainingFile(File(application.filesDir,"photo-delete-cleanup.json"))
    private var cleanupNames = emptySet<String>() // Accessed only on the training writer.
    @Volatile private var cleanupPending = false
    private var cleanupHealthy = true
    private var cleanupLoaded = !restoreSavedFolder
    private var cleanupScheduled by mutableStateOf(false)
    val canDeletePhoto get() = writable && !failed && pending == 0 && !loading && !importing && !deletingPhoto && !cleanupScheduled && cleanupLoaded && cleanupHealthy
    private val analysisFile = PrivateTrainingFile(File(application.filesDir, "photo-analysis-queue.json"))
    private val analysisIO = Executors.newSingleThreadExecutor()
    private var analysisLoaded by mutableStateOf(!restoreSavedFolder)
    private var analysisHealthy by mutableStateOf(true)
    private var analysisPaused by mutableStateOf(false)
    val galleryAnalysisStatus: PhotoQueueStatus? get() {
        if (!analysisHealthy) return PhotoQueueStatus(photoAnalysisMessage ?: "Analysis queue unavailable. Originals are saved.")
        val ids = state.photos.filter { it.gymId == state.selectedGymId }.map { it.id }.toSet()
        val jobs = photoAnalysisJobs.filter { it.photoId in ids }
        val saved = jobs.any { it.phase in setOf(AnalysisPhase.READY, AnalysisPhase.SAVING) }
        val wait = when {
            !analysisLoaded -> "Opening analysis queue"
            loading || !writable || failed -> "Phone data unavailable; resolve the save error"
            importing || deletingPhoto || pending > 0 -> "Waiting for phone data to finish saving"
            !appResumed -> "Waiting for this app to be active"
            !saved && (!auth.planEnabled || modelId == null) -> "Connect ChatGPT and choose a model in Settings"
            !saved && aiBusy -> "Waiting for the current request"
            else -> null
        }
        return PhotoQueueStatus.from(jobs, automaticPhotoAnalysis, analysisPaused, wait)
    }
    private var photoRequestId: String? = null
    @Volatile private var photoRequestEpoch = 0L
    private var pumpScheduled = false
    private var applyingPhotoId: String? = null
    private val navigationPrefs = application.getSharedPreferences("navigation-ui", 0)
    var availableMinutes by mutableStateOf(navigationPrefs.getInt("available-minutes", 0).takeIf { it in 1..1440 }); private set
    fun chooseAvailableMinutes(value: Int?) {
        if (value != null && value !in 1..1440) return
        availableMinutes = value
        navigationPrefs.edit().putInt("available-minutes", value ?: 0).apply()
    }
    private val codec = Json { encodeDefaults = true }
    private val liveStore = LiveTrainingStore(PrivateTrainingFile(File(application.filesDir, "training-live.json")))
    private val mediaStore = PrivateMediaFolder(File(application.filesDir, "training-media"))
    private val reportExecutor = Executors.newSingleThreadExecutor()
    @Volatile private var durableState: GymState? = null
    var reportPending by mutableIntStateOf(0); private set
    var reportMessage by mutableStateOf<String?>(null); private set
    var reportFolderLabel by mutableStateOf<String?>(null); private set
    @Volatile private var failed = false
    private var folderUri: String? = null
    private var editRevision = 0L
    private var snapshotWriter = newSnapshotWriter()
    val canRetrySaving get() = failed && !loading && !importing && pending == 0
    private fun newSnapshotWriter() = LatestSnapshotWriter<GymState>(executor, save = { next ->
        check(!failed) { "An earlier save failed" }
        val started = SystemClock.elapsedRealtime()
        val previous = durableState
        liveStore.save(next)
        durableState = next
        Log.i("GymSave", "local verified millis=" + (SystemClock.elapsedRealtime() - started))
        if (previous != null && next.sessions.size > previous.sessions.size) main.post { publishReport(next) }
    }, saved = { revision -> main.post { pending = (editRevision - revision).coerceIn(0, Int.MAX_VALUE.toLong()).toInt(); schedulePhotoAnalysis(); schedulePhotoCleanup() } },
        failure = { e -> failed = true; main.post { pending = 0; writable = false
            error = "Not saved on this phone: " + e.message + ". Your changes remain on this screen. Retry saving before closing the app." } })

    fun retryLocalSave() {
        if (!failed || pending > 0 || loading || importing) return
        failed = false; writable = true; error = null; snapshotWriter = newSnapshotWriter()
        pending = 1; editRevision++; snapshotWriter.submit(editRevision, state)
    }
    fun updateReportCopy() {
        if (pending > 0 || failed || loading || importing) { reportMessage = "Wait for the local save before updating reports."; return }
        durableState?.let { publishReport(it) }
    }
    private fun publishReport(saved: GymState) {
        val target = folderUri ?: run { reportMessage = "Choose a report folder in Settings to make a desktop copy."; return }
        val snapshot = saved.copy(draft = null, rest = null)
        reportPending++; reportMessage = "Updating desktop report copy…"
        reportExecutor.execute {
            try {
                val folder = SafFolder(getApplication<Application>().contentResolver, Uri.parse(target))
                for (photo in snapshot.photos) {
                    val original = mediaStore.verifiedFile(photo.fileName, photo.sha256)
                    folder.writeNewStream(photo.fileName) { original.inputStream() }
                }
                val report = PortableStore(folder, mediaRefs = PhotoDomain::mediaRefs) { GymDomain.validate(codec.decodeFromString<GymState>(it)) }
                val current = report.load()
                val key = "head-" + PortableStore.hash(target.toByteArray())
                val acknowledged = prefs.getString(key, null)
                check(current.warnings.isEmpty() && (acknowledged == null || acknowledged in current.ancestors)) { "Report folder is incomplete or behind its last verified copy." }
                val result = report.save(codec.encodeToString(snapshot), current.head)
                check(prefs.edit().putString(key, result.head).commit()) { "Cannot save report recovery marker" }
                main.post { reportPending--; reportMessage = "Desktop report copy verified locally. Syncthing delivery is not checked." }
            } catch (e: Exception) { main.post { reportPending--; reportMessage = "Phone data is saved; desktop report copy failed: " + e.message } }
        }
    }
    init {
        if (restoreSavedFolder) {
            executor.execute {
                try {
                    cleanupNames = cleanupFile.read()?.let { codec.decodeFromString<List<String>>(it.toString(Charsets.UTF_8)).toSet() }.orEmpty()
                    require(cleanupNames.all { Regex("media-[a-f0-9]{64}\\.(jpg|png|webp|heic|heif)").matches(it) })
                    cleanupPending = cleanupNames.isNotEmpty()
                    main.post { cleanupLoaded = true; schedulePhotoCleanup() }
                } catch (_: Exception) { main.post { cleanupHealthy = false; photoDeletionMessage = "Photo cleanup record could not be opened. Existing originals were preserved." } }
            }
            analysisIO.execute {
                try {
                    val jobs = analysisFile.read()?.let { codec.decodeFromString<List<PhotoAnalysisJob>>(it.toString(Charsets.UTF_8)) }.orEmpty()
                    val recovered = PhotoAnalysisQueue.recover(jobs)
                    main.post { analysisLoaded = true; analysisPaused = recovered.any { it.phase == AnalysisPhase.INTERRUPTED }; savePhotoJobs(recovered) { schedulePhotoAnalysis() } }
                } catch (_: Exception) { main.post { analysisHealthy = false; photoAnalysisMessage = "Cannot open the analysis queue. Photos and training data were preserved." } }
            }
            open(prefs.getString("uri", null)?.let(Uri::parse))
            network.execute { try { val status = ai.status(); main.post { auth = status; if (status.planEnabled) refreshModels() } } catch (_: Exception) { main.post { aiMessage = "Unable to open private account settings. Sign in again." } } }
        }
    }

    fun report(message: String) { error = message }
    fun reportTimer(message: String) { timerMessage = message }
    private fun navigationKey(uri: String) = "gym-${PortableStore.hash(uri.toByteArray())}"
    private fun rememberGym() {
        navigationPrefs.edit().putString("gym-local", state.selectedGymId).apply()
    }
    fun selectGym(id: String) {
        if (!writable || failed || loading || importing || pending > 0) { report("Wait until the working folder is ready."); return }
        try {
            state = GymDomain.selectGym(state, id)
            if (conversationGym != state.selectedGymId) clearPlanningConversation()
            rememberGym()
            schedulePhotoAnalysis()
            error = null
        } catch (e: Exception) { report(e.message ?: "Unable to select gym") }
    }
    fun timerBoot() = Settings.Global.getInt(getApplication<Application>().contentResolver, Settings.Global.BOOT_COUNT, 0)
    fun checkWorkoutSet(itemId: String, setId: String, checked: Boolean) {
        change { previous -> RestTimers.afterCheck(previous,
            GymDomain.checkSet(previous, itemId, setId, checked, java.time.Instant.now().toString()),
            itemId, setId, checked, SystemClock.elapsedRealtime(), timerBoot()) }
    }
    fun timerAction(action: String, expectedId: String? = state.rest?.id) {
        if (state.rest?.id != expectedId) return
        val now = SystemClock.elapsedRealtime()
        updateRest { t -> when (action) {
            "pause" -> RestTimers.pause(t, now)
            "resume" -> RestTimers.resume(t, now, timerBoot())
            "plus" -> RestTimers.adjust(t, 15_000, now)
            "minus" -> RestTimers.adjust(t, -15_000, now)
            "skip" -> null
            else -> t
        } }
    }
    fun updateRest(action: (RestTimer) -> RestTimer?) {
        val current = state.rest ?: return
        val next = try { action(current) } catch (_: ArithmeticException) { reportTimer("Rest duration is too large. The current rest was preserved."); return }
        if (next == current) return
        if (writable && !failed && !loading && !importing) change { it.copy(rest = next) }
        else {
            state = state.copy(rest = next)
            timerMessage = "Rest changed on this device; working-folder save is unavailable."
            RestTimerService.sync(getApplication(), next)
        }
    }
    fun restPulse(now: Long) { restNow = now }
    fun enterWorkoutRow(itemId: String, setId: String? = null) {
        if (state.rest != null && RestTimers.moveTo(state, itemId, setId).rest == null) updateRest { null }
    }
    fun addWorkoutSet(itemId: String) { change { GymDomain.addSet(it.copy(rest = null), itemId) } }
    internal fun setAppResumed(resumed: Boolean) {
        appResumed = resumed
        main.removeCallbacks(requestHistorySweep)
        if (resumed) requestHistorySweep.run()
        foregroundRequests.setResumed(resumed)
        if (resumed && auth.planEnabled && models.isEmpty()) refreshModels()
        if (resumed) schedulePhotoAnalysis()
        if (resumed && !loading && writable) {
            if (getApplication<Application>().getSystemService(android.app.NotificationManager::class.java).areNotificationsEnabled()) workoutNoticeMessage = null
            syncWorkoutRuntime(state,state)
        }
    }

    private fun awaitSignInNetwork(cancellation: RequestCancellation) {
        main.post { aiMessage = "Return to Pico:Gym to finish the connection. Waiting for this app's network access." }
        val connectivity = getApplication<Application>().getSystemService(ConnectivityManager::class.java)
        foregroundRequests.awaitReady(cancellation) { connectivity.activeNetwork != null }
        main.post { aiMessage = "Finishing connection…" }
    }
    fun open(uri: Uri?) {
        if (pending > 0 || reportPending > 0 || loading || importing || aiBusy || failed) { report("Save or retry current changes and wait for active work before changing the report folder."); return }
        loading = true; writable = false; error = null
        executor.execute {
            try {
                val existing = liveStore.load()
                val data = if (existing != null) existing else {
                    val imported = if (uri == null) GymState() else {
                        val folder = SafFolder(getApplication<Application>().contentResolver, uri)
                        val importedStore = PortableStore(folder, mediaRefs = PhotoDomain::mediaRefs) { GymDomain.validate(codec.decodeFromString<GymState>(it)) }
                        val result = importedStore.load()
                        val key = "head-" + PortableStore.hash(uri.toString().toByteArray())
                        val acknowledged = prefs.getString(key, null)
                        check(result.warnings.isEmpty() && (acknowledged == null || acknowledged in result.ancestors)) { "Existing report data is incomplete; it was preserved and not imported." }
                        val value = result.payload?.let { GymDomain.migrate(codec.decodeFromString<GymState>(it)) } ?: GymState()
                        for (photo in value.photos) {
                            check(folder.openRead(photo.fileName).use(MediaStreams::hash) == photo.sha256) { "Original photo checksum mismatch" }
                            mediaStore.writeNewStream(photo.fileName) { folder.openRead(photo.fileName) }
                        }
                        if (result.head != null) check(prefs.edit().putString(key, result.head).commit()) { "Cannot save import marker" }
                        value
                    }
                    liveStore.save(imported)
                    imported
                }
                durableState = data; folderUri = uri?.toString(); failed = false
                val edit = prefs.edit()
                if (uri == null) edit.remove("uri") else edit.putString("uri", uri.toString())
                check(edit.commit()) { "Cannot save report folder setting" }
                val preferred = navigationPrefs.getString("gym-local", null)
                    ?: uri?.let { navigationPrefs.getString(navigationKey(it.toString()), null) }
                val displayed = GymNavigation.restore(data, preferred)
                main.post {
                    val previousState = state
                    state = displayed; clearPlanningConversation(); generation++; editRevision = 0; snapshotWriter = newSnapshotWriter()
                    folderLabel = "On this phone"; reportFolderLabel = uri?.lastPathSegment
                    loading = false; writable = true
                    syncWorkoutRuntime(previousState,displayed,previousState.draft == null)
                    schedulePhotoAnalysis()
                    schedulePhotoCleanup()
                    displayed.rest?.let { timer ->
                        val recovered = RestTimers.recover(timer, SystemClock.elapsedRealtime(), timerBoot())
                        if (recovered != timer) { timerMessage = "Rest interrupted. Resume it explicitly when ready."; updateRest { recovered } }
                    }
                }
            } catch (e: Exception) { main.post { loading = false; writable = false; error = "Cannot open local training data: " + e.message + ". Existing files were preserved." } }
        }
    }
    fun change(action: (GymState) -> GymState): Boolean {
        if (!writable || failed || importing || loading) { report("Local training data is not ready for changes. Your displayed data has been preserved."); return false }
        val previousState = state
        val previousRest = state.rest
        val next = try { RestTimers.reconcile(action(state)).also { GymDomain.validate(it) } }
            catch (e: Exception) { report(e.message ?: "Unable to apply change"); return false }
        if (next == state) return true
        val previousGym = state.selectedGymId
        state = next; pending++; editRevision++; error = null
        if (previousGym != next.selectedGymId) { rememberGym(); clearPlanningConversation() }
        try { snapshotWriter.submit(editRevision, next) }
        catch (e: Exception) {
            failed = true; pending = 0; writable = false
            error = "Not saved on this phone: ${e.message}. Your changes remain on this screen. Retry saving before closing the app."
        }
        // Service-start failure can synchronously produce an INTERRUPTED mutation. Queue this
        // snapshot first so reentrant transitions cannot publish an older RUNNING state last.
        if (workoutRuntimeEnabled) syncWorkoutRuntime(previousState,next)
        else if (previousRest != next.rest) RestTimerService.sync(getApplication(), next.rest)
        return true
    }

    fun importGallery(uris: List<Uri>, area: String, sample: Boolean) {
        if (state.rest?.mode in setOf(RestMode.RUNNING, RestMode.PAUSED)) { report("Skip the active rest before importing photos."); return }
        if (!writable || pending > 0 || importing || loading || (!analysisLoaded && analysisHealthy)) { report("Wait for phone data and the import queue to be ready."); return }
        val original = state
        val snapshot = try {
            if (sample && original.gyms.none { it.id == original.selectedGymId && it.sample && !it.archived }) {
                require(original.draft == null) { "Finish or discard your current workout before opening the separate sample gym." }
                val existing = original.gyms.firstOrNull { it.sample && !it.archived }
                if (existing != null) GymDomain.selectGym(original, existing.id)
                else GymDomain.addGym(original, "Photo import test", "Sample photos — not a real gym").let { created ->
                    created.copy(gyms = created.gyms.map { if (it.id == created.selectedGymId) it.copy(sample = true) else it })
                }
            } else original
        } catch (e: Exception) { report(e.message ?: "Unable to prepare photo import"); return }
        val gym = snapshot.gyms.firstOrNull { it.id == snapshot.selectedGymId && !it.archived }
            ?: run { report("Select an active gym first."); return }
        importing = true; error = null
        executor.execute {
            var saved = original
            var working = snapshot
            var count = 0
            val skipped = mutableListOf<String>()
            try {
                val folder = mediaStore
                for ((index, uri) in uris.withIndex()) {
                    val photo = try { PhotoMedia.stagePhoto(getApplication<Application>().contentResolver, uri,
                        File(getApplication<Application>().cacheDir, "gallery-staging"), gym.id, area, sample) }
                    catch (e: PhotoSelectionException) { skipped += "Photo ${index + 1}: ${e.message}"; continue }
                    photo.use {
                        folder.writeNewStream(photo.asset.fileName) { photo.file.inputStream() }
                        val next = PhotoDomain.importPhoto(working, photo.asset)
                        liveStore.save(next)
                        durableState = next; saved = next; working = next; count++
                    }
                }
                val result = saved
                main.post { state = result; rememberGym(); importing = false; queueImportedPhotos(original, result)
                    if (skipped.isNotEmpty()) error = "Imported $count photo(s). Skipped ${skipped.size}: ${skipped.take(5).joinToString("; ")}${if (skipped.size > 5) "; more selections could not be read" else ""}. Other selections were processed; saved originals were preserved."
                }
            } catch (e: Exception) {
                val result = saved
                main.post { state = result; rememberGym(); importing = false; queueImportedPhotos(original, result); error = "Imported $count photo(s). Unable to finish: ${e.message}. Saved originals were preserved." }
            }
        }
    }

    fun photoBitmap(photoId: String, callback: (Bitmap?) -> Unit) {
        val asset = state.photos.find { it.id == photoId } ?: return
        photoReads.execute {
            try {
                val bitmap = PhotoMedia.normalizedBitmap(mediaStore.verifiedFile(asset.fileName, asset.sha256))
                main.post { callback(bitmap) }
            } catch (e: Exception) { main.post { report("Cannot open saved photo: ${e.message}"); callback(null) } }
        }
    }

    fun connect(openBrowser: (Uri) -> Unit) {
        if (aiBusy) return
        aiBusy = true; aiMessage = "Complete sign-in in your browser."
        network.execute {
            try {
                val status = ai.beginSignIn(awaitExchangeReady = ::awaitSignInNetwork) { uri -> main.post {
                    try { openBrowser(uri) } catch (_: Exception) { ai.cancelSignIn(); aiMessage = "Unable to open a browser for sign-in." }
                } }
                main.post { auth = status; aiBusy = false; aiMessage = if (status.planEnabled) "Connected. Photo analysis uses your ChatGPT plan allowance." else "Signed in, but this account did not grant plan-based inference."
                    if (status.planEnabled) refreshModels() }
            } catch (e: Exception) {
                val status = ai.status()
                val context = if (e is ChatGptException && e.code == "transport_error")
                    " [context:${PublicConnectivity.contextState(getApplication<Application>())}]" else ""
                main.post { auth = status; aiBusy = false; aiMessage = (e.message ?: "Sign-in failed. Local data was preserved.") + context }
            }
        }
    }
    fun cancelSignIn() { ai.cancelSignIn() }
    fun cancelAiRequest() {
        planningEpoch++; photoRequestEpoch++; ellipticalEpoch++
        ellipticalPreparation?.cancel()
        if (ellipticalBusy) ellipticalMessage = "Screenshot analysis cancelled. Nothing was saved."
        photoRequestId?.let { id -> analysisPaused = true; savePhotoJobs(photoAnalysisJobs.map { if (it.photoId == id) it.copy(phase = AnalysisPhase.INTERRUPTED, message = "Cancelled. Retry explicitly to send again.") else it }) }
        connectionProbe?.cancel(); ai.cancelRequests(); ai.cancelSignIn(); aiMessage = "Request cancelled. Training data was preserved."
    }
    fun analyzeEllipticalScreenshot(uri: Uri) {
        if (aiBusy || importing || loading || failed || !writable) { ellipticalMessage = "Wait for phone data and the current request to be ready."; return }
        if (!auth.planEnabled || modelId == null) { ellipticalMessage = "Connect ChatGPT and choose a model in Settings first."; return }
        val model = checkNotNull(modelId)
        val gymId = state.selectedGymId ?: return
        val openedGeneration = generation
        val epoch = ++ellipticalEpoch
        ellipticalReview = null; ellipticalBusy = true; aiBusy = true
        ellipticalMessage = "Reading screenshot… Review before saving."
        network.execute {
            try {
                val preparation = RequestCancellation(180_000)
                ellipticalPreparation = preparation
                try {
                    if (ellipticalEpoch != epoch) preparation.cancel()
                    val connectivity = getApplication<Application>().getSystemService(ConnectivityManager::class.java)
                    foregroundRequests.awaitReady(preparation) { connectivity.activeNetwork != null }
                } finally { ellipticalPreparation = null; preparation.finish() }
                val app = getApplication<Application>()
                val result = PhotoMedia.stagePhoto(app.contentResolver, uri, app.cacheDir, gymId, "", false).use { staged ->
                    val dataUrl = PhotoMedia.aiDataUrl(staged.file)
                    val response = ai.analyze(model, listOf(dataUrl), EllipticalResults.prompt, EllipticalResults.schema) { ellipticalEpoch == epoch }
                    EllipticalResult(java.util.UUID.randomUUID().toString(), java.time.Instant.now().toString(), staged.asset.sha256, model, EllipticalResults.parse(response))
                }
                main.post {
                    ellipticalBusy = false; aiBusy = false
                    if (ellipticalEpoch != epoch) return@post
                    if (generation != openedGeneration || modelId != model) {
                        ellipticalMessage = "Data or model changed. Upload again; nothing was saved."
                    } else {
                        ellipticalReview = result; ellipticalGeneration = generation
                        ellipticalMessage = "Review the captured values. Nothing is saved yet."
                    }
                    schedulePhotoAnalysis()
                }
            } catch (e: Exception) {
                val status = ai.status()
                main.post {
                    ellipticalBusy = false; aiBusy = false; auth = status
                    if (ellipticalEpoch == epoch) ellipticalMessage = e.message ?: "Screenshot analysis failed. Nothing was saved."
                    schedulePhotoAnalysis()
                }
            }
        }
    }
    fun dismissEllipticalReview() {
        if (ellipticalBusy) { ellipticalEpoch++; ellipticalPreparation?.cancel(); ai.cancelRequests() }
        ellipticalReview = null; ellipticalMessage = null
    }
    fun saveEllipticalReview(reading: EllipticalReading): Boolean {
        val result = ellipticalReview ?: return false
        if (generation != ellipticalGeneration) { ellipticalMessage = "Phone data changed. Upload again before saving."; return false }
        val saved = change { EllipticalResults.save(it, result.copy(savedAt = java.time.Instant.now().toString(), reading = reading)) }
        if (saved) { ellipticalReview = null; ellipticalMessage = "Elliptical reference saved. Today's workout entries are unchanged." }
        else ellipticalMessage = error
        return saved
    }
    fun clearPlanningConversation() {
        if (planningInFlight) cancelAiRequest()
        planningTurns = emptyList(); workoutProposal = null; planningError = null; proposalContext = null; conversationGym = state.selectedGymId
    }
    fun requestWorkout(request: String) {
        if (aiBusy || importing || loading || failed || !writable) { report("Wait for phone data and the current request to be ready."); return }
        if (!auth.planEnabled) { aiMessage = "Connect ChatGPT in Settings first."; return }
        val model = modelId ?: run { aiMessage = "Choose an account model in Settings first."; return }
        val snapshot = state; val minutes = availableMinutes
        val questionOnly = snapshot.draft != null
        val context: String
        val prompt: String
        try {
            context = if (questionOnly) WorkoutQuestions.context(snapshot, minutes) else WorkoutPlanning.context(snapshot, minutes)
            if (conversationGym != snapshot.selectedGymId) clearPlanningConversation()
            prompt = WorkoutPlanning.prompt(context, request, planningTurns, discussionOnly = questionOnly)
        } catch (e: Exception) { report(e.message ?: "Unable to prepare workout context."); return }
        val epoch = ++planningEpoch
        rememberAiRequest(request)
        workoutProposal = null; planningError = null; proposalContext = null; planningInFlight = true; aiBusy = true
        aiMessage = if (questionOnly) "Checking this gym's records…" else "Preparing a proposal for your review…"
        network.execute {
            try {
                if (planningEpoch != epoch) { main.post { planningInFlight = false; aiBusy = false }; return@execute }
                val response = ai.plan(model, prompt, WorkoutPlanning.schema)
                val proposal = if (questionOnly) WorkoutQuestions.parse(response, snapshot, minutes) else WorkoutPlanning.parse(response, snapshot, minutes)
                main.post {
                    planningInFlight = false; aiBusy = false
                    if (planningEpoch != epoch) return@post
                    val currentContext = runCatching { if (questionOnly) WorkoutQuestions.context(state, availableMinutes) else WorkoutPlanning.context(state, availableMinutes) }.getOrNull()
                    if (state.draft?.id != snapshot.draft?.id || modelId != model || currentContext != context) {
                        aiMessage = "Gym, workout or training context changed. Send your request again; nothing was applied."; return@post
                    }
                    planningTurns = (planningTurns + PlanningTurn(request, response)).takeLast(6)
                    workoutProposal = if (questionOnly) null else proposal
                    proposalContext = if (questionOnly) null else context
                    aiMessage = if (questionOnly) "Answer ready. Your workout is unchanged." else "Reply ready. Review any proposed workout before applying it."
                }
            } catch (e: Exception) {
                val status = ai.status()
                main.post { planningInFlight = false; aiBusy = false; if (planningEpoch == epoch) { auth = status; aiMessage = e.message ?: "Workout planning failed. Your training data was preserved." } }
            }
        }
    }
    fun applyWorkoutProposal(saveRoutine: Boolean): Boolean {
        val proposal = workoutProposal ?: return false
        if (aiBusy || pending > 0 || runCatching { WorkoutPlanning.context(state, availableMinutes) }.getOrNull() != proposalContext) {
            planningError = "The proposal is outdated or phone data is still saving. Request a fresh proposal after saves finish."; return false
        }
        val applied = change { WorkoutPlanning.apply(it, proposal, availableMinutes, saveRoutine, java.time.Instant.now().toString()) }
        if (applied) { workoutProposal = null; proposalContext = null }
        return applied
    }
    fun checkPublicConnection() {
        if (aiBusy) return
        aiBusy = true; aiMessage = "Checking public connection in 3 seconds…"
        val cancellation = RequestCancellation(90_000)
        connectionProbe = cancellation
        network.execute {
            try {
                repeat(30) { cancellation.check(); Thread.sleep(100) }
                val result = PublicConnectivity.check(getApplication<Application>(), cancellation)
                main.post { aiBusy = false; aiMessage = result }
            } catch (e: Exception) { main.post { aiBusy = false; aiMessage = e.message ?: "Connection check failed." } }
            finally { cancellation.finish(); if (connectionProbe === cancellation) connectionProbe = null }
        }
    }
    fun checkBrowserConnection(openBrowser: (Uri) -> Unit) {
        if (aiBusy) return
        aiBusy = true; aiMessage = "Connection test only: leave the browser open for at least 35 seconds, then return here for the result."
        val cancellation = RequestCancellation(90_000)
        connectionProbe = cancellation
        network.execute {
            try {
                val result = PublicConnectivity.browserTransportCheck(getApplication<Application>(), cancellation,
                    awaitExchangeReady = ::awaitSignInNetwork) { uri ->
                    main.post {
                        try { cancellation.check(); openBrowser(uri) }
                        catch (_: Exception) { cancellation.cancel() }
                    }
                }
                main.post { aiBusy = false; aiMessage = result }
            } catch (e: ChatGptException) { main.post { aiBusy = false; aiMessage = e.message } }
            catch (_: Exception) { main.post { aiBusy = false; aiMessage = "Browser connection check could not finish. Try again." } }
            finally { cancellation.finish(); if (connectionProbe === cancellation) connectionProbe = null }
        }
    }
    fun disconnect() {
        if (aiBusy) return
        aiBusy = true
        network.execute {
            val status = try { ai.signOut() } catch (e: Exception) { AuthStatus(false, e.message ?: "Remote revocation could not be confirmed.") }
            main.post { auth = status; models = emptyList(); modelId = null; modelPrefs.edit().remove("model-id").apply(); aiBusy = false; aiMessage = status.label }
        }
    }
    fun refreshModels() {
        if (aiBusy || !appResumed) return
        aiBusy = true
        network.execute {
            try {
                val choices = ai.models()
                main.post {
                    models = choices
                    val preferred = modelId ?: modelPrefs.getString("model-id", null)
                    modelId = preferred?.takeIf { id -> choices.any { it.id == id } }
                    if (modelId == null) modelPrefs.edit().remove("model-id").apply()
                    aiBusy = false; aiMessage = if (modelId == null) "Choose a model for image analysis." else "Image-analysis model ready."
                    schedulePhotoAnalysis()
                }
            } catch (e: Exception) { val status = ai.status(); main.post { auth = status; aiBusy = false; aiMessage = e.message ?: "Unable to list account models." } }
        }
    }
    fun selectModel(id: String) {
        if (models.any { it.id == id }) { modelId = id; modelPrefs.edit().putString("model-id", id).apply(); schedulePhotoAnalysis() }
    }

    fun chooseAutomaticPhotoAnalysis(enabled: Boolean) {
        automaticPhotoAnalysis = enabled; modelPrefs.edit().putBoolean("automatic-photo-analysis", enabled).apply()
        if (!enabled && photoAnalysisJobs.any { it.photoId == photoRequestId && it.automatic }) cancelAiRequest()
        if (enabled) { analysisPaused = false; schedulePhotoAnalysis() }
    }
    fun resumePhotoAnalysis() { analysisPaused = false; schedulePhotoAnalysis() }
    private fun queueImportedPhotos(before: GymState, after: GymState) {
        if (!automaticPhotoAnalysis) return
        val ids = after.photos.filter { p -> before.photos.none { it.id == p.id } }.map { it.id }
        if (ids.isNotEmpty()) savePhotoJobs(PhotoAnalysisQueue.enqueue(photoAnalysisJobs, ids, true)) { schedulePhotoAnalysis() }
    }
    fun deletePhoto(photoId: String): Boolean {
        if (!canDeletePhoto) { report("Wait for phone saves and photo cleanup to be ready."); return false }
        val photo = state.photos.find { it.id == photoId } ?: return false
        deletingPhoto = true
        executor.execute {
            try {
                cleanupNames = cleanupNames + photo.fileName
                saveCleanupNames()
                main.post {
                    if (change { PhotoDomain.deletePhoto(it,photoId) }) {
                        if (photoRequestId == photoId) cancelAiRequest()
                        savePhotoJobs(photoAnalysisJobs.filterNot { it.photoId == photoId })
                        photoDeletionMessage = "Photo removed. Stored-image cleanup is pending."
                    }
                    deletingPhoto = false; schedulePhotoCleanup()
                }
            } catch (_: Exception) { main.post { deletingPhoto = false; report("Cannot prepare photo deletion. The photo and original were preserved.") } }
        }
        return true
    }
    private fun saveCleanupNames() {
        val bytes = codec.encodeToString(cleanupNames.toList()).toByteArray()
        cleanupFile.write(bytes); check(cleanupFile.read()?.contentEquals(bytes) == true)
        cleanupPending = cleanupNames.isNotEmpty()
    }
    fun retryPhotoCleanup() { schedulePhotoCleanup() }
    private fun schedulePhotoCleanup() {
        if (!cleanupLoaded || !cleanupHealthy || !cleanupPending || cleanupScheduled || deletingPhoto || loading || importing || pending > 0 || failed || !writable) return
        cleanupScheduled = true
        // Earlier report publications may still need originals from their immutable snapshot.
        reportExecutor.execute { executor.execute {
            try {
                val saved = requireNotNull(liveStore.load())
                val refs = saved.photos.map { it.fileName }.toSet()
                for (name in cleanupNames) mediaStore.deleteUnreferenced(name,refs)
                cleanupNames = emptySet(); saveCleanupNames()
                main.post { cleanupScheduled = false; photoDeletionMessage = "Photo cleanup complete." }
            } catch (_: Exception) { main.post { cleanupScheduled = false; photoDeletionMessage = "Photo removed, but stored-image cleanup is pending. Retry cleanup." } }
        } }
    }

    fun analyzePhoto(photoId: String) {
        if (!analysisLoaded || !analysisHealthy || photoRequestId == photoId || state.candidates.any { it.photoId == photoId && it.state == CandidateState.PENDING }) return
        if (photoAnalysisJobs.any { it.photoId == photoId && (it.phase == AnalysisPhase.RUNNING ||
            (it.phase == AnalysisPhase.QUEUED && (!it.automatic || automaticPhotoAnalysis))) }) return
        if (photoAnalysisJobs.any { it.photoId == photoId && it.phase in setOf(AnalysisPhase.READY, AnalysisPhase.SAVING) }) return
        analysisPaused = false
        savePhotoJobs(photoAnalysisJobs.filterNot { it.photoId == photoId } + PhotoAnalysisJob(photoId, false,
            previousCandidateIds = state.candidates.filter { it.photoId == photoId }.map { it.id })) { schedulePhotoAnalysis() }
    }
    private fun savePhotoJobs(jobs: List<PhotoAnalysisJob>, saved: () -> Unit = {}) {
        if (!analysisHealthy) return
        photoAnalysisJobs = jobs
        val bytes = codec.encodeToString(jobs).toByteArray()
        analysisIO.execute {
            try { analysisFile.write(bytes); check(analysisFile.read()?.contentEquals(bytes) == true); main.post { saved() } }
            catch (_: Exception) { main.post { analysisHealthy = false; photoAnalysisMessage = "Analysis queue could not be saved. Originals and training remain safe; no new analysis will be sent."; if (photoRequestId != null) cancelAiRequest() } }
        }
    }
    private fun schedulePhotoAnalysis() {
        if (pumpScheduled) return
        pumpScheduled = true; main.postDelayed({ pumpScheduled = false; pumpPhotoAnalysis() }, 250)
    }
    private fun pumpPhotoAnalysis() {
        if (!analysisLoaded || !analysisHealthy || !appResumed || loading || deletingPhoto || !writable || failed) return
        if (importing || pending > 0) { schedulePhotoAnalysis(); return }
        val jobs = photoAnalysisJobs.filter { j -> state.photos.any { it.id == j.photoId } }
        if (jobs.size != photoAnalysisJobs.size) { savePhotoJobs(jobs) { schedulePhotoAnalysis() }; return }
        val ready = jobs.firstOrNull { j -> j.phase in setOf(AnalysisPhase.READY, AnalysisPhase.SAVING) && state.photos.any { it.id == j.photoId && it.gymId == state.selectedGymId } }
        if (ready != null) {
            if (analysisPaused) return
            if (applyingPhotoId == ready.photoId) { schedulePhotoAnalysis(); return }
            if (ready.phase == AnalysisPhase.SAVING || PhotoAnalysisQueue.hasAppliedResult(state, ready)) {
                savePhotoJobs(jobs.map { if (it.photoId == ready.photoId) it.copy(phase = AnalysisPhase.COMPLETE, suggestions = emptyList()) else it }) { schedulePhotoAnalysis() }; return
            }
            // Persist the result before applying it; process interruption never requires another AI request.
            applyingPhotoId = ready.photoId
            savePhotoJobs(jobs.map { if (it.photoId == ready.photoId) it.copy(phase = AnalysisPhase.SAVING) else it }) {
                if (state.photos.any { it.id == ready.photoId && it.gymId == state.selectedGymId } && !importing && writable && !failed) {
                    if (!change { PhotoAnalysisQueue.applySavedResult(it, ready) }) {
                        analysisPaused = true; photoAnalysisMessage = "Proposals are saved but could not be applied. Resolve the error, then resume queued analysis."; savePhotoJobs(photoAnalysisJobs.map { if (it.photoId == ready.photoId) it.copy(phase = AnalysisPhase.READY) else it })
                    }
                } else savePhotoJobs(photoAnalysisJobs.map { if (it.photoId == ready.photoId) it.copy(phase = AnalysisPhase.READY) else it })
                applyingPhotoId = null; schedulePhotoAnalysis()
            }; return
        }
        if (analysisPaused || aiBusy || photoRequestId != null) { if (!analysisPaused && jobs.any { it.phase == AnalysisPhase.QUEUED }) schedulePhotoAnalysis(); return }
        val job = PhotoAnalysisQueue.nextQueued(state, jobs, automaticPhotoAnalysis) ?: return
        if (!auth.planEnabled || modelId == null) { photoAnalysisMessage = "Connect ChatGPT and choose a model in Settings to analyze queued imports."; return }
        if (PhotoAnalysisQueue.hasAppliedResult(state, job)) { savePhotoJobs(jobs.map { if (it.photoId == job.photoId) it.copy(phase = AnalysisPhase.COMPLETE) else it }) { schedulePhotoAnalysis() }; return }
        val photo = state.photos.first { it.id == job.photoId }; val gym = state.gyms.first { it.id == photo.gymId }; val model = modelId!!
        val matchingSnapshot = state
        val referenceOptions = PhotoMatching.references(matchingSnapshot, photo.id)
        photoRequestId = job.photoId; aiBusy = true; val epoch = ++photoRequestEpoch
        savePhotoJobs(jobs.map { if (it.photoId == job.photoId) it.copy(phase = AnalysisPhase.RUNNING) else it }) {
            if (epoch != photoRequestEpoch) { photoRequestId = null; aiBusy = false; schedulePhotoAnalysis(); return@savePhotoJobs }
            photoAnalysisMessage = "Analyzing imports in the background…"
            network.execute {
                try {
                    if (epoch != photoRequestEpoch) throw ChatGptException("Photo request cancelled before preparation.")
                    val original = mediaStore.verifiedFile(photo.fileName, photo.sha256)
                    val images = mutableListOf(PhotoMedia.aiDataUrl(original))
                    val suppliedReferences = mutableListOf<PhotoMatchReference>()
                    for (group in referenceOptions.chunked(PhotoMatching.REFERENCES_PER_IMAGE)) {
                        if (epoch != photoRequestEpoch) throw ChatGptException("Photo request cancelled during preparation.")
                        val prepared = group.mapNotNull { reference ->
                            try {
                                val asset = matchingSnapshot.photos.first { it.id == reference.photoId }
                                val original = mediaStore.verifiedFile(asset.fileName, asset.sha256)
                                reference to PhotoMedia.aiReferenceDataUrl(original, reference.box)
                            } catch (_: Exception) { null } // A missing old view must not lose the new analysis.
                        }
                        if (prepared.isNotEmpty()) {
                            images += PhotoMedia.aiReferenceSheet(prepared.map { it.first.key to it.second })
                            suppliedReferences += prepared.map { it.first.copy(imageNumber = images.size) }
                        }
                    }
                    val prompt = PhotoMatching.prompt(gym.name, photo, suppliedReferences)
                    val suggestions = PhotoDomain.parseAnalysis(ai.analyze(model, images, prompt, PhotoDomain.analysisSchema,
                        isCurrent = { epoch == photoRequestEpoch }), suppliedReferences)
                    main.post { photoRequestId = null; aiBusy = false; if (epoch == photoRequestEpoch) { photoAnalysisMessage = "Proposed machines are ready for review. Compared with ${suppliedReferences.size} saved equipment views; this may cover only part of the gym. Nothing was linked or added automatically."; savePhotoJobs(photoAnalysisJobs.map { if (it.photoId == job.photoId) it.copy(phase = AnalysisPhase.READY, suggestions = suggestions) else it }) { schedulePhotoAnalysis() } } else schedulePhotoAnalysis() }
                } catch (e: Exception) {
                    val status = ai.status()
                    main.post { photoRequestId = null; aiBusy = false; auth = status; if (epoch == photoRequestEpoch) { analysisPaused = true; photoAnalysisMessage = "Analysis paused. Retry explicitly; originals are saved."; savePhotoJobs(photoAnalysisJobs.map { if (it.photoId == job.photoId) it.copy(phase = AnalysisPhase.INTERRUPTED, message = e.message ?: "Analysis failed") else it }) } }
                }
            }
        }
    }
}
