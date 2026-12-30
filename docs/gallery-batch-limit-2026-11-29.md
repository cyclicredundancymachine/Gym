> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Gallery import batch limit — 29 November 2026

Item 4: removed the five-photo app limit at both enforcement points. WorkflowApp now uses the default PickMultipleVisualMedia contract instead of maxItems=5. GymController imports every returned URI instead of taking the first five. The import dialog no longer advertises five photos. The phone’s gallery/system picker may still impose its own limit; this change does not promise unlimited platform selection. See [Android photo picker documentation](https://developer.android.com/training/data-storage/shared/photo-picker#select-multiple-media-items).

The existing import loop remains sequential, saving each original and cumulative training state before advancing. Saved progress remains recoverable if a later image fails. Automatic analysis is queued after import; the analysis request’s image limits are separate from gallery batch size. Per-photo format/size checks and current production protection remain. No photo-retention/compression migration or existing-photo deletion was added.

App and native test code compilation plus lint passed (0 errors/32 warnings). A new isolated native regression imports 12 distinct PNGs, checks persisted media/training records, then imports two more followed by an invalid file and checks earlier imports/jobs/reopen. It is compiled, NOT executed; no phone/emulator/device result is claimed. No core-domain tests were rerun for this app/UI-only change.

No APK was built/uploaded and no phone/production data was accessed. The existing delivered 0.7.4 APK hash and mtime are unchanged; it still has the old five-photo cap. The next explicitly requested APK must increment version/code and include both this fix and the pending exercise-discovery breadth amendment. Evidence: artifacts/gallery-batch-validation-2026-11-29.json.
