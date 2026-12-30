> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Gym density and machine removal — 24 November 2026

New screenshots: 1000257627.jpg (Gym inventory) and 1000257625.jpg (machine details). Pete requests closer rows, slight indentation beneath headings, and a way to remove a machine from the gym, likely from its details dialog.

## Implemented locally on Medium

Inventory rows are grouped with no extra outer row spacing; equipment rows retain a 48dp minimum layout/tap height with 2dp vertical content padding. Inventory and equipment-photo items are indented 12dp beneath their headings. Proposed-machine rows use the same indent. Gym section spacing is 4dp instead of 8dp; machine-details vertical spacing is 6dp instead of 12dp, with notes indented under their label. These source changes require native visual review; they are not a claim of user acceptance.

## Machine removal — not implemented yet

Record Remove from gym in the machine-details screen with a confirmation. Preserve completed workout history; treatment of saved routines, active workout references and photo links must be checked before a removal change. High was explicitly requested under AGENTS.md; confirmation is pending. Do not treat passing the cosmetic build as implementation or validation of removal.

The screenshot shows Import 2 and Saved originals (1), providing some user-visible rendering evidence for the earlier import-label/original grouping changes; it does not establish all import transitions or acceptance.

Validation hashes/checks: artifacts/gym-density-validation-2026-11-24.json. No new tests written for the cosmetic layout changes; existing test APK compiles. No ADB/control/install while Pete uses the phone. Phone-local save authority, catalogue-return behavior and Locate are unchanged. Existing workout notifications/configurable inactivity reminders also await High implementation; AI existing-workout editing remains Phase 2, camera held and cardio future phase. Recents icon remains unresolved.

Next: after local build/lint completion, obtain High confirmation for machine removal and the pending background reminder work; coordinate phone access or safe delivery to review the latest layout. The prior Drive download is not updated in this pass.
