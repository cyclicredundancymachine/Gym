> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Photo deletion — 24 November 2026

High explicitly confirmed. Version 0.6.3/code 9 adds Delete photo in review, including saved originals and sample photos. Confirmation states that photo candidates and location-photo links are removed, while confirmed gym equipment, routines and completed workouts remain. The Gallery source and existing desktop/report copies are retained.

## Save and cleanup ordering

Deletion first persists/readbacks an exact private cleanup intent on the training writer. It then applies PhotoDomain.deletePhoto through the ordinary cumulative atomic-save controller, merging the latest workout state. Raw image cleanup is scheduled only after healthy saves finish (pending zero). A report-executor barrier lets older immutable report publications finish reading originals; cleanup then returns to the training writer, reloads validated durable metadata, and removes only exact unreferenced content-addressed private media names. Imports and training writes use the same writer. Shared image filenames are retained while any photo asset references them. Media reads/deletes are synchronized. No directory traversal, recursive cleanup or broad orphan sweep is used.

A journal survives interruption after metadata commit. Startup loads it and retries only those named files; if a photo remains referenced (for example an interrupted/aborted deletion), its file is preserved and the intent can be cleared. Cleanup failures retain the journal and show Retry photo cleanup; a failure to prepare the journal keeps the photo intact. Failed metadata saves never authorize physical cleanup. Only one deletion/cleanup is admitted at a time to prevent a later deletion intent being consumed before its metadata save. Ordinary workout input remains available while report barriers/cleanup run.

## Analysis and photo references

The analysis pump does not start requests while deletion is being prepared. After metadata removal, queued/result jobs for that photo are removed; a running request is cancelled with the existing epoch guard. Late results cannot recreate an absent photo. Saved-result callbacks also require the asset still to exist. Deleting an active analysis may pause the remaining queue; Resume queued analysis continues unrelated queued photos explicitly. Confirmed machine identities/history remain even when their only location photo is deleted; Locate then reports no photo. Other photos/regions remain unchanged.

## Verification boundary

Four new core cases verify exact-record removal with equipment/routine/history retention and JSON reload, shared filename references, wrong-gym/missing-photo rejection, and stale analysis selection/application rejection. Five new isolated Android cases cover Cancel, deletion/private cleanup with unrelated files retained, first/last shared-original deletion, failed metadata-save retention, and guarded/idempotent media cleanup. Android cases compile only; none were run on the phone in this pass. Exact build/core/lint results and hashes: artifacts/photo-deletion-validation-2026-11-24.json.

No phone/ADB, user-gallery deletion, account changes or training reset. The existing approved Drive download was updated to 0.6.3, with metadata name/size/sharing read back. Phone-local atomic data remains authoritative. Next: deliver/install the exact build in place when requested/available, execute isolated tests and validate actual gallery/sample/saved-original deletion, analysis-in-flight cancellation, interruption/reopen, cleanup retry and Locate/history behavior on the device. Existing one-way desktop report archives are intentionally not purged. Prior Finish/prefill/reminder checks remain pending; Recents icon remains unresolved. Camera held, cardio future phase and AI existing-workout editing Phase 2 remain unchanged.
