> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

> **25 November subsequent APK — 0.7.3/code 14:** Photo analysis now requests one proposal per group of visibly identical machines within one photo (e.g. a row of treadmills/ellipticals), highlighting one clear representative. Different models/functions/resistance mechanisms and uncertain choices remain separate. Model-guided rule only: real-photo validation/user acceptance pending; no automatic saved-inventory cleanup or cross-photo reconciliation. Local app build/lint pass (0 errors/30 warnings), signing matches installed build, SHA256 `0950de67ae538c90c1bf8d609b6c063f6fb802d2a716e6371705aca5c9fdc185`. APK delivered to existing Drive download; name/size/sharing readback verified. **NOT installed/device-tested; installed phone remains 0.7.2 and PHONE RELEASED.** Pump and all production data untouched. Next: Pete installs APK and checks a repeated-machine photo; later phone work requires coordination/backup. See docs/photo-identical-machine-grouping-2026-11-25.md.

> **25 November completed production phone checkpoint — 0.7.2/code 13, High:** Installed APK SHA256 `7e403fce81f274401be0f63014844e89eb5622644a3a3c28d03de2da0d0489a0`; verified pre/post production backups and preserved account. **Pump now uses populated gym ID 63db85ef-79e2-459a-b548-c9483818e59f, address Chiang Mai, south side, with all 23 equipment/23 photos intact.** Prior empty Pump and separate synthetic gym are archived; empty day 1 routine retained. All original records/media verified unchanged except explicitly requested gym metadata/archive changes and schema defaults. 28 distinct native checks passed after test-only numbering fixes; live three-movement/two-set AI preview/apply/reopen, request recall/persistence and two-press clearing verified. Synthetic image selected-number/yellow-outline/name visually checked. No active workout; test APK removed. **PHONE RELEASED; user acceptance pending normal use.** Final backup artifacts/production-backup-2026-11-25-1795579445391. Historical sample flags remain but production data is protected. New editor-tab text-loss observation and earlier photo matching/multifunction/free-weight gaps remain open. Pete AFK rest of day: no APK needed now, only for subsequent updates; Drive download was NOT changed. Next: normal-use review and remaining local work; no later phone access without coordination/fresh backup. See docs/production-device-validation-2026-11-25.md and artifacts/production-072-final-validation.json.

> **25 November local request history — 0.7.2/code 13:** Assistant → Request history recalls submitted workout prompts from the last 24 hours (up to 100), with time/gym labels. Select copies text without sending, changing gym or clearing conversation. Private preferences persist across restarts; expired records hidden/pruned during app use; no exact background byte-deletion guarantee. Includes all earlier named-exercise/schema3/photo/clear fixes. 136 core tests pass (3 new history cases), app/test builds and lint pass (0 errors/30 warnings), SHA256 `7e403fce81f274401be0f63014844e89eb5622644a3a3c28d03de2da0d0489a0`. **NOT installed/device-tested/user-accepted.** No phone/data access or production backup. Next: coordinated phone window, verified Pump training/media backup, install and verify history plus pending live named-exercise planning. See docs/request-history-2026-11-25.md and artifacts/request-history-validation-2026-11-25.json.

> **25 November local conversation-clear fix — 0.7.1/code 12:** Clear conversation retains editable input while removing existing AI turns/proposal; when turns are already empty it clears input too. Includes 0.7.0 named-exercise planning and prior photo fixes. Debug app/test builds and lint passed (0 errors/28 warnings), SHA256 `a9cfd1ec3e42097e6b7a0b1d1de5e5148223f601830467ade9dacc441c9f0722`. Core/report source unchanged from the passing 0.7.0 checks (133 core, 21 Node); this new UI interaction is not device-tested. **NOT installed/user-accepted; no phone/data change.** Next: coordinate phone access, verify recoverable Pump training/original-media backup, install cumulative update and check both clearing workflows plus real named-exercise planning. See docs/conversation-clear-2026-11-25.md and artifacts/conversation-clear-validation-2026-11-25.json.

