# Gym Companion — current handoff

Updated 30 November 2026. Start with AGENTS.md, including the two exact local governance reads, then PROJECT_STATUS.md, DATA_PRESERVATION_POLICY.json and NEXT_AGENT_PROMPT.md. Medium was explicitly confirmed by Pete. Request any reasoning/model change IN ALL CAPS and wait; never claim to change it yourself. No subagents are authorized.

Latest delivered Android release: **0.7.5-workout-usability (build 16)**, 29 November 2026. SHA256: e532e735a9e63a4194e4890ad6f396766b15a2de314a8b9d2974d63c1d201930. [APK download](https://drive.google.com/file/d/1zw5vaAhS2qraUZdy-DejRzx7S51O747e/view?usp=drivesdk). Build, app/native-test compilation and lint passed (0 errors/32 warnings). Latest core checkpoint: 166 passing tests; independent report-reader checkpoint: 10 passing tests. Native regressions for the latest changes compiled but were not executed. Delivery does not establish installation or user acceptance. Last independently hash/device-tested install: 0.7.2/code13; Pete later supplied Android App info showing 0.7.3. No independent installation/device verification of 0.7.5.

## Current source

- Gym/equipment inventory with stable physical-machine identities, locations and original photos.
- Routines and active workouts with separate movement histories, load/reps/set logging, previous results, rest timers and reminders.
- Full exercise search, body/category filters and optional confirmed availability in the current gym.
- Persistent equipment reminders and selected-exercise setup disclosure.
- Gallery imports without the previous five-photo app cap; compact equipment review, opt-in multifunction movements, reanalysis and explicit cross-photo linking.
- Connected ChatGPT account discovery/planning and answer-only questions during workouts; editor retention and 24-hour request history.
- Installed-version label in Settings, field-local validation and compact Finish choices.

Schema 3 is retained with additive defaults: additionalExerciseIds, Exercise.bodyArea/category, Equipment.exerciseSetups/workoutNotes. Legacy notes and session snapshots are preserved. Aliases retain existing exact equipment/exercise history keys. Questions during a workout are read-only, reject executable proposals and remain valid through set-value entry; relevant context/workout changes invalidate the response. Invalid numeric edits reject the new value and retain the previous valid value, with field-local errors.

FinishWorkoutDialog has a bounded, separately scrolling list and naturally sized three-action column; it sizes from actual app-window height. Its Finish keep-additions/today-only/cancel callbacks and stable test tags are unchanged. This was the first task after Pete explicitly resumed on Medium and is now packaged in 0.7.5.

## Safety and remaining work

Production training data is non-disposable. Read [DATA_PRESERVATION_POLICY.json](DATA_PRESERVATION_POLICY.json) before phone work. Preserve Pump and every associated machine, original photo, routine, workout, set and draft. No reset, uninstall, downgrade or destructive replacement without fresh specific authorization. Phone access is released: coordinate a new window and independently verify a fresh recoverable training JSON/original-media backup before installation or other data-risk operations. Exclude credential storage from backups.

Phone-local atomic saves are authoritative. Shared folders are one-way desktop/web report copies after Finish or a manual update; synchronization must not block input. No automatic APK builds/uploads: each requires Pete's explicit request. Camera capture is on hold, cardio/duration logging is a future phase, and AI editing existing workouts is Phase 2.

Stable nine-item work list is in PROJECT_STATUS.md. Original feedback IDs remain in the private local artifacts/active-feedback-queue.json; that file is not uploaded. This publication must preserve all unresolved feedback and historical evidence. The source repository is not a production backup.

## Tooling and source map

Windows shell is PowerShell, but cmd.exe with login:false avoids slow profile startup. .tooling hosts JDK21/SDK36/Gradle cache locally; none is committed. scripts/build-android.ps1 accepts explicit Tasks; its defaults package APKs. Use source-check tasks from android/README.md unless an APK is explicitly requested. Most recent packaging log is artifacts/apk-075-build-2026-11-29.log. Latest core test result: 166; independent report-reader: 10. Latest native test code compiled but was not run. Historical prior phone tests apply only to their stated builds/scope.

UI: android/app/src/main/kotlin/com/petegym/companion/ui. Controller: GymController.kt. Domain/tests: android/core/src. Photo derivatives: photos/PhotoMedia.kt. Phone-local storage: storage/PrivateTrainingFiles.kt and core/LiveTrainingStore.kt. Existing wrapper/source icons and warning audio are required source assets; user photos/backups and credentials are not source assets.

## Next

The requested private GitHub publication is complete and the initial source commit was independently matched to remote main. See docs/github-publication.md. Next await user feedback or coordinate device/real-photo acceptance. No background work or automatic APK builds are implied. Never treat delivery as proof of installation. Preserve the previous chronological handoff copies in docs/archive.
