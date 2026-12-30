> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Exercise-specific planning — 25 November 2026

High authorized. Local implementation in version 0.7.0-exercise-plans/code 11. No phone access, installation, live AI request, production backup or user acceptance in this pass.

## Result

Structured AI items now carry an explicit exercise name, physical equipment ID, sets and reps. The same machine may appear in multiple entries for different movements. Exact duplicate movement/machine pairs, missing exercise names in model responses, known generic placeholders such as Cable exercises, and known unsupported duration/cardio movements are rejected. The prompt requires the explanation to match the structured list and asks for clarification about uncertain attachments/functions. This does not guarantee the model's exercise suitability; user review and live model validation remain necessary.

The approval preview displays the actual movement, machine and targets. Applying a proposal creates distinct workout items and exercise links on the original physical machine, preserving its primary historical mapping, location and photos. Weight recall stays keyed to the physical-machine/exercise pair. This supports the reported three-movement/two-set cable example without collapsing it into six generic sets.

Manual Add exercise lists known movements for each machine and offers Other exercise on that machine. This registers a specific movement and adds it to the workout, with the existing today/saved-routine scope. Finish matches routine additions by machine AND exercise; new per-session-item tracking distinguishes manually added movements from original one-off AI plan entries. Existing physical-machine tracking is retained for legacy drafts.

## Data compatibility

Training schema 3 adds optional additionalExerciseIds to Equipment and addedSessionItemIds to drafts. The original exerciseId, equipment ID, routine/history/media IDs and snapshots remain. Read-time migration accepts v1/v2 and changes the in-memory schema version; existing stored files are not rewritten merely by loading LiveTrainingStore. New explicit saves use the new version. Historical generic workouts are preserved, not rewritten into guessed movements. Older app versions must not be installed over schema3 data; any necessary rollback needs a verified pre-update backup and review.

The independent desktop reader accepts schemas 1–3 and validates additional exercise links and multi-movement routine/session references. Report copies remain one-way and do not replace phone-local authority or complete backups.

## Verification

Final checks passed: 133 core tests (five new multi-movement cases), 19 Node report/storage checks and two phone-policy checks; debug app/instrumentation builds; debug lint 0 errors/28 warnings. APK SHA256 a0ce1d57b8fc87f7040bf082f88eed82761c9465e7e0d864ff9642599e08aa29. New native manual-movement regression compiled only, not executed. The new removal regression initially caught a tracking fallback error, which was corrected before this final passing run. New core regressions cover three named movements on one machine through approval/JSON reload/Finish/restart with independent weight recall; legacy workout/photo/region preservation; generic/missing/duplicate/cardio rejection; Finish saving a new movement on an already-saved machine; and one-off addition/removal tracking. An isolated native manual-movement test is added for later coordinated execution.

The separate photo-analysis contract still proposes one suggested movement per equipment candidate. Automatic discovery/listing of every multifunction-machine capability, free-weight photo grouping and cross-photo machine matching remain open; this change fixes workout creation and provides the multiple-movement foundation. Cardio logging and AI editing existing workouts retain their agreed future-phase scope.

Includes the earlier local numbered photo highlighting and default-OFF sample-import changes. Next: complete local checks, coordinate phone access, independently verify a recoverable Pump training/original-media backup, then install and validate migration plus a fresh real AI proposal. Do not run old reset scripts or modify the current generic workout automatically.
