> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Android base assessment

Assessed 22 November 2026 (Asia/Bangkok). This is a bounded source review, not a build or target-device validation. No candidate was forked, built, installed or modified. No upstream media was copied. The local handover's mandatory domain and folder requirements are the decision criteria.

## Recommendation

Use a small native Android Kotlin application with a separately testable domain module, Android folder adapter and timer adapter. Keep the approved workout/Gym/Assistant UX. Treat this as an engineering recommendation for the parent decision, not a claim that a native prototype already works.

All three existing applications offer useful workout functionality, but the inspected implementations would require changes at their history keys and persistence boundaries. Those are precisely the areas where compatibility machinery makes adaptation risky. openGym is the strongest alternative: it already includes gyms, native rest notifications, local drafts, coaching and SAF backup access. Its current gym/brand grouping nevertheless does not satisfy physical-machine identity, and its folder access is a backup destination rather than the authoritative working data store.

The strongest objection to starting a small native application is the work needed to recreate mature set logging, accessibility, exercise selection and error handling. Reconsider openGym if a short, tested prototype demonstrates isolated physical equipment and authoritative folder records without retaining competing storage paths. Do not choose native merely because it has fewer lines at the start.

## Pinned candidates

| Candidate | Default-branch commit inspected | Stack | Code license observed |
| --- | --- | --- | --- |
| openGym | `e4a68a94c42a3c17cbd560d66ce2e46a7048ab99` (15 Nov 2026) | React/Vite, Capacitor Android, Java native plugins | AGPL-3.0-or-later in frontend package; NOTICE describes AGPL v3 and an app-store exception |
| Flex | `f9b21384ec68e3193220372b50d20e91cced8294` (22 Nov 2026) | Flutter/Dart, Drift/SQLite, Kotlin timer | MIT |
| LiftLog | `5f0f2449638be14132f07714e90318e9f5891dc1` (16 Nov 2026) | Expo/React Native, Drizzle/SQLite, Kotlin workout worker | AGPL v3 |

Pins were resolved through GitHub's commits API and source files were fetched at those exact refs. No claim is made about every dependency license. A selected implementation still requires its own dependency and asset inventory.

## Source findings

### openGym

- `frontend/src/lib/gym-inventory.js` models gym equipment profiles and per-gym plates/dumbbells/bar defaults/stack weights. `machine-kinds.js` defines one entry per kind of machine, not one identity per physical machine. `profileMachines` returns each known kind at most once. Two chest presses in one gym therefore require a different equipment domain, beyond adding another display label.
- `gym-split.js` deliberately groups an exercise's results by matching brand across gyms when both records have brands; otherwise it uses gym identity. `finish-workout.js` retains gym and brand context but history/PR functions take exercise IDs. Brand equivalence is incompatible with Pete's exact physical-machine load recall. Replace these paths with explicit equipment IDs and preserved unit snapshots; do not simply enable upstream per-gym mode.
- `routine-backups.js` explicitly confines substitutions to a running session and preserves routine membership. This is reusable conceptual separation, but the full requested add/remove scopes and partial-set/skip semantics were not executed or certified.
- `BackupFolderPlugin.java` persists SAF grants and uses `DocumentsContract`; it restricts writes/pruning to dated `opengym-backup-*.json` files. `media-store-fs.js` stores media in the application's private Library/files directory. These do not meet DAT-01/DAT-02's authoritative selected folder with all durable media. A new read/commit/recovery adapter is required.
- `RestAlert.java` schedules native rest-end alarms and `RestCountdownPlan.java` describes exact-alarm and wake-lock fallback behavior. This is valuable native infrastructure, but an alarm at the end is not TMR-08's warning at five seconds remaining. Dedupe, adjustment, pause/resume and screen-off warning need implementation and phone tests.
- The existing coaching API is not proof of supported ChatGPT-plan authentication for this app. Exact-gym, equipment-confirmation and user-approved structured actions need to be integrated against the new domain.
- The inspected inventory/history/media code supplies no evidence of the required many-machine photo regions, pending identification and duplicate reconciliation. Those remain custom work.
- NOTICE gives exercise media separate Gym visual terms; it is not covered by the code license. Exclude those assets and the staging path from any independent application. The package's `build:mobile` script normally stages catalogue media before Capacitor sync.

