> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Assistant retention and multifunction photo capabilities — 25 November 2026

Later same-day checkpoint: cross-photo matching and final source-only checks are completed; see [cross-photo matching](cross-photo-matching-2026-11-25.md). The next-task/reasoning recommendations and incomplete final lint below describe this earlier checkpoint, not current status.

## 1. Source behavior

Item 7: The unsent Assistant editor now belongs to WorkflowApp above the conditional tab content. It survives Gym/Workout/Assistant navigation and saved-instance restoration while the tab is hidden. Changing gyms retains the existing editor-reset behavior. The two-stage Clear conversation handler is unchanged: clear turns/proposal first while preserving text; when turns are empty, clear text. Request history remains submitted requests only, 24 hours, independent of editor text.

Item 4: PhotoCandidate and durable queued suggestions now carry a bounded list of additional specific exercises with setup/attachment requirements. Existing serialized candidates/jobs decode with empty defaults; training schema remains 3. Analysis instructs the model to inspect all visible stations, enumerate supported movements and flag uncertain attachments/functions, while retaining one machine/rectangle. It also asks for one compact dumbbell/barbell collection rather than equipment per weight/exercise; neither rule guarantees model compliance.

New-machine confirmation offers unchecked additional exercise choices. Explicit choices attach to the same stable equipment ID through existing additionalExerciseIds. Requirements are appended to equipment notes and included in future planning context. Unchecked suggestions do not enter the confirmed exercise mapping. These requirements remain visible user-reviewed notes, not hard-coded mechanical suitability checks. Existing-machine linking offers the same opt-in choices and preserves name, units, area, primary exercise and training history. Existing notes are preserved as a prefix when requirements are appended. Ordinary manual/AI workout approval routes retain their existing movement behavior; photo choices are not an exhaustive permanent whitelist.

Equipment details list the additional supported movements and offer Review exercises from photo. Reviewed photos can be analyzed again without deleting earlier reviews, saved equipment, photo links or originals. The analysis job records earlier candidate IDs so durable-result recovery appends new proposals once and does not suppress the result merely because earlier candidates exist. Pending reviews must be resolved before another analysis. New proposals still require explicit confirmation or matching to recorded equipment; automatic cross-photo visual matching remains open.

Pete's supplied yellow cable-machine image and ChatGPT screenshot are the motivating example: a result limited to seated cable row misses other possible functions. The implementation does not treat every movement in that screenshot as mechanically established by the original photo. No live model inference was sent during this local change.

## 2. Verification

- 141 core tests passed, 0 failures/errors/skips, including five new cases covering legacy decode, bounded capability parsing, opt-in mapping/round-trip, exact-machine history preservation and non-destructive reanalysis replay.
- 9 independent Node report-reader tests passed, including a new schema-3 fixture with photo capabilities, original media checksum, one equipment ID and multiple movement mappings.
- Three new native UI regressions were added and compiled: editor navigation/restoration/clear, new-machine opt-in/reopen and existing-machine opt-in linking. They were NOT executed. Phone remains released; no ADB, phone inspection, installation or production mutation occurred.
- First local app/test APK build and lint completed successfully (0 lint errors, 30 warnings). A final pass after source refinements completed core tests and app/test compilation/packaging, then was cancelled during lint at Pete's instruction. Do not describe final-source lint or native behavior as fully verified.

## 3. Versions and delivery

Last independently verified phone installation remains 0.7.2-request-history/code 13. The established Drive download remains 0.7.3-photo-grouping/code 14, delivered but not verified installed, device-tested or accepted.

Source version is 0.7.4-photo-capabilities/code 15. An existing local draft APK was built before the new instruction: android/app/build/outputs/apk/debug/app-debug.apk; 11654130 bytes; SHA256 da4b9b58cf45dd5a661be3563e889f2a04ab4b739d5e6439a6cecefcea5936f4. It was NOT uploaded, installed, device-tested or accepted. No versioned delivery copy was made. This is a local build record, not a release claim.

**Superseding instruction:** Do not build APKs unless Pete explicitly asks. Do not automatically upload updates. Future checks should use core:test, compileDebugKotlin, compileDebugAndroidTestKotlin and/or lintDebug without APK assembly tasks as appropriate. The old build-photo-capabilities.cmd is historical evidence and includes assembly; do not rerun it without a new APK request.

## 4. Next work and dependencies

Cross-photo visual matching/reconciliation is the next item 4 development task. High is recommended before that phase because stable equipment identities and history must survive ambiguous visual matches; ask IN ALL CAPS and wait for confirmation. No such setting change has been approved in this checkpoint. Real cable-machine inference, repeated-unit grouping, opt-in photo flow visual acceptance and interruption/report cases need a newly coordinated phone session or Pete's manual feedback. Before any install/data-risk work, obtain and verify a fresh complete recoverable training/media backup. No new APK without request.
