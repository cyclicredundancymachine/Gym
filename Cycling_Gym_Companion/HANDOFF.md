# Cycling Gym Companion: Codex implementation handover

Baseline: 22 November 2026, Asia/Bangkok. Working project name only; final branding is undecided.

Purpose: build Pete’s Android gym companion for cycling-supporting training, using gym-specific equipment memory, room-photo analysis, flexible set logging and an in-app AI assistant.

## 1. Start here and source precedence

Read the requirements workbook and this handover before selecting a framework or writing UI. New explicit instructions from Pete override this baseline. Within this baseline, explicit current requirements override older mockups. Keep proposals and open questions distinct from approved behavior.

Requirements workbook: https://docs.google.com/spreadsheets/d/1WHjo7UXMf9qPnoMmoNF6XA79uApU3NC8PGX5T74qXiM/edit

Project folder: https://drive.google.com/drive/folders/1kNnhSB1xNb8wPrSDpX8-dHb3awDCkqpE

The workbook has 104 requirements and 26 acceptance scenarios. Use its stable IDs in implementation notes and tests. The package includes a point-in-time JSON snapshot and a readable requirement catalog. Re-read the live workbook if it is accessible and could have changed; do not silently treat a stale snapshot as newer authority.

Current progress: only requirements and static generated visual concepts exist. No project repository has been created or selected, no fork/build/APK has been verified, no real equipment-identification pipeline has been tested, and no AI authorization has been completed. Do not describe any mockup behavior as implemented.

The immediate task is engineering discovery followed by a working Android vertical slice, not more generated screenshots. Do not show new GUI pictures unless Pete asks.

## 2. Product scope and non-goals

Single user: Pete. Android first, targeting his Galaxy S24 Ultra. Maryellen’s iPhone and multi-user support are outside the initial release.

Focus: gym training supporting bicycling. Include strength machines, free weights, bodyweight work, gym mobility and stationary cardio. Stationary bikes, ellipticals and treadmills are equipment inventory items, not outdoor ride tracking.

No Strong import is needed. Strong supplied the familiar workflow: scrollable exercise list, editable set rows, previous results, completion checkbox and automatic rest. Do not copy proprietary artwork, exercise media or brand assets.

Instructional exercise videos/tutorials are unnecessary. Equipment-location photographs are essential and must not be removed on the assumption that all images are optional.

Measurements and progress charts are phase 2. Outdoor bicycle recording, a Windows app, iPhone support and concurrent multi-device editing are future possibilities.

History data capture and retention are phase 1. Pete deferred discussion of the history SCREEN, not saving history, exact-machine recall or the AI’s use of completed results.

## 3. Critical domain distinctions

Separate the exercise definition, a physical machine, a saved routine and a workout session. They must not share one mutable object or one history key.

Exercise: a movement such as chest press. Equipment: one particular physical machine at one particular gym. A gym may contain two chest presses; each requires its own identity, notes, photos, unit system and results.

Resistance can be pounds, kilograms or numbered levels. Level 4 at Hotel A is not 4 lb, is not equivalent to level 4 at Hotel B, and is not a valid total-lifted-weight input. Do not transfer a machine’s working weight to barbell lunges or another movement.

Saved routine: reusable membership/targets. Session: today’s planned copy and actual completed results. Session changes affect the routine only when the user explicitly chooses Update saved routine.

Gym archive: hide venue and its equipment from active choices/recommendations while keeping their stable identities and all historical workout context. Archive is not a cascading delete. Restoration must reconnect existing equipment/history rather than manufacture duplicate machines.

## 4. End-to-end workflows

New gym: select Add new gym from the gym selector. Enter name and location/address, optional notes and optional equipment photos. Save is possible without photos. New gym becomes current. The most recently selected/used active gym is the next default.

First equipment capture: take several room/area photos or choose existing ones. Label each batch by floor/area using text or voice. Analyze multiple machines per photo and propose equipment identities and supported exercises. The user reviews/corrects and confirms clear items.

Uncertainty: highlight the unclear region, explain exactly what is missing and request another angle, label/nameplate or description. Allow text, voice, additional photos, candidate selection or manual correction. Resolve later keeps a pending item while confirmed items are added immediately. Never use pending equipment in recommendations.

