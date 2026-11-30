# Requirement catalog

Snapshot of the live workbook read on 22 November 2026. Decision basis and phase are distinct from implementation status.

## SCP-01: Single user on Android

Area: Scope. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Pete is the only user initially. iPhone and multi-user features are excluded.

Acceptance: No second profile or iOS dependency is required.

## SCP-02: Cycling-focused gym training

Area: Scope. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Support strength, bodyweight, gym mobility and cardio exercises that support bicycling.

Acceptance: The library and proposed workouts support the gym-training goal.

## SCP-03: Gym cardio included

Area: Scope. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Stationary bicycles, ellipticals and treadmills are gym equipment.

Acceptance: Inventory and workouts can contain each of these equipment types.

## SCP-04: Start fresh

Area: Scope. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

No Strong workout or routine import is required. Strong is the interaction reference.

Acceptance: First launch works without a Strong export.

## SCP-05: Internet assumed for AI

Area: Scope. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Assume gym Wi-Fi/internet for AI. Full offline behavior is not yet defined. Local data remains required.

Acceptance: AI connectivity failures do not silently discard existing local records.

## GYM-01: Create gym

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Create a named gym with location/address and optional general notes.

Acceptance: The new gym appears in the selector after saving.

## GYM-02: Select previous gym

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Manually choose from recorded active gyms. Do not automatically infer the selected gym.

Acceptance: Switching gym changes inventory, exact-machine history and AI context together.

## GYM-03: Most recent gym default

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Default to the most recently selected/used active gym.

Acceptance: Reopening the app restores the last active gym.

## GYM-04: Gym notes

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Store and edit general location-specific notes.

Acceptance: Notes survive app restart and synchronization.

## GYM-05: Visit dates

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Associate completed sessions with gym and visit date.

Acceptance: Show when the gym was visited and what was completed.

## GYM-06: Full inventory

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Show every recorded item at that gym, not only AI recommendations or previously used items.

Acceptance: An unused treadmill remains visible in Gym even when absent from today’s workout.

## GYM-07: Archive gym

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Remove a gym and its equipment from active selectors and recommendations without deleting history.

Acceptance: Archived gym equipment is unavailable to new active-gym recommendations.

## GYM-08: Preserve history on archive

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Keep gym/machine identities, names, units, dates, sets and notes associated with historical sessions.

Acceptance: An archived gym’s completed sets retain their original meaning.

## GYM-09: Restore archived gym

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Provide a separate archived-gym view with restoration of gym and equipment.

Acceptance: Restoring a gym reconnects its existing machine history without duplicates.

## GYM-10: Inventory is not exhaustive

Area: Gyms. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Make clear that inventory represents equipment recorded so far. More photos/items can be added later.

Acceptance: Photo review never claims that every machine at the venue has been captured.

## EQP-01: Exact gym-machine identity

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Identify each physical machine separately within a gym. Exercise names are not machine identifiers.

Acceptance: Two chest-press machines in one gym retain separate histories.

## EQP-02: Machine naming

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Associate each machine with a recognizable name/identifier and its gym.

Acceptance: A machine can be distinguished from another of the same type.

## EQP-03: Resistance scale per machine

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Remember pounds, kilograms or numbered levels separately for each physical machine.

Acceptance: Hotel A level 4 never becomes Hotel B 4 lb.

## EQP-04: Do not convert levels

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Do not treat numbered levels as actual mass or include them in total lifted-weight calculations.

Acceptance: Level records retain their level units; mass conversion applies only to mass.

## EQP-05: Exact-machine previous results

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Prefill/show last performed weights/levels and reps for that exact machine, including date.

Acceptance: A return visit recalls the machine’s last completed results, even after intervening gyms.

## EQP-06: Freeform machine reminders

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Store persistent notes for next time, such as start heavier.

Acceptance: Reminder appears when that exact machine is used again.

## EQP-07: No structured seat fields

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use freeform notes rather than separate seat, backrest, pin and attachment setup fields.

Acceptance: Machine editing does not require detailed setup fields.

## EQP-08: Floor and area

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Store floor, area and descriptive directions alongside a machine.