> **25 November local AI-creation fix — 0.7.0/code 11, High confirmed:** Explicit exercise names in structured proposals; one physical machine may have several distinct workout movements with independent targets/history. Approval/apply/manual-add/Finish/report handling updated. Schema3 keeps primary equipment mappings and existing record/photo/history IDs; legacy migration and three-exercise recall regressions pass. 133 core tests, 19 report/storage plus 2 phone-policy checks pass; debug app/test build and lint pass (0 errors/28 warnings). SHA256 `a0ce1d57b8fc87f7040bf082f88eed82761c9465e7e0d864ff9642599e08aa29`. Includes prior 0.6.4 photo highlighting/default-import fixes. **NOT installed, device-tested, live-AI-tested or user-accepted.** No phone/data change or backup performed. Automatic photo multi-function enumeration/free-weight grouping/cross-photo matching remain open. Next: coordinate connected phone window, verify recoverable Pump training/original-media backup, install preserving account/data and validate a fresh named-exercise proposal. Existing generic workouts remain unchanged. See docs/exercise-specific-planning-2026-11-25.md and artifacts/exercise-specific-planning-validation-2026-11-25.json.

> **25 November blocking AI-creation defect:** Three narrated cable exercises became one generic Cable exercises entry with six sets. Source confirms planned items contain only equipmentId/sets/reps, forbid repeated equipment IDs and apply the equipment’s single stored movement. Specific movements never enter the structured plan. Current-phase fix: distinct exercise choices on one physical machine, matching preview/apply/reopen and separate targets/history. NOT fixed by local 0.6.4 photo UI build; not deferred AI editing. Pump remains protected; no phone/data change. Next: local proposal/domain/UI/report implementation and regressions; coordinate verified production backup before installing/migrating. See active-feedback-queue.json item ai-plan-narrative-exercise-loss.

> **25 November local photo-review fix — 0.6.4/code 10:** One numbered yellow box and matching name identify the active proposal; Show in photo opens its named full-screen view; numbering stays stable as items are reviewed. Sample / test photos now defaults OFF for real-gym imports. Debug app/test builds and lint passed (0 errors/28 warnings), SHA256 `2fafe4cc50979fd50e428561feb4917274fd800736f17211c608730bbfdc6933`. **NOT installed, device-tested or user-accepted.** Installed/delivered build remains 0.6.3. No phone access, data/schema change, sample-photo move or production backup. Pump protection remains active. Next: coordinate phone window, verify recoverable training/original-media backup, then install and validate. See docs/photo-review-highlighting-2026-11-25.md and artifacts/photo-review-highlighting-validation-2026-11-25.json.

> **25 November equipment clarification:** Multi-equipment gallery analysis can return up to 50 proposals, with user confirmation; exhaustive recognition and dumbbell-rack-specific accuracy are not established. Current Equipment/PhotoCandidate links one exercise, so desired compact free-weight grouping and one stationary multifunction machine with multiple exercise choices are OPEN requirements, not implemented/built/device-tested. Recorded in active-feedback-queue.json as free-weight-inventory-grouping and multifunction-machine-exercises. No phone/app/data change. pump production protection remains active; any future schema/data work requires coordinated verified backup and preservation checks.

> **PRODUCTION DATA PROTECTED — 24 November 2026:** Pete will production-test on the morning of 25 November and create **pump**. Preserve pump and all associated equipment, photos/originals, location links, routines, completed workouts/sets and active drafts. Treat user-entered training data as non-disposable now. Earlier blanket wipe/reset authorizations are superseded. Read AGENTS.md and DATA_PRESERVATION_POLICY.json. Before updates/migrations/data-risk operations, coordinate access and independently verify a recoverable backup of phone-local training JSON plus referenced originals, excluding credentials; verify preservation afterward. No phone access or backup was performed for this policy update; pump creation/stable ID remain unverified. Next: Pete creates pump and tests; next coordinated development window identifies its stable ID and verifies backup before modifying the installation/data.