Evidence: [inventory](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/gym-inventory.js), [machine kinds](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/machine-kinds.js), [brand/gym matching](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/gym-split.js), [completed workouts](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/finish-workout.js), [session substitutions](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/routine-backups.js).

Native/build/license evidence: [SAF backup plugin](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/android/app/src/main/java/ch/duartesantos/opengym/BackupFolderPlugin.java), [private media store](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/media-store-fs.js), [rest alarm](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/android/app/src/main/java/ch/duartesantos/opengym/RestAlert.java), [countdown plan](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/android/app/src/main/java/ch/duartesantos/opengym/RestCountdownPlan.java), [package/build scripts](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/package.json), [contributing](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/CONTRIBUTING.md), [third-party notices](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/NOTICE.md).

### Flex

- `Exercises` has a unique exercise name, kind, display unit, image and archive flag. `ExerciseSets` references exercise/workout IDs and stores `loadKg`, reps, duration, distance and incline. This offers useful strength/cardio logging, but the inspected schema has no separate physical equipment/gym key in the result record. Numbered resistance levels need an explicit domain separate from mass.
- `app_storage_native.dart` opens `flex.sqlite` under `getApplicationSupportDirectory()`. It has careful legacy migration/locking, but it is private database storage, not the selected authoritative folder. Replacing its authority and adding portable media/commit recovery is substantial work.
- `FlexTimer.kt` uses elapsed realtime and schedules an exact wakeup for the timer end, with permission handling, pause/resume and adjustment. A five-seconds-remaining alert is not established by this source; implement and test it separately.
- Appropriate cardio columns are useful. Gym inventory, physical identity, photo-region review and AI approval/authentication remain custom work, alongside routine/session scope verification.
- `pubspec.yaml` requires Dart >=3.12.0 and Flutter >=3.44.8 at this pin. README builds through Flutter; AGENTS requires formatting, analysis and tests and preserves existing device data during installation. No Flutter build was attempted in this assessment.

Evidence: [exercise table](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/lib/database/exercises.dart), [set table](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/lib/database/exercise_sets.dart), [private storage](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/lib/storage/app_storage_native.dart), [native timer](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/android/app/src/main/kotlin/com/presley/flex/FlexTimer.kt), [dependencies](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/pubspec.yaml), [agent/build checks](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/AGENTS.md), [MIT license](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/LICENSE.md).

### LiftLog

- Current code is Expo/React Native, not an assumption about an earlier .NET mobile implementation. `app/package.json` declares Expo ~58, React Native 0.88.1, React 19.3 and a Kotlin workout-worker module. The backend is .NET, but Android app work is in `app/`.
- Immutable `ProgramBlueprint`/`SessionBlueprint` classes and separate recorded-session objects are a useful foundation for routine/session isolation. However, exercise comparison keys derive from name/type and progression attributes; the inspected SQL result schema has movement/progression keys rather than physical machine/gym IDs. Exact-machine history and levels require new types and query keys.
- `docs/Storage.md` and `app/src/db/schema.ts` establish private SQLite user data with separate preference files. Existing JSON/CSV exports do not establish an authoritative, reconstructable selected folder. A new publication/recovery boundary would be necessary.
- `WorkoutWorkerService.kt` runs a foreground native service and dispatches workout events. This is actual Android infrastructure, but `docs/WorkoutWorker.md` says it is not automatically rehydrated after process death. Its existence is not proof of the requested five-second sound or restart recovery.
- Photo regions/pending inventory and ChatGPT-plan authentication remain custom; the existing AI planning/backend is not evidence of supported Android authorization for this app.
- The AGPL code license, dependency inventory, generated schemas and existing native-module lifecycle all need preservation if adopted. `AGENTS.md` requires docs-index review, typecheck/lint, and defines platform-specific Compose-backed UI conventions. The package has Vitest and Gradle Android scripts. No candidate test or build was run.

