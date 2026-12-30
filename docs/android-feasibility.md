> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Android feasibility: shared folder and rest warning

Assessment date: 22 November 2026 (Asia/Bangkok). Requirements: DAT-01–07, TMR-01–09; acceptance AT-19–22. Status: documentation research and engineering proposal, **not a built or device-verified implementation**.

## 1. Recommendation and assumptions

Use native Android adapters for Storage Access Framework (SAF), a user-visible foreground rest service, notifications and sound. Keep domain/timer transitions independent of Activity lifecycle. Use immutable, validated folder revisions so an interrupted publication cannot replace the last valid state.

**Assumption:** the initial folder will be a local shared-storage subfolder accessible to both the system document picker and Pete's existing Syncthing installation. **Why:** a cloud DocumentsProvider URI alone does not establish a local path that Syncthing can mirror. The actual provider, OS version and Android/Windows folder mapping remain unknown.

**Assumption:** Android is the sole writer, as approved in DAT-04. **Why:** the proposed parent-linked revision chain detects branches but does not implement multiwriter semantic merging.

The strongest drawback is additional native and protocol code. A private SQLite database with occasional exports would be simpler, but would fail DAT-01's authoritative working-folder requirement. A UI timer alone would fail TMR-08.

## 2. Folder access: documented facts

