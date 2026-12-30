> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Finish dialog spacing — 29 November 2026

Pete confirmed Medium and explicitly resumed after the graceful stop. The spacing fix is now implemented in source. FinishWorkoutDialog replaces the stretched AlertDialog button slots with a bounded surface: only the description/equipment list scrolls, and all three actions retain natural height in one compact column. The title/explanation are shorter; identical exercise/equipment names appear once. Existing keep-additions, today-only and cancel callbacks and action test tags are preserved.

App and native-test compilation passed; lint: 0 errors/32 warnings. Existing Finish regression code compiled but was not executed. No new tests were added for this reversible layout-only change. Prior 166 core tests remain the last core checkpoint; domain code did not change and core tests were not rerun. Device/larger-text/visual acceptance remains pending. Evidence: artifacts/finish-dialog-spacing-validation-2026-11-29.json.

No APK build/upload or phone/ADB/production changes occurred. Delivered 0.7.4/code15 remains byte-identical. This fix and all other undelivered source additions listed in docs/session-stop-2026-11-29.md require a higher version/code in the next explicitly requested APK. Phone remains released; coordinate access and verify a fresh recoverable backup before installation/data-risk work.

The requested source task and record updates are complete on Medium. Next is an explicitly requested APK and/or coordinated device/real-photo acceptance. Preserve the existing active feedback list, Pump data and phase holds. No automatic APK packaging or phone access.
