> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Project status

Latest release — 29 November 2026: Pete explicitly requested a completed APK. 0.7.5-workout-usability/code 16 is built, signed/manifest verified and delivered through the established Drive link with sharing preserved. SHA256 e532e735a9e63a4194e4890ad6f396766b15a2de314a8b9d2974d63c1d201930; 11602854 bytes. Build/app/native-test compilation and lint passed (0 errors/32 warnings); prior 166 core checks remain passing (task up to date). All pending photo/gallery/picker/notes/Ask-AI/inline-error/Finish-spacing source changes are now packaged. NOT installed or device/visually tested by the agent; phone remains released and Pump data untouched. Last independently tested install remains 0.7.2; Pete later showed App info for 0.7.3. Drive filename/size/sharing readback verified; raw-download checksum verification was unavailable. This supersedes older latest-release/unpackaged/stop statements below. Evidence: artifacts/apk-075-release-2026-11-29.json. Next: download/review; coordinate and verify a fresh backup before agent installation/device-risk work. No automatic further APK builds.

Latest checkpoint — 29 November 2026: Pete confirmed Medium and explicitly resumed. Finish-dialog spacing is now implemented: bounded scrolling equipment list and a compact three-action group, with unchanged Finish semantics/tags. App/native test compilation and lint pass (0 errors/32 warnings); device/visual acceptance remains pending. No APK or phone/data changes. All preceding source additions remain undelivered; latest delivered APK stays 0.7.4/code15. The graceful-stop/no-resume and pending-spacing statements below are historical and superseded. Details: docs/finish-dialog-spacing-2026-11-29.md. Next is an explicitly requested APK or coordinated device/photo acceptance; no automatic build or phone access.

Latest checkpoint — 29 November 2026, graceful stop at Pete’s request. The requested Medium switch did not occur; no model change is claimed. Development is stopped until Pete explicitly resumes. New source work is complete: full Add exercise search/body/category/gym-availability filters, selected-exercise setup display and persistent equipment reminders, Ask AI during a workout, and field-local set errors. Latest checks: 166 core tests, app/native test compilation and lint pass (0 errors/32 warnings); 10 report-reader tests passed at the picker/notes checkpoint. New native tests were compiled, not executed. No APK/phone/production changes. Latest delivered APK is still 0.7.4/code 15; these additions and the preceding photo breadth/gallery-cap/compact-review changes are NOT packaged. Finish-dialog spacing is pending and UNIMPLEMENTED. On explicit resume, start on Medium and fix its stretched/clipped three-action layout first, preserving Finish semantics. No automatic resume or APK build/upload. Detailed authoritative checkpoint: docs/session-stop-2026-11-29.md. This paragraph supersedes older current-source and next-action statements below.

Latest source update — 29 November 2026: compacted photo review per Pete’s screenshot feedback. Removed repeated guidance/completed-status text, tightened spacing, grouped shorter action links, and reduced the preview while retaining enlargement and 48 dp link targets. App/native test compilation and lint pass (0 errors/32 warnings); native/device/visual acceptance pending. NOT in delivered 0.7.4. Next requested APK must include this, gallery-cap removal and broader exercise discovery with a new version/code. Evidence: docs/compact-photo-review-2026-11-29.md and artifacts/compact-photo-review-validation-2026-11-29.json.

Latest source update — 29 November 2026: removed the five-photo gallery cap from both picker and importer, and updated the dialog text. Selection uses the picker’s supported limit; every returned photo is imported sequentially. App/test compilation and lint passed (0 errors/32 warnings); new 12-photo/late-failure regression compiled but not device-executed. No APK/phone/production changes; delivered 0.7.4 still has the old cap. Next requested APK must include this AND the pending discovery-breadth amendment, with a new version/code. Retention discussion remains separate; existing Pump photos are preserved. Evidence: docs/gallery-batch-limit-2026-11-29.md and artifacts/gallery-batch-validation-2026-11-29.json.

