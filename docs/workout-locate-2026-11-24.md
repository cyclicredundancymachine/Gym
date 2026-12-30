> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Workout Locate action — 24 November 2026

Pete clarified placement: Locate to the right of Add set and Remove exercise at the bottom of each active exercise. Implemented on Medium; background workout notification/reminder work remains pending explicit High confirmation. No phone control/install in this pass.

## Behavior

The workout exercise action row now includes Locate, opening the exact physical machine's current gym/floor-area and all linked saved location photos. Choosing a photo uses the existing saved-original surroundings/close-up viewer with the region outline; no analysis or generated imagery. Back returns to the location dialog. Missing area/photos are explicit, with Add floor / area (or Edit floor / area) opening the existing equipment editor. The current equipment location is used instead of stale draft snapshot area. Existing resistance-unit safeguards remain while a workout uses the machine. Reading location is available during healthy pending saves; editing waits for the normal save-ready state.

FlowRow keeps the three actions adjacent when they fit and allows wrapping with large text. Replaced the less obvious area/photo link near the exercise heading. Phone-local atomic training saves and prior catalogue filter/scroll preservation are unchanged. No new permissions/network behavior/camera capture.

## Validation boundary

A new isolated workflow test records an area through Locate, reopens it, checks the current location and durable save, and checks that draft sets remain unchanged. A separate isolated UI test selects the correct one of multiple saved location photo links. Both compile locally; neither is device-executed yet. WorkoutEquipmentTest now contains five cases. Core code was unchanged; its prior 107-test result was not rerun as a claim of UI behavior.

Actual build/lint results and hashes: artifacts/workout-locate-validation-2026-11-24.json. Not installed/device-tested/user-accepted. Latest earlier Drive download remains separate; sharing decision is unresolved and no cloud update was made. Icon remains OPEN per user screenshot 1000257485.jpg; overlay-opening gesture/provider still needs identification. Camera held, cardio future phase, and AI editing existing workouts/routines Phase 2 remain unchanged.

Next: coordinate phone access or a safe APK delivery, verify Locate placement/read/edit/photo/back behavior on the actual workout screen, and execute the pending catalogue/photo/location tests. The notification and configurable inactivity timer need High confirmation before implementation.
