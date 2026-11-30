> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Project status

## STOPPED — next-session entry point

Pete stopped development and requested a fresh-session handover. Read `NEXT_SESSION_HANDOVER.md` in this project root before proceeding. No development or phone operations are running.

The latest user reports override completion claims below: **Add new gym is missing from the Gym dropdown**, and **the Recents icon is still generic**. The handover records the missing Gym-tab `onAdd` callback, evidence boundaries, remaining feedback, current storage requirements and next actions. No fix was applied after the stop. Earlier token-budget/device-availability statements below are historical, not current instructions.

Updated23 November2026, Asia/Bangkok. Medium confirmed. Pete reports3% token allowance remaining for two hours and will be remote without the phone connected. Keep responses/reads short; queue incoming feedback for future changes. No ADB, phone inspection, installations, builds or autonomous development while merely collecting that feedback. No background work is running.

## Latest local UI batch

Pete said Medium/proceed and supplied Gym/settings/catalogue feedback. Completed local UI batch b267578f3c7594a639776bda7f10970e1abf6a42b14c4b7218b018a40a3bbcbd is now installed in place; details docs/gym-settings-cleanup-2026-11-23.md. Navigation Gym first, Add gym in dropdown, keyboard insets, inventory links/no search, compact Settings with Help, explicit report chooser, Recents identity, catalogue tile removal/cancel return and Show in photo action. Builds/lint pass; device UI checks pending. No phone used. Direct camera capture remains next separate feature.

## Current installed result

Gym Companion0.4.0/code4, APK b267578f3c7594a639776bda7f10970e1abf6a42b14c4b7218b018a40a3bbcbd. Phone control is released.92 JVM tests and6 isolated phone tests passed; lint0 errors/27 warnings. Evidence: artifacts/local-save-final-validation.json.

- Ordinary edits now use a phone-private atomic current file with verified readback and a bounded newest-state writer. Checkboxes remain enabled during healthy saves; actual failures block edits and retain onscreen changes with Retry saving.
- Shared folder is now one-way desktop/web reporting, published after Finish or manually on an independent worker. This explicitly supersedes the original shared-folder live-authority requirement. Continuous Syncthing does not participate in local saves.
- Upgrade validated/imported the previous dataset once. Exact data match verified before/after:2 gyms,3 equipment,2 routines,2 sessions,11 completed sets. No training results entered during migration/tests. Original media is now phone-private and copied to reporting when published.
- Desktop report independently verified on Windows at commit 36ea1e955045a59839ed45800a027243ff483124111430169f05b0c5ea3fbd41, no warnings. The report matches durable phone data; active drafts/rest are excluded.
- Synthetic12,483-byte verified local saves on the actual phone:1–40ms, median5ms. This is a save-path fixture measurement, not a guarantee for every interaction/dataset.
- Dense48dp set rows and per-row removal menu are installed. Whole-value numeric replacement passed phone tests on first tap and a second tap in the same field. Time chooser/custom bounds and native atomic-file backup recovery also passed isolated tests.
- Previous changes remain:343-entry catalogue, Gym-page grouping, icon/name, compact header, unique rest cue and rest cancellation on moving on. User visual/audio acceptance remains separate from code/build checks.

## Requirements and next work

Workout data is disposable until Pete declares the app in use; record this policy and avoid unnecessary preservation work. Account credentials/settings remain protected. Original handoff remains baseline except explicit later user revisions. Strong screenshots guide density/search/filter interaction. Do not claim full original-requirement completion: AI workout planning, typed cardio/duration logging, camera-at-gym proof, further photo interruption cases and deep-idle/reboot timer proof remain deferred/unverified.

NEXT: user-led review of the installed Gym/settings/catalogue changes, then collect Pete's remote feedback in artifacts/active-feedback-queue.json with brief acknowledgments. When he requests development again and allowance permits, address that queue locally; coordinate any phone validation separately. User review of save responsiveness, row density, checkbox usability and rest/audio interactions is still useful. Follow AGENTS.md: model-switch requests IN ALL CAPS, explain why work stops and state the next action.

## Key records

- docs/local-saves-reporting-2026-11-23.md — current architecture, migration/tests and limits.
- docs/gallery-auth-validation.md — historical live account/gallery proof; current storage/build above supersedes old authority statements.
- docs/rest-feedback-2026-11-23.md; docs/feedback-2026-11-23.md — feedback implementation chronology.
- artifacts/active-feedback-queue.json — full work list; later requests add to it.
- docs/archive/project-status-before-local-save-final-2026-11-23.md — preserved previous detailed status/history.

Latest UI installation verified: b267578f3c7594a639776bda7f10970e1abf6a42b14c4b7218b018a40a3bbcbd. Saved state and exact training-data preservation checked; no training edits. PHONE CONTROL IS RELEASED. Evidence artifacts/gym-settings-cleanup-install.json. User review of keyboard scrolling, Recents icon, catalogue Cancel and screen layout is next.