Acceptance: Directions such as second floor, back by windows are retrievable during a workout.

## EQP-09: Machine to exercise mapping

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

One machine can support multiple confirmed exercises. One exercise can have several suitable equipment options.

Acceptance: The same cable station can be associated with multiple exercises.

## EQP-10: Cardio fields fit equipment

Area: Equipment. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Support duration and relevant resistance, incline, speed or distance fields rather than forcing reps/weight. Exact fields/units remain open.

Acceptance: Stationary bike and treadmill entries can use appropriate tracking fields.

## LIB-01: Broad extensible library

Area: Exercises. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Include a wide exercise selection, emphasizing cycling-supporting gym work.

Acceptance: Users can find gym strength and cardio exercises beyond the two sample routines.

## LIB-02: AI library additions

Area: Exercises. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Allow Pete to request new library exercises through the assistant without reinstalling the app.

Acceptance: After confirmation a requested exercise becomes available for selection.

## LIB-03: No exercise guidance needed

Area: Exercises. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Instructional exercise videos, demonstrations and tutorials are not required. Equipment photos remain required.

Acceptance: The first release can operate without instructional media.

## LIB-04: Search and selection

Area: Exercises. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Provide an exercise picker/search to support adding an exercise during a workout.

Acceptance: Find and add an existing or custom exercise without leaving the session.

## PHT-01: Room photos

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Accept photos showing several machines together; individual machine photos are not mandatory.

Acceptance: One room photo can produce multiple proposed inventory items.

## PHT-02: Camera and existing photos

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Take photos or choose existing photos; add more after gym creation.

Acceptance: A gym can be saved with no photos and updated later.

## PHT-03: Batch location labels

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Let Pete type or dictate floor/area information for a group of photos.

Acceptance: A label can apply to several machines identified in that photo batch.

## PHT-04: Identify multiple machines

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Analyze all visible candidate machines and locate each within its source image.

Acceptance: Identified items can be matched to their highlighted regions.

## PHT-05: Confirm before adding

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Present equipment identities and supported exercises for batch review/correction before saving as confirmed.

Acceptance: Only approved equipment becomes eligible for recommendations.

## PHT-06: Ambiguous equipment

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Flag occluded/unclear items and ask a specific question instead of asserting an identity.

Acceptance: A hidden item stays unresolved and asks for useful missing details.

## PHT-07: Clarify in multiple ways

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Allow another photo, text/voice description, manual correction, or selection from plausible candidates.

Acceptance: The user can resolve an uncertain item without retaking every photo.

## PHT-08: Resolve later

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Keep uncertain items pending and allow confirmed items to be saved immediately.

Acceptance: Three clear items can be added while a fourth stays pending.

## PHT-09: Exclude unresolved items

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Do not recommend exercises based on equipment whose identity/capabilities remain unconfirmed.

Acceptance: Pending machine is excluded from AI’s eligible inventory.

## PHT-10: Duplicate reconciliation

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Detect possible repeat sightings in overlapping photos and ask before creating a second machine record.

Acceptance: Same machine in two photos can link to one identity.

## PHT-11: Location needs evidence

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use user-provided location context; do not invent floor or front/back from a photo alone.

Acceptance: Missing floor prompts clarification or remains unknown.

## PHT-12: Find exact machine

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

During workouts, tap the combined location/photo link to open this machine in its saved surroundings.

Acceptance: The correct physical machine is highlighted in the original room image.

## PHT-13: Highlight and close-up

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Show original photo with red circle/highlight and offer an isolated crop of the same machine.

Acceptance: Switch between surroundings and close-up without losing source association.

## PHT-14: Keep original photo

Area: Photos. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Preserve original image and machine-region association. Crops/highlights are derived views.

Acceptance: Later annotations can be revised without replacing the original.

## AI-01: Direct in-app assistant

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Provide typed/dictated conversation and photo input in the Android app.

Acceptance: A workout or equipment request can be handled inside the app.

## AI-02: Selected gym context

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Assistant uses selected gym, shown at top of conversation. It does not rely on inferred physical presence.

Acceptance: Changing selected gym changes recommendation inventory and visible context.

