> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Identical equipment in one photo — 25 November 2026

Pete requests one equipment choice for visibly identical repeated machines in one photo, such as a row of treadmills or ellipticals. This supersedes the earlier assumption that each identical physical unit should become a separate entry. Different models, functions or resistance mechanisms remain distinct; uncertain equivalence should prompt a question rather than silently combine choices.

Version 0.7.3-photo-grouping/code 14 changes the live photo-analysis prompt. It explicitly requests one candidate per visually identical group, a normalized box around the clearest single representative, and no numbering/renaming of identical copies into extra candidates. Existing-equipment matches still require user confirmation. No schema, save path, candidate confirmation logic, stored equipment, photos, routines or history changes. Existing duplicates are not automatically removed.

This is model-guided grouping, not a deterministic visual matching algorithm. There is no label-based merge that could erase different machines with the same generic name. New analysis recognition needs a real-photo check and user acceptance; cross-photo matching and multifunction photo capability enumeration remain open. No phone access, production data change or live AI call in this pass.

Local app build and lint passed (0 errors, 30 warnings). Prompt-only change; core/domain tests were not rerun (136 passed at previous checkpoint). APK signing certificate matches installed 0.7.2. SHA256 0950de67ae538c90c1bf8d609b6c063f6fb802d2a716e6371705aca5c9fdc185. Versioned APK is artifacts/Gym-Companion-0.7.3-2026-11-25.apk. Existing Drive file updated in place; independent metadata confirms filename, size 11,488,158 bytes and unchanged worldedi.com reader access. Remote checksum fields were not exposed by the connector. Not installed/device-tested/user-accepted.

Next: install downloaded APK when convenient and check one real photo containing identical repeated equipment; different models/functions should remain distinct. Coordinate any later phone session and verify production backup before device changes.
