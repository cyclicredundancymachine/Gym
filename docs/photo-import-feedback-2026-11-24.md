> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Photo import feedback — 24 November 2026

Medium retained. No ADB, phone inspection/control or installation. Pete will not connect the phone until tonight.

## Feedback and clarification

- Recents app-list icon is still generic in screenshot 1000257398.jpg. The issue stays OPEN and the earlier do-not-fix-now direction remains in force; no icon source change or diagnosis was performed.
- Rename imported-photo rows more representatively, for example Import 1.
- Pete clarified that the plate-loaded ab machine DID appear under Equipment. The remaining issue is the completed Photo 1/2 import row, not a missing inventory machine. The earlier candidate-card filter did not hide parent import rows.

## Local implementation

- Photo N becomes Import N, retaining sample/area/pending information.
- The main list contains imports that have not been analyzed or still have pending candidates. Imports whose recorded candidates are all confirmed/ignored leave that list.
- Resolved imports remain accessible behind Saved originals (N), collapsed by default. Stored originals, equipment identities and photo-region links are retained. Import numbering uses the full per-gym photo sequence, so hiding a resolved import does not rename later ones.
- Import dialog copy now correctly says originals are saved on this phone, replacing the stale working-folder statement. No storage/domain/AI/account architecture was changed.

## Evidence and next action

Local debug APK SHA256: 6644208d1e811b4c38b01a6aeae297a1cdd9a9c24a685185eb3f8cf3d584d5f1. App/test APK assembly and lint passed: 0 errors/27 warnings. Two new regression tests compiled: confirmed/ignored imports absent from the main list with originals still accessible; confirming the final pending item removes its import without renumbering other imports. **They have not run on a device. This build is not installed or user-accepted.**

When Pete connects the phone tonight, coordinate the window, install in place, run PhotoImportListTest and the existing photo-review tests, and verify his current imported-photo example after Close. Do not reset the dataset: Pete has added photos/equipment since the 23 November handback, so its old counts are historical observations. Verify that confirmed equipment and its location-photo link remain available. Recents stays deferred unless Pete explicitly resumes that work.