Return visit: choose the saved gym. Inventory, floor/area notes, source photos, machine reminders and last actual completed results for that exact machine are available, with absolute date and elapsed days.

Prepare a workout: choose available time or No time limit, optionally report soreness/fatigue/limitations, then Prepare with AI. AI proposes a bounded daily list using confirmed equipment and recent completed training. Pete reviews it before application.

Perform: open the scrollable list, use any exercise in any order, edit values, check completed sets, use rest countdown, add/replace/remove as needed and Finish. An occupied machine is not a navigation barrier; move to another listed exercise.

Find machine: tap the location/photo link within an exercise. Show the original room photo with the correct equipment highlighted and a close-up crop option. Preserve original context and return to the existing session without losing input.

Archive: venue and equipment leave active lists; past completed sessions retain gym/machine names, units, dates, values and notes. Archived venues remain restorable separately.

## 5. Workout and saved-routine semantics

Any number of named saved routines is allowed. Names are user-editable. Do not hard-code two routines or a fixed front/back split.

Selecting a saved routine opens the main editable exercise list directly. A separate routine-editor screen was explicitly removed. Manage exercises through each exercise’s overflow menu and Add exercise. Rename through workout title/menu.

Add/remove actions must make scope clear: This workout only or Update saved routine. A temporary removal affects only today. Permanent removal alters routine membership, not library availability or previous completed results. Addition follows the same scope rule.

An unchecked set is not a performed set. At Finish, save completed sets only. An exercise with some checked rows saves those rows, without logging unchecked rows as zero or completed work.

Skipping an exercise never removes it from the routine, never changes its last-performed date and never erases the older actual result. On reuse, the full routine remains available, including previously skipped exercises.

Preserve sufficient planned-session context to distinguish skipped work from absent routine membership, while keeping completed results separate. This is a data-model proposal to implement the approved behavior, not permission to count skipped rows as training.

Proposed recovery behavior: save current draft inputs locally during a session and restore them after interruption. Keep draft values distinct from checked completed results. Decide explicitly what happens when finishing an entirely unchecked session.

## 6. Set input and timer behavior

Show previous weights/levels and reps for the exact physical machine next to editable current values. Support appropriate numeric values, including decimal weights. Tapping a weight/level/reps field selects the entire old value and opens numeric input, so typing replaces it without backspacing.

No plus/minus controls are needed for weights or repetitions. Add/remove set controls remain available. Cardio requires type-appropriate fields, not forced reps/weight; exact field definitions are still open.

Label the top session duration Workout time. Its sample 12:15 means elapsed workout time and is separate from the rest countdown.

Checking a completed set automatically starts rest. Default is 60 seconds between sets and 120 seconds after the final planned set of an exercise, regardless of which exercise is chosen next.

Provide plus/minus adjustment of rest durations, including while running. Pause/resume and skip must work without completing another set. The 15-second increment shown in pictures is illustrative; the user has not fixed the adjustment step.

Display the active countdown immediately below the completed set and in an ongoing Android notification. Timers and warning sound must work with the screen off or another app open.

Sound an audible warning when the remaining time reaches 5 seconds, for both between-set and between-exercise rest. This requirement is specifically at 00:05; a sound only at zero does not satisfy it.

Use a native Android timing/notification mechanism with a stored target time, not just a foreground UI interval. Native permission choices, OS restrictions and failure behavior must be tested on the phone.

Resolve edge cases explicitly: completing another set with a running rest, unchecking a set, adding a final set, skipping a final set, shortening past the warning threshold, pause/resume at 5 seconds, and avoiding repeated warnings. These remain implementation decisions, not already approved rules.

Suggested implementation invariant: one active rest timer per session, keyed to its source completed set with a deduplicated warning event. Treat this as a proposal; verify the behavior with Pete if a consequential interaction remains ambiguous.

## 7. AI planning and approval contract

AI receives selected-gym context. Display gym name at the top of the assistant. It does not independently know physical presence; gym selection is manual and defaults to the most recent active venue.

Create workouts around actual attendance. Pete cannot commit to fixed days per week. Preserve continuity in an underlying program while adapting the current day to time, training history, equipment and user condition.

Elapsed time since an exercise is only one signal. Consider recent completed sets/load, overlapping muscles/movements, reported soreness/fatigue and training purpose. Avoid presenting an inferred recovery score as a physiological measurement.

