> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Local system review and AI planning — 23 November 2026

High confirmed by Pete. This work uses local source and synthetic tests only. Pete is testing the phone: **no ADB, phone inspection, installation, account operation or live AI inference was performed in this pass**.

## Work list retained

1. Camera capture: on hold at Pete's request because suitable equipment is unavailable.
2. AI planning/conversation: local implementation added; live account/device validation remains pending.
3. Cardio/duration logging: future phase at Pete's request. Known unsupported catalogue movements are excluded from strength proposals.
4. Photos: existing original/review evidence remains; additional real-media import, interruption and report-copy tests await an appropriate phone window/photos.
5. Reporting: source and independent desktop recovery tests reviewed; a subsequent real Finish-triggered automatic report still needs device proof.
6. Rest: domain and Android service reviewed; actual sound, background, deep-idle and reboot behavior still require phone tests.
7. Usability: Pete is reviewing the installed UI; acceptance is not inferred from source/build/tests.
8. UI/release: debug/release builds and lint checked locally; long-content keyboard overflow and native gestures remain device checks.
9. System review: critical data, identity, AI, reporting, media and timer paths reviewed below. This is not a claim that all original requirements are complete or every possible failure is excluded.

## AI behavior added

- Prepare with AI and the Assistant tab send structured, text-only requests through the existing connected ChatGPT integration. No API-key fallback or new authentication route was introduced.
- Context includes only the selected gym, confirmed equipment, relevant exercise mappings, saved routines, up to eight recent completed-workout result groups, available minutes and daily notes. It excludes other gyms, original photos, pending candidates and unchecked planned results. Oversized context is rejected visibly rather than silently sending all history.
- A bounded six-turn conversation supports questions and proposal revisions. It is not durable memory and is cleared on gym/data changes. Each request includes the actual UTC request time.
- Responses have a strict schema. Host validation rejects unknown/foreign/unsupported equipment, duplicate machines, invalid set/repetition targets, excessive volume and estimates above the chosen available time. No time limit still has bounded volume.
- Model output cannot supply loads, convert units, create equipment, mark sets completed, overwrite an existing routine, or bypass approval. Exact-machine, same-unit completed history is the only automatic load source; unknown loads remain blank.
- Use for today creates a session-only backing routine so finished-session references remain valid without adding a reusable routine to the UI/report count. Save as new routine and start creates a reusable routine only after that explicit choice. Existing routine definitions/history are preserved. Explicit later permanent membership changes promote the whole today-only plan before editing it.
- Applying a proposal rechecks its captured context. Changes to gym, equipment/units, routines, completed history, daily notes or available time invalidate it. Late/cancelled responses cannot populate a different gym's review.
- Failure, cancellation or account limits preserve local training and expose a message. No inference is automatically retried. Existing connected-session credentials were neither read from disk nor changed by this work.

Remaining AI scope: live subscription/model eligibility for the new text request, device UI/keyboard flow, and user acceptance are unproven. General conversation/revised new workout proposals are supported locally; AI edits to existing saved routines and AI library-expansion actions are not implemented by this patch. Dictation uses the phone keyboard rather than an app-specific recorder.

## Review findings and evidence boundaries

| Area | Review result | Evidence boundary |
| --- | --- | --- |
| Phone saves | Private AtomicFile and verified readback remain authoritative; bounded newest-state writer retained | Existing local-save tests rerun; current normal-use latency remains for Pete's review |
| Reports | Separate worker, draft/rest stripped, originals hashed, recovery markers retained; manual/report failures do not make phone input read-only | Desktop synthetic missing/corrupt media, interruption, ancestry/conflict tests run; real automatic Finish path not exercised |
| Identities/history | Exact machine/unit history retained; proposal changes produce unchecked session rows | New planning domain tests plus existing domain suite |
| Today-only plan | Permanent edit could otherwise drop other plan members; corrected by promoting all current membership first | Regression covers Add/Remove permanent choices |
| Desktop routine count | New session-only backing records must not inflate reusable-routine count; reader corrected | Independent reader regression added |
| Media | Existing source checksums, original retention and normalized-region links retained | Existing photo-domain/publication tests; no new physical photos or live analysis |
| Timers | Stored elapsed deadline, source reconciliation, one-time warning state and interruption recovery reviewed | JVM tests do not establish audible 00:05 delivery under Android scheduling, idle/reboot or notification policy |
| AI trust boundary | Strict structured proposal, same-gym IDs, bounded input/output, context revalidation and explicit application | Local tests and compiled request test; no real account/network request |
| Release UI | Success text is conditioned on debuggable flag; visible failures remain | Release compilation/lint is not execution or user acceptance |

## Validation and next checkpoint

The validation record is `artifacts/system-review-planning-validation.json`; logs are `artifacts/system-review-planning-build.log` and `artifacts/system-review-desktop-tests.log`. The first exploratory build log is retained separately. The final validation reruns against the settled source, rather than treating files edited during a build as validated.

Installed phone build remains `831d8433b0bcfbdd4eccbd9cea20534a103808f1158b5be71c89afcd961015a5`. Locally built APKs must not be called installed/device-tested. The earlier 15 device UI tests apply to that installed build, not the new assistant.

Next: once Pete finishes testing and agrees to another phone window, install the new debug build and validate text planning, revision, cancellation, stale-context rejection and both approval choices with synthetic training data. Then validate real subsequent Finish/report publication and rest/audio/background behavior. Camera remains on hold and cardio remains future phase.

Final local result: **100 JVM tests and 17 desktop/report tests passed**. Debug/test/unsigned-release assembly passed. Debug lint: 0 errors/27 warnings; release lint: 0 errors/25 warnings. New local APK SHA256: `21537e90389741119bb5e9f3ee3cfe5cd45a78ac90d3eefaed4e15ce135385a1`. No installation/device test/live inference was performed.

Later user report: Recents app-list overlay still shows a generic Android icon. Queued as reopened; Pete explicitly requested no fix now. Do not confuse this with the individual task-card icon previously inspected.

## Subsequent device validation

The later authorized phone window completed the live planning, approval/revision, cancellation/stale-message, startup-model-loading, automatic Finish/desktop delivery and short native rest/process-recovery checks. Two planning-controller/UI issues were corrected. Read docs/planning-device-validation-2026-11-23.md and PROJECT_STATUS.md for the final installed build and precise limits; earlier not-installed/no-device statements above describe the local phase only. Recents app-list icon remains deferred. Medium was confirmed after this validation phase.