> **ChatGPT reconnect resolved — 24 November (High):** Fresh user-driven authorization recovered the connection after TOKEN/status IOException > EOFException. Native app independently shows connected plan access and a nonempty model catalogue; both survive cold reopen. Training-file hash unchanged. No product change/new APK, app reset, credential/callback inspection or network-settings change. Original dropped-response cause remains unestablished. **PHONE RELEASED, connected session preserved.** Next: Pete selects an image-analysis model in Settings before using AI; no inference was sent in this check. See docs/chatgpt-reconnect-2026-11-24.md and artifacts/chatgpt-reconnect-final-2026-11-24.json. Earlier reset/not-connected statements below are historical.

> **24 November completed device checkpoint — High confirmed:** 0.6.3/code 9 installed; base.apk SHA256 independently verified before and after cleanup: `08e12fd974a9e00873865b47e21938fce9b6ea4a5ae2069514539bd19d200149`. **Edge-list icon FIXED and explicitly accepted by Pete.** Samsung One Hand Operation+ 9.4.23.0 returned correct Gym artwork through its icon API; off/on left the old process running, while a process-only restart refreshed the list (no switcher settings/data clear, no reboot, no product change). 26 distinct native functional checks passed after correcting one test fixture; separate icon diagnostic passed. Live permanent Finish, history prefill and checkbox-only completion verified; one Finish tap needed repeating, cause unestablished. Pete heard the one-minute inactivity reminder; five-minute default restored before reset. Gym-tab Add new gym verified. **PHONE RELEASED:** final authorized app-only wipe leaves zero gyms/equipment/routines/sessions, no draft/rest; test APK removed. Sign-in/preferences/report-folder selection reset. External Gallery/report folders untouched. Phone-local saves remain authoritative. Other real-use/visual acceptance, fresh live Gallery/AI/media reporting, long-keyboard/release and deep-idle/reboot/audio-policy checks remain. Next: Pete reconnects ChatGPT, configures reporting if desired, and tests normal use; coordinate any later phone window. Camera held, cardio future, existing-workout AI editing Phase 2. See docs/device-validation-2026-11-24.md and artifacts/device-063-final-validation.json. Earlier checkpoints below are historical.

> **Latest:** 0.6.3/code 9 includes photo deletion and all prior prefill/Finish/reminder/removal/Locate/density changes, built and delivered via approved Drive link. Read PROJECT_STATUS.md and docs/photo-deletion-2026-11-24.md. 128 core tests pass; no phone tests/install. High confirmed. Preserve current data and coordinate device access.

> **Latest checkpoint:** 24 November local version 0.6.0 includes machine Remove/Restore and workout notification/configurable reminders, plus prior catalogue/Locate/density work. Read PROJECT_STATUS.md and docs/machine-removal-workout-reminders-2026-11-24.md. Build/tests pass within stated scope; no device installation/validation. High was confirmed. Preserve current phone data; coordinate device access and resolve APK delivery sharing before cloud updates.

> Latest checkpoint: 24 November local photo-analysis/import/icon work is documented in PROJECT_STATUS.md and docs/photo-analysis-icon-2026-11-24.md. New APK is not installed; coordinate phone access tonight and preserve current imports. Historical do-not-fix-Recents language below is superseded: deferred means active at bottom priority.

> Historical handover: Pete explicitly resumed development in the continuation session on 23 November 2026. Read PROJECT_STATUS.md and docs/feedback-verification-2026-11-23.md for the current installed build, completed fixes, evidence limits and next work. The stop instruction below records the prior session only.

# Gym Companion — next-session handover

Prepared23 November2026, Asia/Bangkok. **Pete explicitly stopped development and requested this handover. Do not resume work in this chat. No phone control is active.**

