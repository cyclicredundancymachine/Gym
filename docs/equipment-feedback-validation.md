> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Equipment feedback correction pass

22 November 2026 (Asia/Bangkok). Development build 0.3.0-equipment, versionCode3. This pass implements Pete's latest simplification and equipment editing feedback; it does not introduce a new bodyweight schema or claim finished visual design.

Changes:
- Existing LEVEL with0 is the approved convention for bodyweight-only work. UI explains it; kg/lb/Level remain the only scales. No migration or production-record rewrite required.
- Equipment creation/editing uses lb, kg and Level selection buttons instead of a free-text scale field. Physical equipment and exercise labels include concise examples/explanations.
- Inventory rows show equipment names only. Tapping opens details, previous results, Notes, area and Edit equipment. Unexplained Edit reminders links removed.
- Gym name/address/notes and equipment name/notes/area are editable. Shared exercise-name spelling corrections update current uses of the same exercise identity, with their scope disclosed in the form; no identity merging or historical snapshot rewrite.
- Resistance corrections preserve historical units and numbers, clear only affected routine load targets and are blocked while that equipment is in an active draft. Future sessions do not prefill old-scale values into new-scale fields.
- Current screens remain a functional POC. Approved images and photo-based equipment capture remain requirements for later work. No generated pictures or unrelated restyling.

Validation:
- 41 JVM tests passed,0 failures/errors:7 new Level0/editing/history tests plus34 existing tests.
- App and instrumentation APKs build; Android lint0 errors,11 non-blocking warnings. APK signature verified.
- Four equipment UI scenarios and four navigation/state/settings scenarios passed on the S24 Ultra on23 November2026:8 tests,0 failures. They exercise unit selection/Level0 hint, distinct physical/exercise names, rejected-edit retention, compact name-only navigation and existing app navigation. Tests remain isolated from the configured training folder.
- Initial22 November update attempt stopped because the phone was disconnected. On23 November the verified APKs installed successfully with -r, without clearing data. Package reports version0.3.0-equipment/code3; main activity launches and reports Saved to working folder. Before/after folder preferences and recovery markers matched exactly. No production training records were changed by these isolated tests.

Evidence: artifacts/equipment-feedback-build.log, artifacts/equipment-feedback-host.json, artifacts/equipment-feedback-phone.log and before/after preference XML; JUnit XML under android/core/build/test-results/test. APK android/app/build/outputs/apk/debug/app-debug.apk. The app is installed and released for Pete's manual trial. Native SAF/Syncthing proof from docs/phone-validation.md remains earlier evidence; the eight new-version UI checks are recorded separately here.

Built APK SHA-256: 79c0dfebf57cec391723338290c765465f2cf463896e382acd7204767877065d.

Give an explicit IN-CAPITALS hands-off notice before exclusive phone use and another when phone use is safe. The23 November install/test interval ended with an explicit YOU CAN USE THE PHONE NOW notice. The app was left open for Pete; no phone control is active.