## AI-03: History context

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use relevant completed workout history, notes, available equipment and cycling goals.

Acceptance: A skipped exercise is not counted as completed training.

## AI-04: Available time

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Accept a duration or No time limit before preparing the day’s workout.

Acceptance: Shorter time prioritizes work; No time limit creates a bounded sensible session.

## AI-05: Optional daily condition

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Accept soreness, fatigue, limitations or things to avoid; remember usual inputs where useful.

Acceptance: Optional notes influence proposal without becoming a mandatory questionnaire.

## AI-06: Irregular visit schedule

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Plan around actual attendance rather than requiring fixed days/week.

Acceptance: After varying visit gaps the app can still propose a coherent next session.

## AI-07: Consistent plan with adaptation

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Keep continuity in underlying training while adapting today’s exercise selection and workload.

Acceptance: AI does not randomly replace every exercise each visit.

## AI-08: Consider overlap and recovery

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use elapsed time, completed workload, overlapping muscle groups and reported condition; do not infer recovery solely from elapsed days.

Acceptance: Recent shoulder work can inform a chest-press proposal.

## AI-09: No forced exercise order

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Produce the day’s exercise list; allow free movement among exercises during the session.

Acceptance: Occupied machine does not block completing another listed exercise.

## AI-10: Equipment alternatives

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Suggest alternatives based on movement/purpose, availability and reported limitations, with brief explanation.

Acceptance: Suggest alternative from confirmed local equipment and allow approval/rejection.

## AI-11: Separate alternative history

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Keep exercise and exact-machine histories separate; do not transfer machine loads directly to barbells or other variants.

Acceptance: Barbell lunges and leg machine results are not interchangeable load records.

## AI-12: Review proposed changes

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Show proposed routines/workouts and modifications before application.

Acceptance: Request changes or approve; no silent routine overwrite.

## AI-13: Today vs permanent

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Applying a daily proposal changes today’s session only unless explicit permanent saving is chosen.

Acceptance: Use for today preserves the saved routine definition.

## AI-14: Clarify uncertain requests

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Ask focused questions when intent, units, location or equipment is unclear.

Acceptance: Confirmed data is not silently overwritten by a guess.

## AI-15: Relevant data sharing

Area: AI. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Send only context needed for current task, including relevant history, notes and photos.

Acceptance: Unrelated gym/history data is not automatically sent for each request.

## AI-16: Authentication feasibility

Area: AI. Phase: Phase 1. Decision basis: Open. Implementation: Not started.

Investigate supported Sign in with ChatGPT plan usage first; API fallback and cost need confirmation. No working integration yet.

Acceptance: Authentication/eligible capabilities verified on target app before claiming subscription coverage.

## RTN-01: Any number of named routines

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Do not limit list to Strength A/B or two routines.

Acceptance: Create and select three or more saved routines.

## RTN-02: Rename routines

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Allow user-defined names through title/menu controls.

Acceptance: Rename preserves routine identity and past session links.

## RTN-03: Choose routine manually

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Keep saved routines as an alternative to AI-prepared daily workout.

Acceptance: Selecting a routine opens the editable exercise list directly.

## RTN-04: No separate editor screen

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Manage exercises within workout list, not a separate routine-editing page.

Acceptance: Exercise menu and Add exercise provide required changes in context.

## RTN-05: Temporary vs permanent addition

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

When adding exercise, choose This workout only or Update saved routine.

Acceptance: Permanent addition appears next time; temporary addition does not.

## RTN-06: Temporary vs permanent removal

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Exercise menu offers remove/replace and scope choice.

Acceptance: Permanent removal affects future routine membership, not historical results or library.

## RTN-07: Skip does not edit routine

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Unchecked exercises/sets are skipped for today; saved routine remains complete.

Acceptance: A skipped exercise is present on the next use of the routine.

## RTN-08: History survives permanent removal

Area: Routines. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Removing routine membership keeps exercise-library entry and existing results.

Acceptance: Previously completed sets remain accessible after permanent removal.

## LOG-01: Scrollable exercise list

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use a Strong-like list showing exercise sections, previous results and editable set rows.

Acceptance: All planned exercises can be reached by scrolling in any order.

