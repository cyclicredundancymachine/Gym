> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Pete's first app trial feedback

22 November 2026. The installed build is a functional proof of concept, not the approved visual implementation. The handover's photos and reviewed screen references remain authoritative; manual equipment entry is a fallback/test path, not a replacement for photo-based capture and reviewed identification.

Requested corrections:
1. Latest explicit decision: Pete considers bodyweight an anomaly and wants to use existing LEVEL with0 for it. Do not create a Bodyweight mode or added-weight model. This supersedes the earlier explicit-bodyweight proposal. Show the convention as Level0 for bodyweight in the editor.
2. Edit reminders currently edits persistent machine notes plus floor/area. Label this clearly as equipment notes/details instead of an unexplained reminder link.
3. Explain physical equipment versus movement: machine name/number identifies the particular item at a gym; exercise name identifies the movement. Preserve distinct identities/history even when names coincide. Future photo review should supply most of this rather than require redundant typing.
4. Replace free-text lb/kg/level selection with buttons for lb, kg and Level. No additional Bodyweight selector.
5. Equipment recorded list should show equipment names, not all fields/results/reminders. Tap an item for its details and editing.
6. Provide typo corrections for equipment, exercise and gym fields. Edit existing records in place; retain IDs, relationships and historical unit/context meaning. Clearly distinguish correcting text from changing a machine's resistance model. Existing saved data must not be reset or overwritten by a migration.
7. Bring screens toward the supplied approved visual references after this POC correction pass. Do not generate new pictures without a request. The current appearance is not visual acceptance.

Implementation boundary: existing schema1 already allows Level0; no migration or record rewrite is needed for that convention. Identity-safe edits preserve historical snapshots; unit changes apply to future entries and clear old-unit routine load targets. Correcting a shared exercise label affects current uses of that identity, never merges identities or rewrites completed results. Current UI remains a POC. Exclusive phone control and release notices must be IN CAPITAL LETTERS.
