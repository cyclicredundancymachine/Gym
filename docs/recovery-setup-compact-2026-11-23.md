> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Recovery, phone setup and compact UI checkpoint

23 November 2026, Asia/Bangkok. Pete confirmed Medium and prefers user-operated phone checks where practical to reduce tool/token overhead. Phone control is released; no phone actions during this new compact UI build.

## Recovery completed

The incomplete dataset referenced two originals absent on the phone and Windows. The cause of their removal was not established. Pete explicitly authorized discarding all training data and the onscreen draft. Verified backups were copied into artifacts/recovery-phone-dataset and recovery-windows-dataset with a hash manifest.215 portable records on each side were moved to recovery archive subfolders. Only the folder recovery marker was reset; folder URI/access and account storage were retained. No full app-data wipe occurred. A newline-format mismatch paused one verification and was resolved by independently checking the retained URI and cleared marker. Evidence: artifacts/incomplete-training-reset.json and clean-training-ui-validation.json.

The77-test catalogue/icon/Gym-feedback APK7f87577a0b81a8e63684e3004b4d6541a682d8a9bf06c8290cd74d933dbaee22 was installed in place and remains the installed build. The clean folder opened without the read-only error; Add new gym opened/cancelled successfully.

## Gym/workout setup and actual UI tests

Restored only pump fitness2.0, its known gym/equipment details and the original two-exercise routine from the verified recovery backup; original IDs retained, all old photos/history/sample gyms excluded. A fresh six-set draft was published with all sets unchecked using the portable format, independent validation and state-before-marker/readback checks. That draft was then discarded through the app to allow a separate from-scratch UI test; saved routine retained.

Through the actual app, entered UI validation - synthetic gym, entered its address/notes, searched the catalogue, saved Bench Press (Barbell), created UI validation routine, added equipment, entered a synthetic10lb/1rep set, checked it and pressed Finish. Those actions succeeded with no storage error. One synthetic completed session belongs to that test gym only. The test gym was archived, and the real routine was started again. Final app-only verification showed Saved to working folder and0 of6 sets complete; phone was released with the real workout open. No actual training in the real gym was fabricated.

Evidence: artifacts/clean-gym-workout-setup.json, manual-gym-entry-validation.json, manual-workout-entry-validation.json. The gym save appeared complete within2.35s of the post-tap check, including UI-reader overhead; this is not an isolated storage benchmark. Some automated selections initially failed because controls were offscreen; scrolling resolved them without duplicating the real workout. Checkbox center tapping worked; subjective ease of tapping still needs Pete's review.

## Compact UI now implemented locally

Pete reported that the proposed Material screens were not in use and asked again for Strong-like compactness. The prior image was a proposal only. This pass actually changes application source: heading/body sizes reduced; form/workout spacing reduced; equipment/exercise/location/notes use underline-style Material inputs without surrounding boxes; example and Reminders for next time text removed; refined Save/Cancel buttons. Standalone Available time and Anything to account for headings removed. Available time is now a real dropdown with no limit, presets and validated custom1–1440 minute input. Selection is a private device preference and triggers no dataset save. AI planning is still unavailable. Routine-card padding reduced. Native touch targets remain distinct from visual text density.

Latest local APK 82d9745f59504285f3a55a8f61229bc27b7e9b6d2e6a58ebd0a56af9ccfaf740; NOT installed. App and instrumentation APK builds/lint passed (0 errors/30 warnings), log artifacts/compact-material-build.log. Two time-chooser UI tests added and compiled; not executed on the phone. Domain code is unchanged from the prior77 passing JVM tests, so those tests were not rerun for presentation/preferences work. No claim that the generated mockup is an exact implemented screenshot or that device visual acceptance is complete.

## Next

Let Pete finish/save the current workout before an update, then coordinate an in-place installation of this new APK. Prefer Pete doing the visual checks with short instructions to reduce token use: compact Add equipment fields/buttons, Workout density, available-time dropdown/custom choice/restart persistence and checkbox ease. No automatic phone control or background work remains. General save latency still requires measured follow-up if it recurs; do not weaken portable integrity checks.
