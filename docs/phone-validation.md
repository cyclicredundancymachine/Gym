> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# S24 Ultra integration evidence

Validated 22 November 2026 (Asia/Bangkok), Samsung SM-S928U1, Android17/API37, reported One UI90000. Development version0.2.0-workflow installed with adb install -r, without clearing user data. MainActivity launched successfully and reopened the selected working folder after force-stop/restart.

Selected Android folder: /storage/emulated/0/Data/Documents - Pete/Gym Data. Persisted SAF URI: content://com.android.externalstorage.documents/tree/primary%3AData%2FDocuments%20-%20Pete%2FGym%20Data. Pete's shorter /data/Documents - Pete reference denotes the shared-storage Data folder, not the protected /data root.

- Four isolated Compose navigation/notes/state-restoration/settings tests passed on the actual phone. The test controller does not restore or write the user's configured training folder.
- One actual SAF workflow integration test passed. It created only the separate Gym-Companion-Test-1795356062153 subdirectory, then saved/reopened distinct kg/level machines, partial completed sets, skip history and archive/restore. Existing root records were preserved.
- Syncthing receiving folder observed at C:\Data\Documents - Pete\Gym Data\Gym-Companion-Test-1795356062153. Independent Windows reader reconstructed1 gym,2 machines,1 routine,2 sessions,3 completed sets without warnings. Final phone/receiver completion markers matched exactly, sequence3, commit5a72ea8be2ec52d119a5f342b29920ec10a65404711a4a0afd3f41fd31436c64.
- Test-library compatibility fix: explicitly pin stable Espresso3.7.0, whose official release notes replace removed InputManager reflection. Initial bundled library failed before app interactions; after the fix all four UI tests passed. [AndroidX Test release notes](https://developer.android.com/jetpack/androidx/releases/test).
- Added scoped-subfolder support to SafFolder for safe provider testing. App/test APK build and lint passed after the change. Installed APK SHA2568389d863a1e484ac09567b10ac2b9a8cf416aff92583f4336db77077913cdb5b.

Evidence: artifacts/phone-ui-tests-controlled.log, artifacts/phone-saf-tests.log, artifacts/phone-saf-build.log, artifacts/phone-syncthing-reader.json. The initial failed run is retained in artifacts/phone-ui-tests.log.

Remaining manual checks: full gym/routine creation through touch UI, whole-field numeric selection/keypad, compact layout/accessibility, permission revocation and interrupted-provider error paths. The SAF test executes real domain/storage operations on the phone but does not claim all manual screen interactions were tested. Native five-second rest warning, photos, cardio-specific fields and AI remain unimplemented. Test sample subfolder retained for inspection; no cleanup/deletion performed.

Pete requires an explicit ALL-CAPITALS notice before any future phone automation needing exclusive control, and an ALL-CAPITALS notice when phone use is safe again. Phone control was released after these tests. Pete can launch Cycling Gym Companion to test the manual workflow now.
