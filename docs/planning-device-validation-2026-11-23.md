> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Planning, reporting and rest — device validation

23 November 2026, Asia/Bangkok. High confirmed. Pete authorized this phone window, then explicitly allowed removal of other training data. No Recents icon work was performed: the app-list icon remains reopened and deferred.

## Training-only reset

The app-owned controller replaced the live dataset through its normal atomic save/readback path. It was independently reopened and compared with the expected synthetic state: one sample gym, Validation Strength 23Nov, and two machines (Validation Press in pounds; Validation Row in levels). Old phone-private training originals were removed only from training-media, after metadata replacement was verified. Account storage/settings were not cleared, and the connected session was retained.

The resulting test dataset now contains one synthetic completed workout, two completed sets and one visible saved routine. Internal session-only backing records belong to the same test gym and are excluded from the saved-routine count. No active workout is intended at handback. This describes the active phone dataset and current report snapshot; historical project/recovery artifacts were not purged.

## Verified on the device

- In-place installs preserved the phone training-file hash. The original local assistant build passed 16 isolated UI/request regressions. Focused smoke checks were repeated after the UI/controller corrections; results are recorded separately rather than counted as new unique tests.
- A live request using only synthetic gym context produced a structured proposal without changing training data. Today-only approval created unchecked rows and a session-only backing record; explicit discard removed the draft.
- A second request in the same conversation revised the targets to two sets of six reps. The explicit new-routine action created the reusable routine and started it; no sets were marked completed by AI.
- Entering synthetic loads and checking sets worked. Pause/resume retained the rest remainder. Entering the next set cleared the old rest. Both between-set and between-exercise timer kinds were observed.
- A shortened screen-off timer posted its five-second warning at 4,957 ms remaining: 43 ms after this timer's five-second target. Notifications were enabled and the interruption filter was 1. This is one observed event, not a timing guarantee. **Pete could not check audibility**, so sound acceptance remains open.
- Finish automatically published the new completed workout without invoking the manual-update action. The desktop reader independently reconstructed commit a8b4ec4d26203cd46b85723dd8217792d9ef6058a96f67a4db265ae0bd0a8776 in the Windows report folder and exactly matched durable phone data. Draft/rest were absent. This establishes desktop delivery for this publication, not cloud synchronization or future delivery guarantees.
- Reopening the saved routine prefilled the exact machine's prior 10 lb load and six-rep targets. A force-stop/reopen preserved the draft and checked row; rest recovered as INTERRUPTED, with no implicit resume. Explicit Resume and Skip worked. That extra draft was discarded without adding a second completed session.
- Changing available time from 45 to 30 minutes rejected an already returned proposal and left training data unchanged. The original 45-minute preference was restored.
- Final corrected build: the stale-planning message cleared with the conversation, and an in-flight request cancellation settled without a displayed late proposal or training mutation. No automatic request retry was used.

## Corrections discovered during validation

1. A stale-proposal error had been stored in the shared error field, so it could remain beside a fresh reply. Planning errors now have their own transient state, cleared by a new request or conversation reset. Storage errors remain separate and are not hidden by this cleanup.
2. Startup conversation reset could cancel the shared model-catalog request because it checked generic aiBusy. Conversation reset now cancels only an actual in-flight planning request. Three cold launches loaded the existing selected account model without unexpected cancellation or account reset.

An earlier cancellation UI check was inconclusive because the response rendered while automation was locating/tapping a moving control. It was not recorded as passed. The later stable in-flight check passed. An intermediate post-fix planning attempt was blocked by the startup model-loading race; it was stopped without repeatedly sending requests. These observations are retained in the execution history rather than presented as successful planning checks.

## Remaining evidence limits

- User acceptance of workout density, ordinary responsiveness, layouts and sound remains pending.
- Deep-idle, full-device reboot and varied notification/audio policies were not tested. Process force-stop/reopen is a different test.
- Additional actual gym-photo capture/import/interruption/report cases remain open. Camera capture is on hold; cardio/duration logging is future phase, per Pete.
- AI modification of existing saved routines and library-expansion actions remain incomplete. Current AI actions create reviewed daily proposals or explicitly approved new routines.
- Recents app-list generic icon remains open, **do not fix now**. The individual task-card icon evidence does not resolve it.
- Latest release APK assembly/lint evidence predates the final planning-only controller/UI corrections. The final debug build is the installed/tested artifact; release execution remains unverified.

Evidence: artifacts/planning-phone-install.json; validation-gym-reset.json/log; planning-regression-device-tests.json/log; planning-display-regression-device-tests.json/log; planning-live-approval.json; planning-stale-context.json; planning-stale-context-display-fix.json; planning-cancellation.json; planning-startup-validation.json; planning-native-rest.json; planning-rest-warning-safe.log; planning-native-interruption.json; planning-automatic-report.json; and the planning-*.png native screenshots. Exact final build and source hashes are recorded in artifacts/planning-device-final-validation.json.

## Final handback

Installed debug APK SHA256: `b004b867e9b01c6acf172c8f819e8e73983bd67ee0a13d85fbb3b7cefdebba3b`. Final focused device suite: 5 passing tests (overlapping the earlier 16-test suite, not 21 distinct tests). Debug build/test APK and lint passed: 0 errors/27 warnings. All final native startup, stale-message and cancellation checks passed on this corrected build. No active draft/rest remained; phone control was released with Workout ready. Pete confirmed Medium for the remaining documentation work. User acceptance remains pending.
