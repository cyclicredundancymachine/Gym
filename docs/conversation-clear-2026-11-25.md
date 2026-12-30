> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Two-press conversation clearing — 25 November 2026

Local 0.7.1-conversation-clear/code 12 includes the preceding 0.7.0 exercise-specific planning and 0.6.4 photo-review/import-default fixes.

Clear conversation now checks whether any conversation turns exist before clearing them. When turns exist, it clears the AI conversation/proposal while preserving the editable request. If turns are already empty, it also clears the editable request. Thus the first press permits editing/retrying the original prompt, and a second press clears it; an unsent prompt with no conversation clears on the first press. Existing busy-state protection remains.

This is a UI-only change; training/account data and schema are untouched in this pass. Debug app/instrumentation APK builds passed; lint 0 errors/28 warnings. APK SHA256 a9cfd1ec3e42097e6b7a0b1d1de5e5148223f601830467ade9dacc441c9f0722. No phone access, installation or new device acceptance. The previous 0.7.0 core/report checks apply to the unchanged domain/report source, not proof of this new UI interaction.

Next: coordinate a phone window, independently verify a recoverable Pump training/original-media backup before installing the cumulative update, then check both one-press-edit and two-press-clear workflows alongside the pending named-exercise planning validation. No data reset.
