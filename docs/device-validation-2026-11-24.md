> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Device validation — 24 November 2026

Completed coordinated device checkpoint. High confirmed. Phone control released. Pete explicitly accepted the corrected edge-list icon and confirmed reminder audibility in the one-minute run; other visual/normal-use acceptance remains pending.

## Installed build and reset

Samsung SM-S928U1, app `com.petegym.companion`, version 0.6.3-photo-delete/code 9. Installed base.apk SHA256 independently matched `08e12fd974a9e00873865b47e21938fce9b6ea4a5ae2069514539bd19d200149`.

Pete explicitly authorized wiping application/training data. Installation and app-only `pm clear` succeeded. Sign-in/preferences were cleared; external Gallery and desktop/report folders were untouched. The fresh app opened writable with no gyms/workout. Disposable validation records were subsequently created through normal UI, then removed by a final authorized app-only reset. The test application was uninstalled. Independently reopened durable JSON and native UI show zero gyms/equipment/routines/sessions and no draft/rest. Phone-local atomic saves remain authoritative.

## Focused native checks

26 distinct checks passed across PhotoReviewUiTest, PhotoImportListTest, PhotoAnalysisSettingsTest, PackageIconTest, WorkoutEquipmentTest, MachineLocationTest, EquipmentRemovalUiTest and WorkoutReminderUiTest.

The initial run passed 25/26. The remaining test used an empty directory to simulate a failed atomic metadata save, but Android successfully replaced it. The fixture now uses a nonempty directory. All eight PhotoReviewUiTest cases then passed (seven overlap with the initial successes). This is 26 distinct checks, not 33. Only test source/test APK changed; installed product APK is unchanged. The initial suite preserved the real live training-file hash.

Verified scopes include photo enlargement/zoom; deletion confirmation/cancel, shared originals and failed-save retention; confirmed/ignored review removal; completed-import hiding and Import N labels; opt-in automatic-analysis queue/persistence in an isolated fixture without live HTTP; compact Add exercise and filtered catalogue Save/Cancel/repeated additions; machine location editing/photo selection; removal/restore identity and active-workout block; Finish choices; reminder settings and notification construction.

PackageIconTest proves packaged raster/adaptive resources load. It does not prove the separate edge switcher displays them.

## Live workout and reminder

Created a disposable Validation Gym 24Nov, Validation Press (Chest Press, Near windows) and Validation Circuit. Added the machine for today, entered/checkmarked 10 lb × 8, then used Finish → Add permanently and finish. Durable saved routine membership and completed history were verified, as was clearing the reminder session.

Restarting the saved routine prefilled 10 lb × 8, unchecked. Checking that row without typing completed it. The second Finish initially left the draft open; another guarded tap completed it without an additions prompt. Two durable sessions and no draft/rest were verified. The cause of the ineffective first tap is unestablished; this run does not prove every first tap registers.

Set inactivity reminders to one minute through Settings. Pete explicitly reported: “I heard the reminder tone.” Restored the five-minute default. This confirms audibility in that one native run; it does not establish screen-off/deep-idle/reboot/DND behavior or exact five-minute timing. The actual foreground service retained an ongoing foreground notification after rest completed. Exact notification-shade title, placement and physical tap-to-return were not visually verified.

The live rest reached 0:00 before Pete offered to shorten it; no app rest-duration default was changed.

## Edge application-list icon — fixed and user-accepted

Pete manually exposed the exact list; the agent observed its generic Gym icon on this installed build. Its visible window is ThumbsUpTaskSwitcherWindow, owned by Samsung One Hand Operation+ (`com.samsung.android.sidegesturepad`, version 9.4.23.0). MainActivity remained the underlying focused activity.

Local inspection of the installed switcher executable found its own LruCache and Samsung activity-icon-tray lookup before ordinary activity/application icon fallbacks. A separate native diagnostic called that Samsung API and rendered the correct custom Gym icon; the ordinary package/activity icons were also correct. Turning One Hand Operation+ off/on did not help and left PID 12098 running. Restarting only that process via force-stop and its exported settings launcher produced PID 23692, with no data/settings clear. Gym was reopened. Pete then explicitly confirmed “Yes, correct icon” and “Fixed!” No phone reboot or product source change was needed. This outcome supports stale switcher process icon state as the cause.

The short-lived corrected list closed before agent recapture, so acceptance is Pete’s direct observation; the later screenshot is not independent icon proof. The original failing screenshot file was overwritten by that recapture attempt. Native diagnostic PNGs and process-restart evidence are retained separately.

The final Gym-tab dropdown was also exercised on the real validation gym and contained Add new gym before cleanup.

## Remaining and evidence

Fresh sign-in/live AI inference, actual Gallery imports/media reporting, longer-content keyboard behavior, release execution, deep-idle/reboot/audio policy variations and subjective visual acceptance remain outside this pass. Camera remains on hold; cardio is a future phase; AI editing existing workouts/routines is Phase 2.

Primary records: `artifacts/install-reset-063.json`, `artifacts/device-063-focused-final.json`, `artifacts/device-063-tests.log`, `artifacts/device-063-photo-rerun.log`, `artifacts/device-063-live-finish-prefill.json`, `artifacts/device-063-runtime.txt`, `artifacts/device-063-final-validation.json`.

Final handback evidence: `artifacts/device-063-phone-handback.json`. Exact installed hash was checked again after cleanup. Sign-in, report-folder selection and other preferences are reset; Pete must reconnect/configure them before using those features. Gallery and existing external report copies were not erased.