## Start here

Workspace: `C:\Data\Applications\Gym`. Native Kotlin/Compose Android app; package `com.petegym.companion`. Visible name **Gym Companion**, not Cycling Gym Companion. Historical handoff/build/theme identifiers still contain Cycling; these do not require a package rename.

Follow the current AGENTS.md instructions supplied by Pete. The next agent must independently attempt both complete startup reads:

- `C:\Data\Documents - Pete\Vault\Petes Vault\00 - AI Memory\01 - Governance\Pete - AI Operating Manual.md`
- `C:\Data\Documents - Pete\Vault\Petes Vault\00 - AI Memory\01 - Governance\AI Analysis Modes.md`

Their last observed modification times were2026-11-16T08:06:17.807Z and2026-11-10T13:29:51.375Z respectively. A previous agent's read does not replace the next agent's read. No further personal-vault lookup is needed for ordinary project work. Read this document, PROJECT_STATUS.md and the original requirements before editing.

## Immediate priorities: two user-reported failures

Pete lost confidence because feedback was described as addressed without verifying the installed interaction. **Do not claim all feedback is resolved.**

### 1. Add new gym is missing from the Gym dropdown — OPEN, source defect confirmed

Pete requested moving Add new gym from the page bottom into the gym dropdown. The bottom button was removed, but the Gym-tab header calls GymChooser without `onAdd`. GymChooser renders the menu item only when that callback exists.

- `android/app/src/main/kotlin/com/petegym/companion/ui/WorkflowApp.kt:77`: Gym branch has `onSelect = c::selectGym` and **no onAdd**.
- The active-Workout branch around74 and other selector around81 do pass `onAdd = ::addGym`.
- `ui/GymControls.kt:32`: conditional `if (onAdd != null)` explains why the Gym menu item is absent.
- The helper patch used JavaScript `.replace`, which changed only the first matching call. No fix was applied after Pete said stop.

Next: wire the Gym branch correctly and test the actual Gym-tab menu. Also inspect draft restrictions: `GymControls.kt` disables creation while `state.draft != null`, and GymDomain.addGym rejects switching gyms during a draft. Do not silently remove the menu item or relax workout integrity rules; show a clear reason/action when creation is unavailable. Test both no-draft and active-draft cases. The current AppNavigationTest only checks the closed menu/empty state and did not catch this bug.

### 2. Recents icon is still generic — OPEN, user-confirmed after installation

Custom launcher/adaptive/themed assets exist. Latest changes explicitly set the activity icon/label and MainActivity.configureTaskIdentity draws the app icon into ActivityManager.TaskDescription. **Pete still reports a generic Recents icon.** The previous agent never visually verified that Recents card after installation.

Inspect MainActivity.kt, AndroidManifest.xml and res/mipmap-anydpi-v26/v33/ic_launcher.xml. Verify the actual affected task/activity and installed resources with a coordinated phone window. Isolated Compose tests launch ComponentActivity, which is a hypothesis worth checking; OEM caching/task behavior is also unproven. Do not blame caching or declare this resolved from manifest/source inspection. No code change was made after this latest complaint.

## Latest installed build and evidence boundaries

Installed APK SHA256: `b267578f3c7594a639776bda7f10970e1abf6a42b14c4b7218b018a40a3bbcbd`, version0.4.0-gallery/code4.

Latest UI install used `adb install -r`; saved state was checked, training JSON compared before/after, installed hash verified and app reopened with Saved on this phone. No training edits/account inspection. Evidence: `artifacts/gym-settings-cleanup-install.json`. This proves installation/data preservation/opening, **not** the dropdown, Recents, keyboard, list or Cancel interactions.