Latest source amendment (25 November): Pete clarified the issue is exercise-list breadth, not machine grouping or checkbox placement. Compared separate chat (16 main exercises plus a triceps variation) with the app’s upper-body-focused result. Updated photo discovery prompt for systematic upper/lower/core coverage and conditional accessory requirements. 149 core tests and app compilation pass; no live inference/device test. NOT built into delivered 0.7.4. Next explicitly requested APK must increment version/code, then use a fresh analysis. Existing proposals/data remain unchanged. Evidence: docs/photo-capability-breadth-2026-11-25.md and artifacts/photo-breadth-validation-2026-11-25.json.

Current release (25 November): Pete explicitly requested a fresh APK after the Settings change. 0.7.4-photo-capabilities/code 15 is built, signed/verified and delivered through the existing Drive link. It includes the Settings version label and all editor/photo/matching changes. SHA256 d0584ef38fdc0ced372e0d9ffb9667658431ce2b6e781e7c797523447534a45c; 11,894,466 bytes; build/lint passed (0 errors/32 warnings). NOT verified installed/device-tested/accepted; last verified phone install remains 0.7.2/code 13. Evidence: artifacts/apk-074-release-2026-11-25.json. Earlier un-packaged/old-download statements below are historical and superseded by this release.

Latest follow-up (25 November): Settings now shows the installed package version name/build number, read from Android metadata. compileDebugKotlin passed; no APK was built for this label change. Correction: the earlier APK build continued after the Stop report and completed locally (SHA256 adc8edf8a4267930dd2087e91008f66a4b12721722cf6ad385d673c5049a2c0c); it was NOT uploaded/installed and predates this version-label change. Earlier statements that the old draft remained unchanged are superseded. Evidence: artifacts/settings-version-validation-2026-11-25.json. A fresh APK including this label requires an explicit build request.

Updated 25 November 2026, Asia/Bangkok. Current consolidated handoff: [NEXT_SESSION_HANDOVER.md](NEXT_SESSION_HANDOVER.md). Prior status preserved in docs/archive; old not-installed/empty-dataset/icon-open statements there are historical.

## Current checkpoint

| Scope | Current evidence |
| --- | --- |
| Last verified phone install | 0.7.2-request-history/code 13, SHA256 7e403fce81f274401be0f63014844e89eb5622644a3a3c28d03de2da0d0489a0 |
| Latest delivered APK | 0.7.4-photo-capabilities/code 15, SHA256 d0584ef38fdc0ced372e0d9ffb9667658431ce2b6e781e7c797523447534a45c; NOT verified installed/device-tested/user-accepted |
| Current local source | 0.7.4-photo-capabilities/code 15; editor retention, multifunction review/reanalysis and cross-photo visual suggestions implemented; built and delivered as 0.7.4; NOT device-tested. |
| Current versioned APK | artifacts/Gym-Companion-0.7.4-2026-11-25.apk; includes Settings version label and current source; not installed by the agent. |
| Phone | RELEASED; no subsequent ADB/control assumed; coordinate next window |
| Account | ChatGPT connected at handback; credentials untouched |
| Production | Populated Pump at Chiang Mai, south side; stable ID 63db85ef-79e2-459a-b548-c9483818e59f; 23 equipment and 23 photos preserved |
| Backup | artifacts/production-backup-2026-11-25-1795579445391, training + all 23 originals independently verified |

Old empty Pump and synthetic cable validation gym are archived. Historical sample flags do not permit deletion of production data. No active draft/rest at last handback. Last total counts: 3 gyms, 24 equipment, 23 photos, 4 routines, 0 completed sessions; do not assume these remain current after user activity. Earlier wipe permission superseded. Read DATA_PRESERVATION_POLICY.json.

## Current local source work