## LOG-02: Editable set values

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Add/change resistance, repetitions and number of sets before or during workout.

Acceptance: Change one set without resetting completed work elsewhere.

## LOG-03: Select full value on tap

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Tapping resistance/reps selects entire value and opens numeric input.

Acceptance: Typing replaces value without backspacing.

## LOG-04: Numeric entry controls

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

No increment/decrement buttons required for weight or reps; timer adjustments retain them.

Acceptance: Weight/reps entry uses keypad and supports appropriate decimal mass values.

## LOG-05: Completion checkbox

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Mark each completed set explicitly.

Acceptance: Only checked completed sets contribute to completed session results.

## LOG-06: Add on the fly

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Add exercises and sets while session is active.

Acceptance: Active session retains existing values after exercise addition.

## LOG-07: Skip by leaving unchecked

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Finishing records completed sets only. Unchecked exercises do not become zero-value performed sets.

Acceptance: Partial exercise saves completed rows; unchecked rows remain absent from performed history.

## LOG-08: Do not erase prior machine results

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Skipping today does not overwrite that machine’s last performed results.

Acceptance: After skip, previous result and original performed date remain visible.

## LOG-09: Labeled elapsed duration

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Top duration is labeled Workout time and measures elapsed session time.

Acceptance: Elapsed time is visually distinct from rest countdown.

## LOG-10: Finish session

Area: Workout logging. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Finish saves completed results associated with selected gym and equipment.

Acceptance: Results survive reopen; routine changes follow their separately chosen scope.

## TMR-01: Automatic start

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Checking a set starts the associated rest countdown automatically.

Acceptance: Checkbox starts rest without another timer tap.

## TMR-02: Between-set default

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Default rest between sets is 60 seconds.

Acceptance: Non-final planned set starts a one-minute countdown.

## TMR-03: Between-exercise default

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Default rest after final planned set is 120 seconds, regardless of next exercise chosen.

Acceptance: Final set starts two minutes; adding/skipping final sets needs explicit handling.

## TMR-04: Adjust rest

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Provide plus/minus controls for between-set/exercise durations and active countdown.

Acceptance: Adjust running countdown without changing weights or reps.

## TMR-05: Pause and skip

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Allow rest countdown pause/resume and skip.

Acceptance: Skipping rest does not mark another set completed.

## TMR-06: In-list countdown

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Show countdown immediately under the completed set.

Acceptance: Rest progress is visible beside current workout context.

## TMR-07: Ongoing notification

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Show live rest countdown in Android notification while backgrounded.

Acceptance: Notification reflects remaining time when another app is open.

## TMR-08: Screen-off behavior

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Countdown and alerts work with screen off or another app foregrounded.

Acceptance: Device test verifies alert timing under normal background operation.

## TMR-09: Five-second sound

Area: Timers. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Sound an audible warning at 5 seconds remaining for both rest types.

Acceptance: A 60-second and a 120-second timer each warn at remaining 00:05.

## UI-01: Modern visual direction

Area: Interface. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Clean dark graphite, restrained blue accents, readable type, large touch targets.

Acceptance: Main workflow resembles reviewed visual drafts with phone-appropriate scaling.

## UI-02: Target phone proportions

Area: Interface. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Galaxy S24 Ultra ratio is 19.5:9 (1440x3120). Use responsive native layout, not stretched mockup pixels.

Acceptance: No horizontal clipping on target device; content scrolls vertically.

## UI-03: Date plus elapsed days

Area: Interface. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Show absolute last-used date plus days ago for gyms, routines and machines.

Acceptance: 22 Nov shows 20 Nov as 2 days ago; never-used items show Not used yet.

## UI-04: Compact machine metadata

Area: Interface. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Below exercise name, combine machine/units, tappable location/photo and last-used date into one compact row.

Acceptance: Example 02 · kg / 2F rear windows / 20 Nov · 2d ago fits target display.

## UI-05: One location-photo action

Area: Interface. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

No separate Find machine button beside duplicate location text. Location link opens equipment photo.

Acceptance: Tap location opens exact machine’s circled photo.

## UI-06: Main navigation

Area: Interface. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use Workout, Gym and Assistant as main tabs.