- Latest UI app/test APK build and lint passed:0 errors/26 warnings. `artifacts/gym-settings-cleanup-build.log` and `gym-settings-cleanup-validation.json`.
- Two new EquipmentUiTest cancel/success tests compiled, not executed on the phone.
- Earlier storage build `b4dcff749d934b47b7cd6f40e43bc922b7e5ace0ee3be01752aa3076573fada8` passed92 JVM tests and6 isolated device tests. Those results apply to their tested build/components, not every later UI change.
- Numeric first/repeated-tap replacement, time chooser and native atomic-file recovery passed isolated tests. A12,483-byte synthetic save fixture measured1–40ms, median5ms. Do not present this as a timing guarantee for all real data/interactions.
- Full evidence: `artifacts/local-save-final-validation.json`; underlying logs named there.

## Current architecture — explicit changes to original requirements

**This supersedes older shared-folder-as-live-authority notes.** Pete said desktop/web are for reports and Syncthing runs continuously; ordinary phone input must not wait for it.

- Live authority: private Android AtomicFile `files/training-live.json`, handled by core/LiveTrainingStore.kt and storage/PrivateTrainingFiles.kt.
- Original media: private `files/training-media`. Credentials are elsewhere and must never be read/logged/copied.
- LatestSnapshotWriter keeps one in-flight save and the newest cumulative state, rather than a per-keystroke history backlog. Local acknowledgment requires atomic write/readback. A failure retains onscreen changes and exposes Retry saving.
- Checkbox readiness no longer requires pending==0; valid edits can continue while healthy local saves serialize. A real failure still blocks writes visibly.
- Report copies: after a newly completed workout, or Settings manual update, on a separate executor. Existing PortableStore hash/commit format is retained there. Report payload excludes draft/rest. Report failure does not make phone data read-only. Desktop edits are not imported automatically.
- One-time upgrade imported and exactly compared the previous data; no recurring shared-folder scan on ordinary saves. Native report publication was manually verified and independently reconstructed on Windows at commit `36ea1e955045a59839ed45800a027243ff483124111430169f05b0c5ea3fbd41`. Automatic Finish scheduling exists but a real subsequent Finish-triggered report refresh is not separately proven.
- Shared report location: `C:\Data\Documents - Pete\Gym Data`; phone `/storage/emulated/0/Data/Documents - Pete/Gym Data` with retained SAF permission. Do not use that folder as live authority again.

See `docs/local-saves-reporting-2026-11-23.md`. Photo migration/import/export under the new split needs further actual-media validation.

## Data, account and recovery policy

**Production-data protection supersedes earlier disposal permissions.** Pete will create pump for production testing on 25 November. Preserve all user-entered training data and originals; obtain and verify a recoverable backup before installation/migration/data-risk operations. No app-wide wipe/uninstall or destructive replacement for testing without fresh action-specific authorization. Locate pump’s stable ID in the next coordinated phone session; do not assume creation/backup is verified. Read AGENTS.md and DATA_PRESERVATION_POLICY.json. The reset history below records prior authorization only.

Earlier read-only errors came from missing originals referenced by historical shared-folder snapshots. Their deletion cause is unknown. Pete explicitly allowed discarding all training data.215 portable files per side were archived after local backups; only the recovery marker was reset. Account storage was not cleared. Archives remain under recovery-* subdirectories and artifacts/recovery-*-dataset. Do not reintroduce the broken dataset or replay old recovery scripts.

Later restored pump fitness2.0's known gym/equipment/routine, then separately tested entry via a clearly named synthetic gym. One synthetic10lb/1rep set was finished there; that gym was archived. User subsequently entered more actual test data. Counts at the last verified storage migration/report checkpoint:2 gyms,3 equipment,2 routines,2 sessions,11 completed sets; these are historical observations, not a requirement to retain that data.

Connected ChatGPT plan/model access and real gallery inference were previously verified. Preserve the connected session unless a relevant authorized change requires otherwise. No paid API fallback, other-product credentials, raw auth/callback data or broad logcat collection. See docs/gallery-auth-validation.md for history, but its old storage/build statements are superseded here.