Assistant editor retention, multifunction exercise choices/setup notes and non-destructive photo reanalysis are implemented locally. Cross-photo analysis now compares up to 36 labeled same-gym views, suggests possible matches, and requires two-photo review plus explicit linking. Earlier pending proposals can resolve to one identity after confirmation; stale references fall back to manual review. Compact rack/repeated-unit grouping remains a model prompt rule. 149 core tests and 9 independent report-reader tests pass. Seven new native regressions across these phases compile but were not executed. Current app/test compilation and lint pass (0 errors/32 warnings), using checks without APK packaging. No phone access, production mutation, live photo inference or upload occurred. See [cross-photo source/evidence](docs/cross-photo-matching-2026-11-25.md) and the earlier [editor/capability record](docs/photo-capabilities-and-editor-2026-11-25.md).

**Superseding APK rule:** Pete said “Don’t build APK unless I ask.” No further APK builds or uploads without request; ordinary source work and checks without APK packaging may continue. Drive is now 0.7.4 at Pete’s explicit request; last verified installed remains 0.7.2.

## Implemented and verified scope

Installed 0.7.2 supports explicit named exercises on the same physical machine with separate targets/history; one live synthetic AI request produced three distinct 2×10 movements through preview/apply/cold reopen. Clear conversation two-press workflow and 24-hour request history recall/restart worked live. Selected numbered yellow photo outline/title verified on synthetic native image; real-gym import defaults Sample/test OFF. 28 distinct native regressions passed within documented fixture scope. 136 core checks and prior 21 Node checks passed at their respective checkpoints. Most subjective normal-use acceptance remains open.

Previous delivered 0.7.3 changed only version and photo-analysis prompt: visibly identical machines in one photo should produce one representative proposal/box, not one per unit. Different functions/models stay separate. App build/lint passed (0 errors/30 warnings), signing matches installed app; core tests not rerun for this prompt-only change. Model compliance not live-tested; saved inventory unchanged. Drive APK metadata and unchanged sharing verified. Download: https://drive.google.com/file/d/1zw5vaAhS2qraUZdy-DejRzx7S51O747e/view?usp=drivesdk

Phone-local atomic saves remain authoritative; shared report copies are one-way and independent of input/save latency. Icon correction in Samsung One Hand Operation+ was explicitly accepted by Pete; Gym-tab Add new gym is fixed/device-tested. Do not reopen resolved issues solely from archived notes.

## Remaining work — original numbering retained

1. Camera: ON HOLD.
2. AI creation: broader real-gym suitability and multifunction recognition/acceptance remain; discovery/review is implemented locally. Existing-workout AI editing Phase 2.
3. Cardio/duration logging: FUTURE PHASE.
4. Photos: multifunction discovery/review, non-destructive reanalysis and bounded cross-photo visual suggestions/comparison/linking implemented locally; compact free-weight grouping prompted. Real recognition/visual acceptance, overlap/occlusion/repeated-machine tests and actual-media interruption/report cases remain. No exhaustive recognition guarantee.
5. Finish reporting: synthetic end-to-end verified; additional real-media cases remain.
6. Rest/reminders: deep idle/reboot/DND/audio/default interval/notification placement/tap-to-return acceptance.
7. Usability: Assistant editor tab retention implemented locally; UI regression compiled, not device-executed. Broader normal-use acceptance remains. Preserve manual edit/Finish/prefill behavior.
8. UI/release: longer keyboard/gestures/release execution/visual acceptance. Icon resolved.
9. Audit: critical paths reviewed, not complete system acceptance.

## Next action

The cross-photo High phase and subsequent Medium record updates are complete. Next is real-photo/model/device validation of item 4, plus actual-media/report cases in items 4–5. This needs Pete’s feedback or a newly coordinated phone window; fresh backup is required before any data-risk work. Current source is included in the delivered 0.7.4 APK. Do not build or upload an APK unless Pete asks. Source follow-ups may proceed independently when concrete defects/requirements arise. No work continues in the background at this completed local checkpoint.

Detailed evidence: docs/production-device-validation-2026-11-25.md, artifacts/production-072-final-validation.json, docs/photo-identical-machine-grouping-2026-11-25.md, artifacts/photo-grouping-validation-2026-11-25.json. Detailed feedback retained in artifacts/active-feedback-queue.json; numbered work in artifacts/outstanding-work-2026-11-23.json. Read the handoff for tooling, safety, source map and exact verification limits.
