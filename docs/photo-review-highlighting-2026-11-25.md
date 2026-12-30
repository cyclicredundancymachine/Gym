> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Photo review highlighting and import default — 25 November 2026

User screenshot 1000257878.jpg shows several identical red outlines with no visible link to a proposal. Source previously drew every pending box until Show in photo was selected; selection only changed the small preview and did not bring it into view.

Local version 0.6.4-photo-review/code 10 now shows the first pending item by default, with only its numbered yellow outline, matching Highlighted name, and stable numbers from the original proposal list. Show in photo selects the requested item and opens the full-screen zoomable viewer with its number/name as the title. The preview and enlarged viewer use the same selected box/number. Confirming/ignoring an item falls forward to the next pending one; remaining proposal numbers do not shift. Original photo bytes and training schema are unchanged.

Also addresses the preceding production import issue: Sample / test photos now defaults OFF in both the import dialog and picker state, so normal imports stay with the selected gym. Explicit sample opt-in remains available. This does not move any existing sample imports. The screenshot says Review sample photo; review existing import placement with Pete before moving anything.

Debug app and instrumentation APK builds passed; debug lint passed with 0 errors/28 warnings. Local APK SHA256: 2fafe4cc50979fd50e428561feb4917274fd800736f17211c608730bbfdc6933. The UI regressions were compiled, not executed. No phone access, installation, production backup, data migration, live device check or user acceptance in this pass. Production Pump data remains protected. Existing historical device tests apply to 0.6.3, not this new UI behavior.

Next: coordinate a phone window and verify a recoverable training/original-media backup before installing. Verify default import routing, numbered preview, selecting another proposal, enlarged-view matching and confirmation/ignore transitions on the device; obtain visual acceptance.