## Feedback inventory: intended source changes versus acceptance

`artifacts/active-feedback-queue.json` retains the detailed requests, but contains stale/overstated completion labels. **Use user reports and this handover over those labels.** Reconcile the queue against the installed behavior before claiming completion.

| Feedback | Current status / required follow-up |
| --- | --- |
| Gym first, then Workout, then Assistant | Source changed; installed; user visual review not recorded. |
| Gym name/dropdown instead of Gym/Your gym; details directly below | Source changed; installed; review layout against user feedback. |
| Add new gym in dropdown | **Broken on Gym tab; see priority1.** Earlier bottom-button requirement was superseded by this request. |
| Inventory: no search, plain clickable equipment list, no grey boxes | Source changed; installed; acceptance pending. Catalogue search remains intentionally. |
| Keyboard should leave page scrollable | IME inset consumption/padding and adjustResize added; actual keyboard behavior unverified. Referenced screenshot was not received. |
| Group equipment/photos; compact controls, less spacing | Source changed; installed; not a declaration of visual acceptance. |
| Add equipment:343-entry catalogue, search by name/body area, filters/sort/custom | Implemented. Strong screenshots informed the interaction; no Strong artwork/usage counts copied. Cardio/duration entries are browse-only pending typed logging. |
| Remove catalogue letter tiles | Source changed; installed; visual review pending. |
| Cancel after choosing equipment returns to list | Separate onCancel callback added; source integration/test APK compiled. Device behavior not verified. Save should close, not reopen catalogue. |
| Smaller Add equipment fields, no boxes, no reminder hint | Underline-style compact fields and removed supporting prose are installed. Native visual review still matters. |
| Whole numeric value selected on tap | Explicit original HANDOFF.md:83. Revised NumericSetCell passed isolated phone tests for initial and repeated tap. |
| Reduce workout row size to Strong-like density |48dp rows, smaller visual cells; removal moved into row-number menu. Installed; subjective density review remains open. |
| Checkbox hard to use | User clarified the main cause was save lockout, not hit target. Local saves/readiness corrected; do not keep enlarging the checkbox as the save fix. |
| Unique five-second rest cue | Packaged0.92s three-tone WAV and channelv2 installed. New actual audio/background/idle acceptance is not established by builds. |
| Clear rest on next set/add set/next exercise | Source implemented; core tests passed; exact current UI interactions still need targeted user/device review. |
| Hide normal save success in production, show errors | Source uses debug-only success text; release behavior not executed on phone. |
| Compact active header, Finish higher, remove Workout time words | Installed one-row header. Elapsed semantics retained for accessibility; visual review pending. |
| Working available-time chooser; remove extra headings | Installed, presets/custom/private preference; isolated chooser tests passed. No AI planning is implied. |
| Settings only user controls; Help documentation; no test buttons | Help dialog and compact controls added; visible notification/sign-in diagnostics removed; installed, not device-flow verified. |
| Report-folder meaning/actionability | Changed to Desktop/web report copies with clickable folder chooser. It is a shared folder, not a URL. Explanations in Help. |
| Recents icon generic | **Still failing per Pete; see priority2.** Launcher icon exists; this does not close Recents feedback. |
| Remove Cycling from visible naming | Gym Companion app label/new auth hint. Package identity unchanged. Existing provider registration can retain its earlier name; no forced re-registration. |
| Photo proposal name unnecessarily clickable | Name made plain text; explicit Show in photo button selects/highlights region. User review pending. |
| AI equipment absent from catalogue | Existing custom confirmation does not require catalogue membership. Preserve physical-machine identities/history and explicit confirmation. |
| Direct camera photos on gym floor, multiple machines | **Not implemented.** Gallery multi-photo/multi-candidate analysis exists and had historical live proof; camera capture and current-storage media validation remain next feature work after regressions. |

## Original requirements and visual references