Acceptance: Tab changes preserve selected gym and in-progress workout.

## DAT-01: Local working folder

Area: Storage. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use user-selected shared folder as portable working data, including saved data and photos, not export-only copies.

Acceptance: Folder contains sufficient records/media to rebuild app state.

## DAT-02: Syncthing transport

Area: Storage. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Use existing Syncthing setup to mirror the selected Android folder. Direct Drive sync is not initial requirement.

Acceptance: Documented files are readable on receiving Windows device.

## DAT-03: Portable documented schema

Area: Storage. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Store structured data and ordinary image files with stable identifiers; support future Windows reader/app.

Acceptance: Schema version and relationships are documented; archive does not break references.

## DAT-04: Single editor initially

Area: Storage. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Android writes; Windows initially reads. Multi-device concurrent editing is future work.

Acceptance: No unsupported promise of automatic semantic merging by Syncthing.

## DAT-05: Credentials outside sync

Area: Storage. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Keep AI credentials/tokens outside synchronized data folder.

Acceptance: Copies of gym data/photos do not expose AI credentials.

## DAT-06: Reliable file publication

Area: Storage. Phase: Phase 1. Decision basis: Proposed. Implementation: Not started.

Use recoverable writes/versioned records and visible error handling. File format/atomic strategy needs engineering validation.

Acceptance: Interrupted save cannot silently replace valid history with empty data.

## DAT-07: Active session recovery

Area: Storage. Phase: Phase 1. Decision basis: Proposed. Implementation: Not started.

Preserve completed and draft values during interruptions; unfinished rows stay drafts until checked.

Acceptance: Restart recovers session without misclassifying unfinished sets.

## HIS-01: Retain workout records

Area: History. Phase: Phase 1. Decision basis: Agreed. Implementation: Not started.

Retain dates, gym/machine identity, units, completed sets and notes even when routine/gym is removed from active lists.

Acceptance: Records remain interpretable after archive or routine edits.

## HIS-02: History screen deferred

Area: History. Phase: Deferred. Decision basis: Agreed. Implementation: Not started.

Pete deferred reviewing/designing the history screen. Core history capture and AI context remain required.

Acceptance: Do not treat an unreviewed history mockup as approved UI.

## FUT-01: Measurements and charts

Area: Future. Phase: Phase 2. Decision basis: Agreed. Implementation: Not started.

Body measurements and progress charts are phase 2.

Acceptance: No first-release dependency on measurements/charts.

## FUT-02: Outdoor ride recording

Area: Future. Phase: Future. Decision basis: Agreed. Implementation: Not started.

Outdoor bicycle ride recording is excluded initially, possible future extension.

Acceptance: First release requires no GPS ride tracker.

## FUT-03: Windows and iPhone

Area: Future. Phase: Future. Decision basis: Agreed. Implementation: Not started.

Future Windows app/view can use portable data; iPhone/multi-user deferred.

Acceptance: No first-release requirement to ship other platforms.

# Acceptance scenarios

## AT-01 (EQP-01, EQP-03, EQP-05)

Setup: Two gyms have chest presses with different scales.

Action: Record Hotel A level 4 x12 and Hotel B 25kg x10; switch back.

Expected: Each machine shows its own units, completed values and last date.

## AT-02 (EQP-01)

Setup: One gym has two chest presses.

Action: Log each physical machine separately.

Expected: No mixing of notes, photos, resistance or prior results.

## AT-03 (RTN-07, LOG-07, LOG-08)

Setup: Routine has leg press and plank; plank has older history.

Action: Complete leg press only and finish; reopen same routine.

Expected: Plank remains planned; older plank results are not erased or re-dated.

## AT-04 (RTN-05)

Setup: Routine open.

Action: Add exercise for today only, save session, reopen routine.

Expected: Session can contain addition; saved routine does not.

## AT-05 (RTN-05)

Setup: Routine open.

Action: Add exercise and choose Update saved routine.

Expected: Exercise appears on subsequent routine use.

## AT-06 (RTN-06, RTN-08)

Setup: Exercise has completed history.

Action: Remove permanently from saved routine.

