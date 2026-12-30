> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Manual workflow slice validation

22 November 2026 (Asia/Bangkok). App version 0.2.0-workflow, versionCode2. New Kotlin/Compose implementation; this is a development build awaiting phone validation.

Implemented source: user-selected SAF working folder with persisted permission; create/select gyms; inventory with distinct physical machine identities and LB/KG/LEVEL units; gym/machine reminders; unlimited named routines; active-session add/remove with explicit today/permanent scope; editable whole-selected numeric fields; checked-only completion; explicit empty-workout discard; previous exact-machine results/dates; archive and restore without deleting identities/history. Optional home condition notes persist in folder metadata. Native timers, photos, cardio-specific fields, free exercise browsing and AI remain outside this slice.

Validation on Windows11 using the existing portable JDK21/SDK36/Gradle8.13 toolchain:

| Check | Result |
| --- | --- |
| Domain JUnit tests | 17 passed; AT-01–07/18/26 domain boundaries and validation |
| Local-calendar date tests | 8 passed |
| Portable publication tests | 8 passed; interruption, reordered arrival, corruption, forks, unknown schema, stale head, traversal, uncommitted-blob retry |
| Full workflow + folder integration | 1 passed; create two differently scaled physical machines, save/reopen, skip, archive/reopen/restore with stable IDs/history |
| Final native build | Successful; :core:test, :app:assembleDebug, :app:assembleDebugAndroidTest, :app:lintDebug |
| Android lint | 0 errors, 11 warnings; remaining suggestions cover dependency/tool versions, explicit backup extraction rules, final icon, preference API/style and state boxing |
| Isolated Compose UI tests | 4 scenarios compile; not run on device. They do not open the user's configured training folder. |
| Independent Windows reader | Complete:1 gym,2 physical machines,1 routine,2 workouts,3 completed sets; no integrity warnings |
| APK signature | Verified using Android apksigner |
| Connected Android device | None attached; no installation/runtime/SAF-provider/Syncthing receiver proof |

Final debug APK: android/app/build/outputs/apk/debug/app-debug.apk.
SHA-256: 7eca6e5e88b9b2e9680abee79f54c934d7d7c1b85c33d8a3be837251de2d313f.

Evidence: artifacts/workflow-final-source.log, artifacts/workflow-validation.json, artifacts/workflow-reader.json; JUnit XML under android/core/build/test-results/test; lint reports under android/app/build/reports. Prior intermediate build logs are retained under artifacts.

The controller preserves unsaved changes on-screen after save failure, visibly blocks further writes, and serializes writes across activity instances. It records a clean loaded head to detect later rollback/empty folder views. Rejected numeric input cannot remain displayed while completion saves an older value. Gym/routine last-used labels derive from completed work rather than a later finish/recovery action.

Host tests do not certify Android stream durability, permission retention/revocation, touch targets, field selection on the S24 Ultra, actual process-restart behavior or receiver synchronization. Run docs/workflow-phone-check.md with a dedicated sample folder. First-slice constraints: one exercise mapping per machine, strength-style load/reps rows, full snapshots with retained revisions, no automatic cleanup or multi-device editing. Measure scaling/retention before large histories. All 26 full application acceptance scenarios still need their applicable native/UI/end-to-end evidence; source and domain coverage are not full acceptance completion.