Evidence: [package/build scripts](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/app/package.json), [blueprints/keys](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/app/src/models/blueprint-models/index.ts), [SQL schema](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/app/src/db/schema.ts), [storage documentation](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/docs/Storage.md), [worker service](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/app/modules/workout-worker/android/src/main/java/expo/modules/workoutworker/WorkoutWorkerService.kt), [worker lifecycle limits](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/docs/WorkoutWorker.md), [agent guide](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/AGENTS.md), [license](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/LICENSE).

## Custom-work comparison

These are counted architectural workstreams, not time estimates or test results. Each workstream is substantial; a total is not a precise measure of effort.

| Required workstream | openGym adaptation | Flex adaptation | LiftLog adaptation | Small native app |
| --- | --- | --- | --- | --- |
| Physical equipment IDs, historical units, archive retention | Replace gym/brand history grouping | Add domain and revise history | Add domain and revise comparison/query keys | Implement directly |
| Authoritative portable folder and complete media | Replace backup/private-media authority | Replace private SQLite authority | Replace private SQLite authority | Implement SAF adapter and recoverable protocol |
| Routine/session scopes and completed-only results | Adapt and regression-test existing logic | Adapt and regression-test | Adapt existing immutable models and effects | Implement and test domain invariants |
| Background five-second warning | Extend native alarms/recovery | Extend native end alarm | Extend worker/recovery | Implement native timing adapter |
| Photo regions, review, pending and duplicates | New workflow/domain | New workflow/domain | New workflow/domain | New workflow/domain |
| Supported AI auth and validated approval actions | Adapt coach to new domain/auth | New integration | Adapt planner/backend to new domain/auth | New integration |
| Approved three-tab UI and accessibility | Rework broad existing UI | Rework existing UI | Rework existing UI | Build focused screens |

Each option has seven major workstreams. Existing bases reduce portions of UI/timer effort but add migration and compatibility work to the two most important invariants. With one Android writer, no import requirement and no need for upstream instructional media, the focused native approach is the preferred initial experiment.

## Validation boundary and next evidence

Key line-level review anchors: [openGym cross-gym brand matching, lines 16–19](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/gym-split.js#L16-L19), [matching implementation, lines 75–78](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/gym-split.js#L75-L78), [machine-kind profile shape, lines 1–15](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/machine-kinds.js#L1-L15), [private media location, lines 1–8](https://github.com/DuarteSantos8/openGym/blob/e4a68a94c42a3c17cbd560d66ce2e46a7048ab99/frontend/src/lib/media-store-fs.js#L1-L8), [Flex exercise-keyed set schema, lines 19–36](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/lib/database/exercise_sets.dart#L19-L36), [Flex private support folder, lines 10–12](https://github.com/brandonp2412/Flex/blob/f9b21384ec68e3193220372b50d20e91cced8294/lib/storage/app_storage_native.dart#L10-L12), [LiftLog name/type comparison key, lines 341–348](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/app/src/models/blueprint-models/index.ts#L341-L348), [LiftLog worker recovery limitation, lines 14–16](https://github.com/LiamMorrow/LiftLog/blob/5f0f2449638be14132f07714e90318e9f5891dc1/docs/WorkoutWorker.md#L14-L16).

No candidate build, dependency resolution, unit suite, emulator run, native folder test or physical S24 Ultra test was performed here. Source inspection establishes implementation structure, not reliability. The next experiment should prove a native folder write/reopen with independent reader recovery, exact-machine domain tests (AT-01/02/03/07/18), and five-second warning while backgrounded/screen-off (AT-21). Keep AI auth feasibility as an independent gate so it does not block local logging work.
