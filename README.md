# Gym Companion

Personal Kotlin/Jetpack Compose Android gym companion. Updated 30 November 2026.

Latest delivered Android release: **0.7.5-workout-usability (build 16)**, 29 November 2026. SHA256: e532e735a9e63a4194e4890ad6f396766b15a2de314a8b9d2974d63c1d201930. [APK download](https://drive.google.com/file/d/1zw5vaAhS2qraUZdy-DejRzx7S51O747e/view?usp=drivesdk). Build, app/native-test compilation and lint passed (0 errors/32 warnings). Latest core checkpoint: 166 passing tests; independent report-reader checkpoint: 10 passing tests. Native regressions for the latest changes compiled but were not executed. Delivery does not establish installation or user acceptance. Last independently hash/device-tested install: 0.7.2/code13; Pete later supplied Android App info showing 0.7.3. No independent installation/device verification of 0.7.5.

## Features

- Gym/equipment inventory with stable physical-machine identities, locations and original photos.
- Routines and active workouts with separate movement histories, load/reps/set logging, previous results, rest timers and reminders.
- Full exercise search, body/category filters and optional confirmed availability in the current gym.
- Persistent equipment reminders and selected-exercise setup disclosure.
- Gallery imports without the previous five-photo app cap; compact equipment review, opt-in multifunction movements, reanalysis and explicit cross-photo linking.
- Connected ChatGPT account discovery/planning and answer-only questions during workouts; editor retention and 24-hour request history.
- Installed-version label in Settings, field-local validation and compact Finish choices.

Private source repository: [cyclicredundancymachine/Gym](https://github.com/cyclicredundancymachine/Gym).

## Source and documentation

- Android application: [android/app](android/app).
- Platform-independent domain/storage rules and tests: [android/core](android/core).
- [Project status](PROJECT_STATUS.md), [next-agent handoff](NEXT_SESSION_HANDOVER.md), [resume instructions](NEXT_AGENT_PROMPT.md).
- [Documentation index](docs/README.md), [Android setup](android/README.md), [release notes](docs/release-0.7.5.md).
- Original requirements remain in Cycling_Gym_Companion; later corrections and current data policy supersede historical directions.

## Development

Use JDK 21, Android SDK/build tools 36 and the checked-in Gradle 8.13 wrapper. Local Windows tooling can be prepared with scripts/setup-android-toolchain.ps1. See android/README.md for checks that do not package APKs. The default scripts/build-android.ps1 command packages APKs and must only be used with an explicit build request.

The GitHub repository contains source, tests and documentation. Local artifacts, tooling, app credentials, signing keys, screenshots and production backups/media are excluded. APK delivery remains on Drive. A source checkout does not include production training data or the existing signing key; a new checkout's debug APK must not be used as an update to the production app without checking signing identity.

## Data and operating rules

Production training data is non-disposable. Read [DATA_PRESERVATION_POLICY.json](DATA_PRESERVATION_POLICY.json) before phone work. Preserve Pump and every associated machine, original photo, routine, workout, set and draft. No reset, uninstall, downgrade or destructive replacement without fresh specific authorization. Phone access is released: coordinate a new window and independently verify a fresh recoverable training JSON/original-media backup before installation or other data-risk operations. Exclude credential storage from backups.

Phone-local atomic saves are authoritative. Shared folders are one-way desktop/web report copies after Finish or a manual update; synchronization must not block input. No automatic APK builds/uploads: each requires Pete's explicit request. Camera capture is on hold, cardio/duration logging is a future phase, and AI editing existing workouts is Phase 2.
