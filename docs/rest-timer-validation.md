> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Native rest timer validation

Updated: 23 November 2026, Asia/Bangkok.

## Current checkpoint

Phone-free review is complete. Installed build remains 0.4.0/code4, APK SHA256 `ed974ae0e823b26c8023bd276fe5104eef86d5bbf67668f70a44ad286125bcd0`. New local APK SHA256 `3c5c422654eecac192446b4150629bd2e396075dfbd9397b0ed8d45b445a5c3d` has NOT been installed or tested on the phone. All phone control is released; Pete unplugged the phone for sleep. No ADB, inference or device-setting changes were used during the phone-free review.

## Approved behavior

- Checking a set starts 60 seconds between sets, or 120 seconds after the final planned set. Another checked set replaces the timer; unchecking its source cancels it.
- Inline source-row countdown and native notification provide pause/resume/skip. Adjustments use 15-second steps. Skip never checks training. Planned-set edits do not rewrite an existing rest.
- Warn once at five seconds remaining. Shortening below five seconds warns immediately if time remains; extending after a warning does not rearm it. Standard notification sound respects volume and DND.
- Persist monotonic deadline, boot count and checkpoint in schema2. Process restart marks active/paused rests interrupted; resumption is explicit. Across reboot, use the last saved remainder rather than assuming elapsed time.
- Native specialUse foreground service and bounded running partial wake lock share the application-owned controller and single folder writer. These mechanisms alone do not establish deep-Doze behavior.

## Verified evidence

Pete heard warnings during a 60-second foreground test, a 10-second screen-off test and a 10-second test with another app visible. Debug tests create no workout records; workout defaults remain 60/120 seconds. Own-tag scheduler logs measured 7/6/11ms after the five-second target, respectively. These are scheduling measurements, not exact audible-onset measurements. Notifications were enabled; interruptionFilter was 1. See `artifacts/rest-foreground-validation.json` and `artifacts/rest-native-events.json`.

The sample gym routine `Timer_test_synthetic` exercised first-set rest, inline placement, pause and ±15 seconds (`artifacts/rest-workout-controls-validation.json`). The cleanup helper stopped at an ambiguous Discard control, so cleanup did not finish.

Independent immutable receiver audit (`artifacts/rest-receiver-audit.json`) confirms persisted RUNNING → PAUSED → −15000ms → +15000ms → RUNNING → INTERRUPTED → RUNNING → cleared. Skip retained the checked source set. All pre-test record fields were preserved against baseline `8c1b2574102a64df05036977827fd50a444b30178cc6b71e7b4dfb860d257d45`.

Audited receiver head: `68d0d6c8f70eb4447d1e46e5029a5235014fca4c41732a1eb809c5a6f3bb6844`. Counts: gyms2, equipment3, routines2, sessions3, completedSets14, photos1, pendingCandidates1; no warnings. Synthetic sample draft remains, saved rest is cleared. No workout was finished. The new synthetic routine is the only added routine; existing history remains intact.

## Phone-free fixes and checks

1. Queue a state save before notifying the timer service. A synchronous service-start failure can produce a nested INTERRUPTED change; its save must follow the original RUNNING snapshot.
2. Retiring service instances relinquish runtime ownership immediately. Destruction only interrupts a timer when that instance still owns the runtime, avoiding interference with a replacement service.

66 JVM tests passed, including four added checks covering serialization/legacy migration, invalid timer sources/clocks, planned-set removal/discard, and paused/expired recovery. Five independent Node reader checks passed, including valid timer modes and rejection of malformed timer snapshots while retaining a complete ancestor. App and instrumentation APK builds passed; lint reported 0 errors/27 warnings. Logs: `artifacts/rest-phone-free-build.log`, `artifacts/rest-phone-free-reader-tests.log`. Instrumentation APK compilation does not imply device execution.

## Remaining work

When Pete explicitly makes the phone available again, install the local update in place without clearing data, check rapid rest replacement and service interruption behavior, and discard only the synthetic draft through the app. Preserve existing records and the pending photo proposal. Decide separately whether to retain the synthetic routine.

Deep idle/Doze, physical reboot, denied-notification behavior and exact audible onset remain unverified. No battery exemption, exact-alarm permission or alarm-clock configuration was requested or changed. A proposed 0.5-second scheduling tolerance was not explicitly accepted. Do not claim complete native power validation.

Medium is appropriate for routine notes. Follow the project AGENTS.md checkpoint before work warranting a different reasoning setting.

## Unattended UI follow-up

Pete authorized a bounded phone-free pass while sleeping. Medium remained appropriate. Latest local APK SHA256 3c5c422654eecac192446b4150629bd2e396075dfbd9397b0ed8d45b445a5c3d; NOT installed. App and instrumentation APK builds passed, lint 0 errors/26 warnings/0 hints (artifacts/rest-offline-ui-build.log; artifacts/rest-offline-ui-validation.json). Prior66 JVM and5 reader tests remain applicable to unchanged domain/reader code; they were not rerun for these UI changes. Device UI/permission validation remains deferred.

Timer controls and debug sound-test buttons now wrap on narrow screens. Set checkboxes identify exercise/machine/set for screen readers; ±15-second actions have spoken labels. Settings refreshes notification status on Activity resume, always offers Android notification settings, and displays timer messages. Discard confirmation has stable dialog/action tags and stays open if the controller rejects the change. Primitive Compose state avoids boxing; modern photo decoding uses RequiresApi instead of a lint-only target annotation. No new dependencies or authentication, credential-storage, dataset-schema or service behavior changes were made in this UI pass.

Next device session should check narrow/large-text layouts, spoken labels, notification-settings return, rejected discard and successful synthetic-draft cleanup, alongside the pending service-race checks. No phone use, inference, receiver writes or device-setting changes occurred. Existing lint dependency/style suggestions were left for a separate review; no broad upgrades or warning suppression were applied.

## Later reference GUI checkpoint

A subsequent phone-free GUI pass is documented in [reference GUI validation](reference-gui-validation.md), including the latest uninstalled APK and unresolved slow-save report. Earlier build hashes above identify their historical checkpoints. Installed build and existing data remain unchanged.

## Subsequent save optimization

See [save performance validation](save-performance-validation.md) for the latest uninstalled combined build,70 passing JVM tests and measured reduction in repeated photo reads. Actual phone save latency remains unmeasured. Installed build and user data remain unchanged.

## Later feedback checkpoint

The latest combined uninstalled build, all seven Gym-page requests, private gym-navigation preference,343-entry catalogue, icon and Gym Companion branding are documented in [23 November feedback](feedback-2026-11-23.md). Earlier hashes and device results above belong to their historical checkpoints. Phone control remains released.
