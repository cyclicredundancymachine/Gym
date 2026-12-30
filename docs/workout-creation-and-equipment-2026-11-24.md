> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Workout creation and equipment additions — 24 November 2026

Pete confirmed Medium. Phone remains unavailable; local-only work. New feedback: compact the Add exercise dialog, consider buttons, and provide the full equipment catalogue with new machines retained by the gym.

## Current AI workout creation

Prepare with AI uses the selected connected ChatGPT model and this gym's confirmed supported equipment/exercises, visible saved routines, up to eight recent completed workouts, available minutes and daily notes. It does not send photos or other gyms. The current prompt is oriented toward strength/mobility supporting bicycling. Conversation supports requests and revisions; proposals contain exact confirmed machine IDs, set counts and rep targets. Time estimates include rests/transitions but are estimates. Bounds are 12 machines, 40 total sets, six sets per machine and 50 reps per set; duration-based cardio logging is future-phase.

Nothing is applied before explicit approval. Use for today creates a one-off draft; Save as new routine and start creates a reusable routine plus draft. Loads are taken from completed history for the exact machine and matching resistance scale, by set index where available; AI does not choose or invent loads. Saved routine loads start blank. No set is marked completed. Context changes reject stale approval. Automatic long-term progression and calculated weight increases are not implemented. Pete assigned AI editing of existing workouts/routines to Phase 2; it is not required for the current phase. Manual machine additions and optional saved-routine updates remain current scope. AI library expansion remains incomplete. Adding a machine manually makes it available to future planning; AI is restricted to registered confirmed gym inventory.

## New Add exercise flow

The large repeated This workout only / Update saved routine actions are replaced with one This workout / Saved routine scope selector. Each exact physical machine has one compact outlined button, with its movement and units below the name. Four-dp section spacing and two-dp row text spacing reduce height. Machines already in the workout remain visible but disabled. Scrolling remains available.

Full equipment list → catalogue entry or Create custom → equipment editor → Add to workout registers a new physical machine in the current gym and adds it to the active draft in one controller change/phone-local atomic save. Saved routine scope also updates the active routine. This workout scope preserves its saved routine. Cancelling the editor returns to the catalogue; closing the catalogue returns to the picker with its scope preserved, without saving a machine. Gym-tab catalogue behavior is preserved. Errors keep the editor/picker open.

## Validation

Three isolated Android integration tests cover catalogue registration plus workout-only scope, saved-routine scope and Cancel/back without changes. They compile locally; they cannot be executed until the phone is available. No ADB/control/install/inference in this pass. Build hashes and actual check results are in artifacts/workout-equipment-validation-2026-11-24.json. Historical 107 core tests passed in the prior local pass; no core code changed here.

Next: coordinate a phone window, install the latest exact debug APK while preserving current photos/equipment, run these tests and the previously compiled photo/icon checks, and review compact layout/keyboard flow on the actual screen. User acceptance and Recents app-list verification remain open. Camera remains explicitly held; cardio remains future phase.