Suggest alternatives by movement and training purpose, not solely broad muscle label. Explain a substitution briefly and let Pete accept/reject it. Different equipment can support similar work, but balance/stability and loading demands may differ.

No time limit means a sensible finite session. A shorter duration should prioritize useful work rather than force the same workload into an unrealistic time estimate. Do not prescribe arbitrary extra exercises just because time is available.

Use approved structured actions such as propose_daily_workout, propose_library_exercise, propose_equipment_matches and propose_routine_edit. These names are illustrative API design proposals. Model output must be validated against the actual schema, selected gym, known IDs, confirmed equipment and allowed scope before application.

Assistant text must not directly mutate durable records. Display the proposed change and require user approval. Use for today applies only to the session. An explicit permanent choice is needed to alter saved routine membership.

Send only relevant training context, notes and images. Avoid transferring all historical photos on each request. The app must manage its own context; a ChatGPT sign-in does not imply access to this chat, saved memory, Drive or the Vault.

If AI fails, hits a limit or cannot interpret a request, state the issue and preserve local session data. Do not silently fabricate equipment, change confirmed units or replace an existing routine.

## 8. Room-photo processing and equipment finding

Store original photos and associations to detected machine regions. A photo can contain many machines; a machine can appear in many photos. Derived crops/highlights must remain linked to the original.

Separate confident identification from uncertain candidates. Do not invent numeric confidence thresholds without validation. Allow clear items to be reviewed together and ambiguous items to remain pending.

Request targeted clarification, for example: Photograph the seat, handles or nameplate of the item behind the leg press. A generic Try again error is not sufficient.

Detect possible duplicates across overlapping photos and ask whether they are the same physical machine. Do not merge solely because two machines look similar.

Floor and front/back usually need user context. Do not hallucinate a floor from an interior photo. Room photos establish visible surroundings, while batch labels supply location.

Production finding views should draw a deterministic circle/outline or crop on the actual saved photo from stored region coordinates. Do not use generative image editing to invent a replacement gym scene. Generated gym scenes in the design references are illustrative only.

Record normalized region coordinates, image dimensions/orientation and source IDs; account for EXIF rotation before matching/cropping. This is an engineering proposal to preserve accurate highlights across screen sizes.

Do not claim complete gym coverage. The inventory means equipment recorded so far; it can grow over future visits.

## 9. Screen specifications and visual authority

Global direction: clean modern dark graphite surfaces, restrained electric-blue actions, readable type and generous touch areas. Bottom tabs are Workout, Gym and Assistant. Use responsive native/app layout, not a screenshot stretched into a view.

Target proportions: Galaxy S24 Ultra portrait 1440 by 3120, or 19.5:9 height-to-width. Pixel density/text scale change usable logical dimensions. Test actual device or faithful emulator, normal and larger accessibility text. Earlier home references may have outdated aspect ratio; the current active-workout reference establishes corrected proportions.

Workout home: current gym selector and last visit; duration with No time limit; optional daily condition; Prepare with AI; scrollable renamable unlimited saved routines and Add routine. Time/condition fields were removed earlier but explicitly restored when adaptive planning was accepted.

Active workout: gym, labeled elapsed time, Finish, routine title/menu, scrollable exercise sections. Under each exercise name use one compact metadata row combining machine ID/unit, tappable location/photo and last-used date plus elapsed days. Do not restore separate duplicate location and Find machine controls.

Compact row example: 02 / kg, photo link 2F rear windows, 20 Nov / 2d ago. Abbreviations are presentation only. Preserve full values for details/accessibility. If large text cannot fit, prefer an accessible responsive fallback over tiny type.

Gym inventory: all recorded active-gym equipment, not just AI-selected items. Include general notes, camera/photo import, history entry, search, strength/cardio filters and pending clarification. Gym selector includes Add new gym. Archive/restore behavior is approved but its screen has not been designed.

Add new gym: name, location/address, optional gym notes, optional take/choose photos and batch area label. Photo-free saving is allowed. Use current location shown in the draft is a proposed optional convenience, not automatic gym selection.

Review equipment: source photo with numbered regions, proposed identities/exercises, batch confirmation, edit, specific clarification and Resolve later. Clear equipment can be added while an unclear item stays pending.