Expected: Routine membership removed; library and past completed sets retained.

## AT-07 (GYM-07, GYM-08, GYM-09)

Setup: Gym contains equipment and past workouts.

Action: Archive gym; inspect selectors/recommendations; restore.

Expected: Hidden while archived, history intact, restored IDs/history unchanged.

## AT-08 (PHT-01, PHT-04, PHT-05)

Setup: One photo contains four machines.

Action: Analyze, inspect names/regions/exercises, correct one and confirm.

Expected: Only approved machine records/mappings are added.

## AT-09 (PHT-06, PHT-08, PHT-09)

Setup: Three clear machines and one obscured item.

Action: Choose Resolve later and add three clear items.

Expected: Three eligible machines saved; fourth pending and excluded from AI.

## AT-10 (PHT-10)

Setup: Two overlapping room photos show one machine twice.

Action: Review duplicate candidate and confirm same equipment.

Expected: One physical identity links to both source photos.

## AT-11 (PHT-11)

Setup: Photo does not reveal floor.

Action: Analyze without area label.

Expected: Ask for location or leave unknown; do not invent floor.

## AT-12 (PHT-12, PHT-13)

Setup: Workout exercise assigned to confirmed machine.

Action: Tap location, switch surroundings/close-up, return.

Expected: Correct machine highlighted, crop relates to same source; workout values retained.

## AT-13 (AI-02, GYM-02)

Setup: Two saved active gyms.

Action: Switch selected gym then ask for workout.

Expected: Header and AI proposal use newly selected inventory.

## AT-14 (AI-04, AI-06, AI-08)

Setup: Irregular attendance and completed history available.

Action: Request 30min, then No time limit, with condition notes.

Expected: Proposals respect context and remain finite; no fixed-week assumption.

## AT-15 (AI-10, AI-11)

Setup: Several confirmed movement alternatives available.

Action: Request alternative to machine leg exercise.

Expected: Explain option, require approval, keep exercise/machine load history separate.

## AT-16 (AI-12, AI-13)

Setup: AI proposes daily changes to a saved routine.

Action: Choose Request changes, then Use for today.

Expected: No permanent overwrite without explicit choice.

## AT-17 (LOG-03)

Setup: Weight/reps field has an existing number.

Action: Tap and type new value.

Expected: Whole value selected; no backspacing needed; numeric keypad.

## AT-18 (LOG-07)

Setup: Three planned sets, only first two checked.

Action: Finish workout.

Expected: Two performed sets saved; third not logged as zero or performed.

## AT-19 (TMR-01, TMR-02, TMR-03)

Setup: Three planned sets.

Action: Check first and later final planned set.

Expected: Rest defaults to60s after first and120s after final.

## AT-20 (TMR-04, TMR-05)

Setup: Rest countdown running.

Action: Increase/decrease duration, pause/resume and skip.

Expected: Remaining time updates correctly; no other set completion side effects.

## AT-21 (TMR-07, TMR-08, TMR-09)

Setup: Rest countdown running on actual Android phone.

Action: Background app or turn screen off; observe notification and sound.

Expected: Countdown remains represented; sound at5s remaining for both timer types.

## AT-22 (DAT-01, DAT-02, DAT-03, DAT-05)

Setup: Shared folder configured with Syncthing.

Action: Save gym/photos/routine/session; inspect receiving Windows folder.

Expected: Portable records and media present, relationships intact, no credentials exposed.

## AT-23 (UI-02, UI-04)

Setup: S24 Ultra with normal text scaling.

Action: Open workout and scroll/edit values.

Expected: Single metadata row fits; no horizontal clipping; input targets usable.

## AT-24 (UI-03)

Setup: Current local date22Nov2026.

Action: Show last used20Nov and never-used machine.

Expected: 20Nov displays2 days ago; never-used shows Not used yet.

## AT-25 (GYM-06)

Setup: AI recommends four items from ten-item inventory.

Action: Open Gym inventory.

Expected: All ten recorded items remain visible, not just recommended four.

## AT-26 (RTN-01, RTN-02)

Setup: At least three saved routines.

Action: Rename one; select another.

Expected: No two-routine limit; rename preserves history links.