Original package: `Cycling_Gym_Companion/HANDOFF.md`, REQUIREMENTS.md, requirements-baseline.json, screen-specifications.json, acceptance-scenarios.json. Read relevant sections, not just status claims. Original inventory104 requirements/26 scenarios is historical baseline, not all implemented.

Original six PNGs: `Cycling_Gym_Companion/design/01-workout-home.png`,02-active-workout.png,03-gym-inventory.png,04-add-gym.png,06-find-machine.png,07-assistant.png. The latest compact active-workout reference is the original proportion authority. Pete also supplied four Strong screenshots in this chat: alphabetical list/body-area subtitles; body/category filter chips; search with keyboard; dense long list. Local copies of those specific Strong attachments were not saved. Request reattachment in the new session if visual comparison needs them; do not claim to have newly inspected unavailable images.

`docs/design-proposals/material-compact-v1.png` is an AI-generated proposal only, with its prompt nearby. Later compact code was implemented; the image itself is not an implemented screenshot or a pixel-perfect acceptance target. The app already uses Material3. Do not interpret a generated mockup as proof of behavior.

Other gaps: AI workout planning/conversation, typed cardio/duration logging, actual floor-camera proof, further photo interruption cases and native deep-idle/reboot timing proof remain incomplete. No battery exemption/alarm-clock behavior was silently authorized.

## Working efficiently and safely

- Current level: Medium. Routine UI fixes/notes can remain Medium; recommend High for genuinely difficult state/persistence/security work. All switch requests IN ALL CAPS with a reason; await confirmation. Do not claim to change the setting yourself.
- Pete asked for token awareness and prefers doing phone steps himself when that avoids costly automated tapping. The prior3%-remaining/two-hour report is historical; do not assume current allowance/reset time.
- Every stop must explain why, what comes next and any required user action. New feedback adds to the work list rather than cancelling active work; explicit stop DOES stop it.
- Phone is under Pete's control. Coordinate each future exclusive window, announce takeover/release IN ALL CAPS. Explicitly launching Gym Companion is allowed for an authorized task; guard every automated tap to prevent another-app taps. Ask for unlock only if needed. Old helper assumes UID10382; verify it if installation identity changes.
- Phone serial last verified `R3CWC0KLVYN`; ADB `.tooling/android-sdk/platform-tools/adb.exe`. Do not run old artifacts/*.cjs scripts blindly: some reset/archive training data, force-stop, tap coordinates or install earlier builds. Review before reuse.
- Local tooling: portable JDK21, SDK36, Gradle8.13 under .tooling. PowerShell startup can be slow and emit InitializeDefaultDrives warnings. CMD+Node is reliable for small file tasks. Elevated CMD mangles inline node -e quoting; use saved .cjs files for elevated operations.
- Build: `scripts/build-android.ps1 -Tasks ':core:test',':app:assembleDebug',':app:assembleDebugAndroidTest',':app:lintDebug' -Offline` from PowerShell; redirect log to artifacts. Run only checks relevant to changes. Latest source/app APK match the installed UI build; no post-complaint code changes were made.
- Repository began mostly untracked with no remote; inspect git status before assuming a usable tracked baseline. Do not reset/clean or replay old patches over current source.

## Suggested new-session prompt

> Continue Gym Companion in C:\Data\Applications\Gym. After the required startup guidance reads, read NEXT_SESSION_HANDOVER.md and PROJECT_STATUS.md. The previous session was stopped after feedback was overclaimed. First fix/verify the missing Add new gym item on the Gym dropdown and the still-generic Recents icon. Reconcile all feedback against actual behavior; distinguish built from device-tested and accepted. Use Medium initially, conserve tokens, and coordinate any phone control. Phone-local saves/report copies and protected production data for pump are current requirements; read DATA_PRESERVATION_POLICY.json, verify backup before data-risk work, and do not revert to older shared-folder authority.