Find machine: highlighted original photo, surroundings/close-up switch, floor/area, freeform notes, exact-machine previous results and Back to workout. No exercise tutorial or structured seat/backrest fields are required.

Assistant: selected gym visible, typed/dictated/photo conversation, proposed workout, Request changes and Use for today. Approval is explicit; no saved-routine overwrite by default.

History: screen review deferred. Do not implement a substantial new history UI based on an unapproved draft. Preserve storage/query capability needed for the approved features and leave an extensible route.

Dates: show absolute date plus elapsed days in gym/routine/machine last-use displays. Today/Yesterday are acceptable near-term labels. Skipping must not advance last-used dates. Use the user’s local date boundaries, not an unlabelled server clock.

Demo gym names, machine numbers, set counts, timestamps, loads and suggested exercise lists are sample data. They do not establish Pete’s current program or equipment.

## 10. Proposed record model and invariants

Use stable IDs for Profile/settings, Gym, Equipment, Exercise, EquipmentExercise mapping, PhotoAsset, MachinePhotoRegion, PendingIdentification, SavedRoutine, Session, SessionExercise, CompletedEntry, ActiveTimer and AIProposal. The workbook’s Data model tab records proposed fields and relationships.

Equipment is scoped to a gym and has its own load scale and state. SessionExercise references exercise and exact equipment separately. CompletedEntry stores type-appropriate values and units with completion time.

Preserve enough historical context through snapshots or retained referenced records to interpret old results after rename/archive/unit changes. Do not cascade-delete equipment that historical rows need.

SavedRoutine and Session snapshots must be independently editable. A temporary today-only change cannot mutate a shared routine object by reference.

Keep completed records distinguishable from draft entries and skipped plans. Aggregate muscle/movement training across exercises for AI context while retaining strict machine identity for previous load recall.

Use schemaVersion, UUID-like stable IDs, timestamps/timezone context, relative media paths and documented migrations. Exact file layout is still a proposed architecture, not a user-selected serialization standard.

Write unit tests for these domain boundaries before UI polishing. Test record migrations and archive/restore against stable IDs rather than just display names.

## 11. Local working folder and Syncthing

Pete explicitly wants the selected Android folder to contain all durable working data and photos, not merely exports from a private-only database. Existing Syncthing mirrors it to other devices. The future Windows app/view must be able to read a documented format.

Direct Google Drive integration is not an initial runtime requirement. Drive currently holds project documentation. Syncthing syncs device folders; any additional cloud backup is separate.

Proposed layout: manifest/schema metadata, gyms and equipment records, exercise catalog, routine records, session records, pending identifications and original photo assets. A private query cache may be rebuildable, but the synchronized folder must be sufficient to reconstruct durable state.

Android is the initial writer. Windows is initially a reader. Do not claim that Syncthing merges simultaneous application changes or that file synchronization alone is a backup strategy.

Do not place an actively open mutable SQLite database in the shared folder and assume copying it is safe. If using SQLite internally, make the folder data authoritative/recoverable and validate the publication protocol.

Use Android’s user-granted folder access and persist permission properly. Test Storage Access Framework and chosen native libraries on the target OS before committing to a design that assumes ordinary POSIX file operations. Provider-backed document trees may not support rename/locking semantics exactly as filesystem paths do.

Design completed-version/commit markers, recoverable writes, checksums where appropriate and schema validation so readers ignore incomplete file batches. Do not advertise atomic folder-wide transactions without testing. Exact strategy remains engineering work.

Handle revoked permission, unavailable folder, missing media and conflict copies visibly. Never switch to a different silent data store and tell Pete synchronization succeeded.

Keep AI API keys, OAuth access/refresh tokens and other credentials in private protected storage outside Syncthing. Do not bundle secrets in manifests, sample data, log captures or release packages.

The actual Android folder and Syncthing mapping have not been supplied. Ask for that setup when dependent work requires it; continue independent implementation meanwhile.

## 12. Repository selection and dependencies

Leading candidate: openGym, https://github.com/DuarteSantos8/openGym . Alternatives examined at documentation level: Flex, https://github.com/brandonp2412/Flex , and LiftLog, https://github.com/LiamMorrow/LiftLog . No candidate was built or validated.

