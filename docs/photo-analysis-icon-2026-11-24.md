> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Photo analysis and Recents package icon — 24 November 2026

Pete authorized High and clarified that deferred work stays active at the bottom of the list. Explicit camera hold and cardio future-phase decisions remain in force. Phone unavailable until tonight; no ADB, installation or phone inspection in this pass.

## Implemented locally

- Settings → Photo analysis: Manual (default) / Automatic, persisted privately. Automatic opts in to sending new imports to the selected connected ChatGPT model using its plan allowance. Existing imports are not silently swept into analysis.
- Imported originals are verified and saved locally first. New imports queue automatically in Automatic mode. Requests run one at a time for the selected active gym while the app is resumed; photo review can be closed and normal training edits continue. Proposed machines appear together on the Gym screen with explicit Review actions. Inventory still requires confirmation.
- A separate private AtomicFile journal stores queued/in-flight/result states. RUNNING at process interruption becomes INTERRUPTED and requires explicit Retry, avoiding uncertain automatic resend. Saved READY/SAVING results recover without another AI call. Failures pause analysis and preserve originals/training. Manual mode stops unsent automatic jobs; each can still be explicitly analyzed. Cancelled requests require explicit retry.
- Image previews use a separate reader from network analysis, so enlargement does not wait behind an AI call. Proposal confirmation/ignoring can continue during another photo's analysis.
- Prior local changes retained: Import N labels; fully confirmed/ignored imports leave the main list and remain accessible under Saved originals. Physical equipment/photo links and originals are retained.
- Recents candidate fix: application icon and roundIcon now use density-specific bitmap versions of the existing gym artwork. MainActivity retains its adaptive launcher icon and existing task-card identity. APK package-icon consumers therefore receive actual bitmap artwork. Version 0.5.0-photo-analysis/code 5 distinguishes this update. This targets the app-list surface Pete reported; its OEM behavior is still unproven.

## Verification boundary

Local core tests, app/test APK build, lint and APK resource inspection are recorded in artifacts/photo-analysis-icon-validation-2026-11-24.json. New Android tests cover opt-in/queued import/local edits and package-icon loading; they are compiled only until a coordinated phone window. Existing import-list tests are also compiled, not yet executed. No live AI request, phone behavior or user acceptance is implied by local checks.

The installed phone build remains b004b867e9b01c6acf172c8f819e8e73983bd67ee0a13d85fbb3b7cefdebba3b (0.4.0/code 4). Preserve Pete's newer imported photos and confirmed ab machine for reproduction; earlier synthetic dataset counts are historical.

## Limits and next phone checks

This is asynchronous work within the app, not an Android service promising completion after OS termination. Pending work continues when returning to its gym. If the process stops between saving an imported original and registering its queue entry, that original remains available for explicit Analyze. Actual-media interruption/report cases remain open. No changes were made to phone-local training authority or one-way report publication.

Tonight, coordinate phone access before ADB. Install the exact recorded APK without resetting current data; verify installed hash/version and local data preservation. Execute isolated tests, then verify the completed import disappears after Close while inventory and original remain available. Check Manual → Automatic, several imports → proposals without per-photo Analyze, navigation/edit responsiveness, cancellation/force-stop → explicit retry, and pending/confirmed/ignored transitions. Verify the exact Recents app-list overlay from Pete's screenshot separately from the task-card and launcher icons. Do not claim the icon resolved until that surface is observed; user acceptance remains separate.

Other outstanding numbered tasks remain in artifacts/outstanding-work-2026-11-23.json. Audibility, deep idle, full-device reboot, longer-content keyboard/gestures, release execution and real-media reporting still need their recorded checks. Camera is ON HOLD; cardio is FUTURE PHASE.

## Further local validation — phone still unavailable

Pete confirmed High and asked for continued local work. Queue selection and saved-result application now share core functions used by GymController, with seven queue tests covering Manual/Automatic selection, selected-gym isolation, interrupted requests, confirmed/ignored review replay and empty results. All 107 core tests passed. The new Android fixture was corrected to supply required gym addresses before device execution. Debug/test APKs and unsigned release APK build passed; debug lint: 0 errors/27 warnings, release lint: 0 errors/25 warnings. Release package inspection confirms no debuggable flag and raster package icons. This is build/resource validation, not release runtime validation. Exact latest hashes are in the validation JSON. No phone commands, installation, inference or user acceptance occurred. Next remains a coordinated phone window; preserve current imports and equipment.