SAF allows user-selected directory access through `ACTION_OPEN_DOCUMENT_TREE`; persist the granted read/write URI flags with `takePersistableUriPermission`. Android 11+ prevents choosing storage roots and the Download directory; use a dedicated selectable subfolder. Grants can become unusable after a document moves or is deleted. A grant is not proof of future availability: check access and report failures. [Android shared documents guide](https://developer.android.com/training/data-storage/shared/documents-files).

Document operations are provider capabilities. `renameDocument` requires rename support and may return a different URI, invalidating the old one. The API contract does not establish atomic directory-wide publication. The implementation must not translate arbitrary `content://` URIs into assumed filesystem paths or rely on POSIX locks/rename. [DocumentsContract reference](https://developer.android.com/reference/android/provider/DocumentsContract#renameDocument(android.content.ContentResolver,%20android.net.Uri,%20java.lang.String)).

## 3. Proposed portable publication protocol

This section is a design proposal, not a platform guarantee or approved existing format.

1. Store ordinary UTF-8 JSON records and original image bytes in the selected folder. Use stable UUID identities, schema versions, UTC timestamps plus timezone context, and relative media references. Keep gym/equipment/exercise identities separate; completed entries retain names/units as historical snapshots. Archive changes eligibility, never identity or retained results.
2. Publish immutable content-addressed metadata snapshots and media blobs; never rewrite a prior committed revision. For the first slice, a complete metadata snapshot per revision is simpler than a delta journal. Unique revision IDs identify commits, while SHA-256 addresses identify bytes and let revisions share unchanged state/media. Do not copy all images on every set edit.
3. Each revision has a manifest/commit containing its revision ID, writer ID, increasing sequence, parent commit digest, schema version and state/media blob digests and byte lengths. If relative paths are accepted, reject traversal and absolute paths. Also reject duplicate IDs, missing references, invalid units and invalid relationship targets. The complete reachable blob set must reconstruct that revision.
4. Write payload blobs first. Close each stream; independently reopen and verify bytes through the provider. Write the commit/completion marker last, with a digest covering its canonical manifest content. Reopen and validate the marker and payloads before reporting a save complete. Partial marker writes remain invalid. Unique immutable files avoid requiring atomic replacement or rename. The desktop spike may combine manifest and marker into one hash-validated commit document rather than add an unnecessary second mutable file.
5. Readers enumerate candidate completion markers. A revision is eligible only if its marker, manifest, schema, hashes and reference graph all validate. A marker arriving through Syncthing before payloads is an incomplete revision to retry, not an empty dataset. Continue using the last valid ancestor. Do not trust directory timestamps or a mutable `latest.json` pointer as authority.
6. A child may activate only after its parent chain validates. If two valid children branch from one parent, report a conflict and stop new durable writes until resolved; never silently choose by modified time. Unknown newer schema makes the folder read-only. Preserve conflict copies for diagnosis.
7. Keep previous committed revisions and originals. No automatic cleanup until retention and recovery policies are agreed and tested. Windows initially reads; it never writes manifests. A rebuildable private query cache is allowed, but deleting it must not lose any acknowledged data.
8. Draft session values and checked completed values remain distinct. Finishing saves only checked entries and preserves skipped plan context. If folder publication fails, retain the in-memory draft with a visible unsaved state; never claim it reached Syncthing or silently switch authority to a private database. Photo capture is acknowledged only after its original bytes are durably published.

AI credentials belong exclusively in protected private storage, outside these manifests, logs and media. Runtime scheduling indexes can be private caches, but acknowledged durable session/timer state must remain reconstructable from the folder. Shared-folder revocation must not erase an already running native rest deadline; saving further work must report the failure.

## 4. Timer service: documented constraints

Android 14+ requires foreground-service type declarations and corresponding permissions. `shortService` has an approximately three-minute limit, so it is unsuitable for freely extended or paused rests. `health` includes prerequisite sensor/activity permissions; do not request unrelated sensor privileges merely to unlock a timer. A valid uncategorized user-visible timer can be evaluated under `specialUse`, with its subtype rationale declared; Google Play review is a separate distribution requirement. This is a proposed selection to validate, not a claim of Play approval. [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types).

Start the service from the visible user interaction that completes a set; Android 12+ restricts background service starts. Handle start failure explicitly. Do not assume a receiver can freely restart it later. [Background start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start).

Request notification permission in context on Android 13+. Denial does not itself prohibit starting an FGS, but its notice is absent from the notification drawer; therefore denial prevents satisfying the ordinary ongoing-countdown requirement and must be reported. [Notification permission](https://developer.android.com/develop/ui/compose/notifications/notification-permission).

`SCHEDULE_EXACT_ALARM` is user-granted special access; check `canScheduleExactAlarms` and handle revocation, which cancels future exact alarms. `USE_EXACT_ALARM` has restricted use cases. Avoid selecting it merely to skip user authorization. [Scheduling alarms](https://developer.android.com/develop/background-work/services/alarms).

Even `setExactAndAllowWhileIdle` is frequency-limited and may be delayed in low-power idle. Repeated 60-second rests, or warning and finish alarms only five seconds apart, cannot be claimed reliable from that API alone. [AlarmManager reference](https://developer.android.com/reference/android/app/AlarmManager#setExactAndAllowWhileIdle(int,%20long,%20android.app.PendingIntent)).

**Important limit:** Doze ignores ordinary wake locks. A foreground service does not by itself establish exemption from device-wide Doze. Android documents user-configured battery-optimization exemption as enabling partial wake locks in Doze; it also documents `setAlarmClock` as firing normally and exiting Doze. Therefore the proposed service/wake-lock path needs actual power-state validation, and may require an explicitly explained user battery setting. An alternative spike can evaluate a genuine user-visible `setAlarmClock` warning at deadline minus 5s, including its system next-alarm presentation and exact-alarm access. Do not silently choose alarm-clock UX or request power exemption as if already approved. [Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby).

## 5. Proposed native timer implementation

- One active rest state per session: timer ID, source set ID, revision/generation, rest kind, running/paused state, remaining duration, warning status and deadline. Both 60s and 120s defaults warn at deadline minus 5s. Rendering uses a computed remainder, not decrementing a UI counter.
- During the same boot use `SystemClock.elapsedRealtime()` for the deadline, so manual clock/timezone changes do not alter rest length. Keep wall-clock context and boot/recovery metadata to detect stale monotonic values. After reboot, recover session data but do not pretend a minutes-old rest remains active; the exact recovery choice must be made explicit in the implementation decision log.
- Evaluate a `specialUse` foreground service for the active rest, launched while visible. Hold a timeout-bounded partial wake lock only while running when needed to meet screen-off timing; release on pause, skip, finish and service teardown. Recompute its bounded timeout after duration edits. Foreground status alone is not a CPU wake lock. Minimize wake-lock duration because of battery impact. [Wake-lock guidance](https://developer.android.com/develop/background-work/background-tasks/awake/wakelock).
- The service schedules against the stored monotonic deadline, drives the ongoing notification and emits the five-second sound natively. Use quiet countdown updates and a separate explicit warning path so every second does not make noise. A notification chronometer may reduce redraws but is a display, not the warning scheduler.
- Cancel/replace callbacks by timer generation. Serialize adjustments, pause/resume, skip and new-set events; callbacks must validate the current timer/generation before sound. Unit tests cover deduplication and stale events. Audio playback and persistent event writes cannot form one atomic transaction: crash-at-warning behavior must be documented rather than promised as exactly-once audible delivery.
- Do not bypass DND, muted volume or user notification settings silently. Record the audio usage/channel, volume and device settings for testing. Do not fabricate delivery after service stop/force-stop. Expose interrupted rest when recovered. A fallback alarm may aid recovery but is not the basis for a hard five-second guarantee.

## 6. Smallest executable proofs and required evidence

| Proof | Build/test procedure | Pass evidence |
|---|---|---|
| SAF folder ownership | Select a dedicated real local folder, publish gym + two exact machines + routine + partially completed session + sample original photo; kill/restart app and rebuild from folder only | Persisted grant works; identical stable IDs, completed values and media hashes after private cache deletion |
| Interrupted publication | Fault-inject after each payload, manifest and marker step; corrupt/truncate individual files; reorder sync arrivals | Reader retains last valid ancestor and visibly retries/rejects invalid revisions; no empty replacement or history loss |
| Receiver parse | Mirror the chosen Android folder through the existing Syncthing setup and use an independent Windows validator | Actual receiver records/media and hashes match; no credentials; demonstrate marker-before-payload recovery |
| Folder errors | Revoke grant, move folder, deny provider writes, remove media, introduce conflict branch/new schema | Visible specific error; no silent alternate authority; old valid data retained |
| Native warning | Run repeated 60s/120s rests on S24 Ultra while foreground, another app open, screen off, and battery saver/idle | Logs show target and actual warning elapsed timestamps; human confirms audible sound at 00:05; notification represents the same timer |
| Timer edges | Adjust across warning threshold; pause/resume near 5s; new set while running; uncheck; add/skip final set; finish; kill/reboot | Explicit chosen semantics; no stale/repeated warning; unchecked work is never created by rest controls |
| Permissions/audio | Deny notifications; revoke exact-alarm access if used; mute/DND; stop foreground task | Accurate visible limitation and recovery behavior, no claim of guaranteed audible delivery |

Record phone model, Android/One UI version, target SDK, build commit, notification settings, audio route/volume and power settings. Measure scheduler latency and obtain agreement on acceptable sound timing tolerance before declaring AT-21 passed. Unit tests do not prove device audio or Samsung power behavior. No Android SDK, Java or adb was on the parent's initial PATH; absence on PATH is not proof no installation exists. Native builds/device tests remain pending toolchain and device availability.

The parent is implementing a Node built-in desktop protocol spike under `spikes/portable-store` covering content-addressed state/media, parent-linked commits, incomplete/reordered transfer, corruption, missing media, unknown schemas and forks. This can prove reader/protocol behavior on the host filesystem; it does not prove SAF provider durability or actual Syncthing receipt.

## 7. Current conclusion

Both requirements have plausible native implementation paths. The highest risks are actual SAF-provider/Syncthing compatibility and repeated screen-off warning delivery under Samsung power management. Neither is proven by documentation. Continue domain/schema tests and native adapter construction independently; require the real selected folder and target device to close AT-21/22.
