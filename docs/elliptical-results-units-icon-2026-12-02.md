> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Elliptical results, unit correction and icon — 2 December 2026

Implemented in local source after delivered 0.7.5/code16. No new APK, phone access, installation, production migration, commit or push occurred. High was confirmed for implementation; Medium was confirmed for documentation. Device, live-model and visual acceptance remain pending.

## Behavior

- New elliptical workout entries use duration only. Enter minutes or minutes:seconds (for example, 20 or 21:15), then check the entry to record completion. Valid duration is 1 second through 24 hours. Load/reps remain empty; no strength rest timer starts. New workouts start with blank time fields.
- Existing completed history and entered legacy drafts retain their original representation. An untouched legacy elliptical draft offers **Log time instead**. Existing legacy routine targets are retained; starting that routine creates time entries without reinterpreting old load/reps as minutes.
- **Previous** separates completed time history for this exact equipment/exercise pair from the latest confirmed screenshot reference. **Assumption:** the screenshot reference applies to any elliptical, including another gym. Pete has not answered the scope clarification; it is not a machine-specific performance claim.
- **Upload result screenshot** explicitly sends a resized image to the selected connected ChatGPT model. Returned fields are editable and require **Save result**. Extraction alone does not change training data. Saved references do not complete workout entries or fill today's duration.
- Captured fields cover duration, energy, distance/units, effort, heart rates, cardio load, zone minutes, zone times/percentages, source device, displayed date and start/end time. Missing fields stay blank. Relative dates such as Today are not converted into calendar dates. Floating overlays and inferred graph values are excluded by the extraction prompt. Actual extraction quality needs a live-model check.
- Only confirmed fields, confirmation time, source-image SHA256 and model ID are retained in training JSON. The staged image is deleted when the analysis scope closes; it is not added to equipment photos or durable media. Process termination can leave temporary cache files until cache cleanup. Private screenshots and extracted personal measurements are excluded from GitHub.
- **Change units** on a strength workout opens the equipment editor's Level/kg/lb controls. Untouched active entries can change units. If this equipment has entered/checked values, finish the workout first. Completed snapshots remain unchanged. Saved load targets retain their original unit snapshot and are skipped when units differ; no conversion or target deletion occurs.
- Native adaptive icons use a mint dumbbell, cyan glow, violet accent and midnight navy background, following [VoiceTask's selected Neon theme](https://github.com/cyclicredundancymachine/VoiceTask/blob/main/docs/ICON_DESIGN.md). The source reference was inspected at main tree 42c9d0e5d45e400a8641daa0825dd5e4f041b3a6. Package, activity and round icon references use the same adaptive resource. A rendered local vector preview was visually inspected; launcher/themed-icon acceptance is pending.

Elliptical duration is current scope at Pete's request. Other cardio remains future work. AI strength proposals still reject elliptical entries; add them through the manual exercise picker. Camera capture remains on hold.

## Persistence and verification

Schema 3 retains additive defaults: SetRow/CompletedEntry.durationSeconds, RoutineItem/SessionItem.durationOnly, RoutineItem.loadScale and GymState.ellipticalResults. Legacy strength records decode unchanged. Confirmed screenshot references use phone-local atomic saves and follow the ordinary JSON report/backup route; credentials remain separate. The independent report reader validates the new records and preserves complete ancestors on invalid data.

Final source checks: **183 core tests passed**, **13 Node checks passed** (11 report-reader and 2 production-phone guards), app and native-test Kotlin compilation passed, lint **0 errors / 31 warnings**, and git diff whitespace check passed. Native regressions compiled but were not run. No live AI, picker/device lifecycle or phone persistence test was executed. The additional lint warning is MonochromeLauncherIcon on the v26 adaptive resource; a separate v33 resource already supplies monochrome artwork.

Local evidence (ignored in Git): artifacts/elliptical-checks-2026-12-02.log, artifacts/elliptical-validation-2026-12-02.json and artifacts/gym-icon-preview-2026-12-02.png. These are not release or device evidence.

## Next

Current changes, including the 1 December photo-import/queue fixes, remain local and unpackaged. A new APK requires an explicit request and a version/code above 0.7.5/code16. Agent device access requires a coordinated window; before installation or other data-risk operations, independently verify a fresh recoverable training JSON/original-media backup. Preserve Pump and all user data. Public GitHub visibility remains unverified after the earlier request reached GitHub identity verification; do not infer completion.