Repository descriptions and previous reads suggested openGym has Android, local state, AI coaching and configurable backups; Flex is Flutter with workout/cardio/timer functionality; LiftLog has Android background-workout infrastructure. Treat these as leads to revalidate at a pinned commit, not guarantees of required behavior.

Perform a bounded comparison against exact-machine data, direct folder ownership, photo-region inventory, native timer warning/notifications, editable in-session routines and AI approval actions. Count custom work rather than selecting by star count.

Check code and asset licenses at the pinned commit. Earlier inspection found openGym code AGPL and separately licensed exercise media. Pete does not need instructional media; do not carry restricted assets simply because they ship upstream. Check all third-party dependencies separately.

Prefer adapting a suitable existing base if it reduces total complexity. If major required behavior conflicts with the base, document that and choose another or a small native implementation. Do not discard the reviewed UX just to match upstream architecture.

Before editing a checkout, read its applicable AGENTS.md and contributor/build instructions. Keep development artifacts under a repository and document origin/commit/license obligations. Do not mix this project into Pete’s unrelated Living Town repository.

## 13. AI authentication and capability validation

Earlier in this conversation separate API billing was described as mandatory, then corrected after discovering a documented ChatGPT-plan sign-in path for eligible open-source/local apps. Neither availability nor suitability for this Android app is verified. Keep this as an early technical spike.

Check current official OpenAI documentation, including https://developers.openai.com/siwc/token-sharing-open-source . Verify eligibility, dynamic client/host registration if applicable, Android callback/security requirements, available models, image inputs, structured response requirements, usage limits, token storage and revocation.

Do not reuse browser session cookies, unsupported token endpoints, another product’s OAuth client or Codex credentials as a shortcut. Use only a supported integration for the actual app.

Do not assume a ChatGPT subscription grants API credits, arbitrary model access, this chat’s history or connected Drive credentials. Avoid claiming plan usage is working until a real authorized request succeeds.

If supported plan sign-in is unavailable/inadequate, report the exact blocker and offer a separate API/provider option with cost implications. Pete agreed to an integrated assistant, but a provider, paid fallback and spending arrangement remain unresolved.

Credential setup belongs in settings/onboarding at the appropriate stage, not as confusing implementation details in the workout flow.

## 14. Recommended build sequence

Milestone A — Feasibility and repository: inspect candidate source at pinned commits; report chosen base and custom gaps. Independently prove Android shared-folder permissions and recoverable save/read, background timer with 5-second sound, and supported AI authentication/image request feasibility. Continue nondependent work if one spike is blocked.

Milestone B — Domain/storage vertical slice: create/select gym, add two physical machines with different units, create routine, instantiate session, log partial sets, finish, reopen and verify exact-machine recall. Prove skip/permanent edit/archive invariants. Use local fixtures, no real credentials or invented user history.

Milestone C — Approved core UI: implement home, workout list and gym inventory with reviewed controls and correct phone proportions. Implement whole-value numeric selection, scope choices for routine edits and compact location/photo metadata row. Do not spend time on deferred charts/history design.

Milestone D — Native timer: automatic 60s/120s defaults, adjust/pause/skip, in-list countdown, notification and screen-off/background sound at5s. Run actual device or emulator tests and document unverified OS cases.

Milestone E — Equipment photos: capture/import batch, area label, multi-item detection, candidate review, clarification, pending exclusion, duplicate reconciliation, original-photo highlight and crop. Use real user photos only when supplied; fixture images must be labelled samples.

Milestone F — AI planner/actions: selected-gym/history context, duration/condition inputs, stable plan adaptation, alternatives, schema-validated proposals, explicit approval and today/permanent scope. Integrate real provider only after supported authentication is validated.

Milestone G — Archive/sync/regression: demonstrate archive/restore without history loss, Syncthing-ready portable data and receiver readback, recovery and permission errors. Complete acceptance evidence and a reproducible Android build/install handoff.

Each milestone should produce a concrete reviewable result and evidence. Do not repeatedly ask for approval of routine reversible implementation choices already covered. Ask only for genuine missing information, paid/provider decisions or material product tradeoffs.

## 15. Test and acceptance priorities

