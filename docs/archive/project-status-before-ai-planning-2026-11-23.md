> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Project status

Updated 23 November 2026, Asia/Bangkok. Development resumed at Pete's request. Medium confirmed by Pete. **Phone control is released; no work is running in the background.**

## Current installed build and verification

Gym Companion 0.4.0/code 4, APK SHA256: 831d8433b0bcfbdd4eccbd9cea20534a103808f1158b5be71c89afcd961015a5.

- App and Android-test APKs built; lint passed with 0 errors/27 warnings.
- 15 isolated device tests passed: dropdown (2), equipment (6), navigation (4), photo review (3). Photo fixtures use cache files and separate preferences. Live training-file hash was unchanged across installs/tests.
- Native Gym-tab Add new gym menu/form verified; callback omission fixed. Active-draft Add remains visible but disabled with finish/discard instructions; that restriction passed an isolated UI test.
- Recents custom icon visually verified on the actual MainActivity card, including after the final photo update. Resource-backed task identity replaces the modern bitmap path.
- Actual equipment Cancel returned to catalogue. Native inventory links/no search, tab order, Settings/Help/report-folder action, catalogue tile removal and plain photo proposal names were inspected.
- Catalogue scrolled with keyboard open. The current Gym edit form fit all fields above the keyboard; longer/smaller-screen overflow cases remain unproven.
- Enlarge photo now opens a full-screen original-photo viewer with zoom/reset and pinch/pan support. Native zoom buttons/reset/return were verified; multi-touch gesture acceptance remains separate.
- Confirmed/ignored candidates leave the review queue. Synthetic confirmation and ignore/reload tests passed; gym equipment and source-photo associations were retained. Existing native review showed pending candidates only.

These are implementation/build/device results. **Pete's visual/usability acceptance is not recorded. Do not describe all feedback as accepted or all original requirements as complete.** Full 18-item review: docs/feedback-verification-2026-11-23.md. All 38 queued feedback items retained with separate implementation/build/device/acceptance fields in artifacts/active-feedback-queue.json.

## Architecture and data policy

- Live authority remains the private phone AtomicFile files/training-live.json with verified readback and a bounded latest-state writer. No storage-controller/domain implementation changed in this UI batch.
- Original media remains phone-private. Shared folder is a one-way desktop/web report destination after Finish or manually. Continuous Syncthing does not participate in ordinary phone saves; desktop edits are not automatically imported.
- Workout data is disposable until Pete declares the app in use. This does not authorize account/credential resets. No account settings were changed or AI image-analysis requests made in this batch.
- Prior 92 JVM/6 isolated storage-device tests, local-save timing fixture, migration and report-reconstruction results remain historical evidence recorded in docs/local-saves-reporting-2026-11-23.md; they were not rerun as this UI batch's validation.

## Remaining work and next action

Next checkpoint: Pete's review of the installed UI/photo fixes. Camera capture can be implemented locally next; any installation or phone validation requires another coordinated window. Direct camera capture and a real gym-floor trial are still NOT implemented/validated. Gallery multi-machine analysis exists; current review displayed an existing stored original and proposals without requesting fresh inference.

Retain earlier limits: additional actual-media import/report validation, real subsequent Finish-triggered automatic reporting, active-workout density/save responsiveness, rest/audio/background/deep-idle/reboot behavior, and release-only save-status behavior. AI workout planning/conversation and typed cardio/duration logging remain incomplete. Strong screenshots remain a visual reference; unavailable earlier attachments were not newly inspected.

## Evidence and history

- artifacts/dropdown-photo-validation.json — current build, source hashes and verification scope.
- artifacts/dropdown-feedback-device-tests.log/json — 15 passing isolated device tests.
- artifacts/dropdown-recents-install.json — final in-place install/hash preservation.
- artifacts/dropdown-feedback-device-ui.json; dropdown-feedback-remaining-ui.json; dropdown-photo-final-device-ui.json — targeted native checks.
- artifacts/feedback-gym-menu-final.png; feedback-recents-final.png; feedback-photo-pending-only.png; feedback-photo-full-screen.png; feedback-photo-zoomed.png — native screen evidence.
- NEXT_SESSION_HANDOVER.md — historical incoming handover; its earlier stop/build statements are superseded by this status and the current feedback review.
- docs/archive/project-status-before-dropdown-photo-2026-11-23.md — previous status preserved, including obsolete collection-only instructions and token-allowance statements.

## Reopened feedback — Recents list icon

Pete supplied a screenshot showing a generic Android icon beside Gym Companion in the Recents app-list overlay. This overrides any broad claim that Recents is resolved. The earlier custom-icon proof covers the individual task card only. **Do not fix now**: record and defer this issue while continuing the other authorized local work. No phone access was used for this report.