Treat workbook Acceptance AT-01 through AT-26 as the current executable-test checklist, not evidence tests already passed. Link tests to requirement IDs.

Highest priority: isolation of same-exercise/different-machine histories; same-gym duplicate machine identities; skip without routine/history mutation; temporary/permanent addition/removal; gym archive/restore retaining history; uncertain equipment excluded; single photo containing multiple machines; original-image highlight accuracy.

Input/device priority: whole-field replacement, scrolling to any exercise, partial completion saving only checked rows, final-set two-minute default, running rest adjustments and audible 5-second warning under background/screen-off.

Storage priority: independent receiver can parse records/media; no secrets in shared folder; restart and interrupted saves preserve durable completed results; schema versions and missing-folder errors are explicit.

AI priority: selected gym used consistently; no unconfirmed machine recommendations; alternatives retain separate load history; no mutation without confirmation; short/no-limit durations produce coherent bounded proposals.

Report test environment and limitations. A browser mockup does not prove Android foreground services, notifications, camera permissions, folder access or screen-off audio. A green unit suite does not replace target-device checks.

## 16. Open decisions and defaults to avoid inventing

App brand/icon, repository/framework and final source repository location are not settled. openGym is a candidate only.

AI sign-in eligibility, provider/model, optional paid fallback, usage visibility and budget are not settled. Do not hide any incremental subscription/API requirement.

Actual shared folder, persistence commit protocol, media retention and cleanup for archived gyms, migration and conflict handling need engineering validation.

Timer increment, reset, alert at zero/vibration, interruption behavior, DND treatment and final-set edge cases remain open. Only auto-start,60s/120s defaults, adjustability, background notification and sound at5s are firm.

Cardio entry schema and completion controls need definition for bike, elliptical and treadmill. Do not hard-code one machine’s scales across venues.

History screen, archived-gym/settings screens and accessibility adaptations need review. Capturing retained results is not deferred.

Workout fatigue/progression rules should not become an invented medical recovery algorithm. Use transparent planning heuristics, relevant history and user-reported condition, with manual override.

Use the workbook’s Open decisions tab for current questions. Record choices and rationale when resolved, instead of silently overwriting the baseline.

## 17. Design assets and package contents

The package contains HANDOFF.md, START_HERE.md, REQUIREMENTS.md, requirements-baseline.json, screen-specifications.json, acceptance-scenarios.json and design-reference PNGs with an asset manifest. The source of the full catalog is the current live workbook read for this handover.

Six standalone current design references are bundled: home, compact active workout, gym inventory, add gym, find machine and assistant. The equipment-review screen is specified in text; its previously generated image was not available in the current local asset set.

Equipment-review image reference, if accessible through ChatGPT Library: https://chatgpt.com/library?file_id=libfile_67e23b02e4308191b9ad8fe865759ae0&account_id=personal . This is supplemental; required behaviors are fully specified in text.

Only the newest active-workout image is a compactness/proportion authority. Earlier variants are intentionally excluded. Home and other assets may still need responsive reflow; a generated image is not a pixel-perfect layout specification.

Do not generate or show further pictures unless Pete requests them. He reviewed the screens one at a time and approved the current directions with the changes listed above.

## 18. Definition of done and first Codex response

First response: state that you read the handover and requirements, identify the initial repo/permission/AI feasibility checks, and begin authorized independent work. Do not restart a generic requirements interview or ask Pete to repeat agreed choices.

Produce repository source with reproducible build instructions, a documented portable data schema and migration approach, tests linked to requirement IDs, and a working Android build or exact build blocker. Preserve ownership and license notices appropriately.

Show which requirements are implemented, verified, pending or deferred. Record actual test results and outstanding decisions. Never mark a static visual feature as a tested native capability.

Before calling the first release ready, demonstrate on target Android: create/select gym; recall two exact machines with different scales; log/edit/check/skip sets; explicit permanent routine changes; correct timers/notification/5s sound; identify/review or defer photo candidates; find actual machine photo; approve AI daily proposal; archive and restore gym without history loss; recover synchronized folder data.

If some capability is blocked, deliver the working independent portions plus a precise next-action list. Do not substitute a hosted website for the requested Android application without agreement.

The current request is to prepare this handover, not to create/fork/push a repository or begin app implementation in this conversation.

