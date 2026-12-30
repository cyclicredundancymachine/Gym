> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Catalogue return feedback — 24 November 2026

Pete reports the app-list icon is still generic (1000257485.jpg). This is a failed user check, not acceptance. The exact installed APK/version has not been independently read back after the download. Keep Recents OPEN at bottom active priority. No additional speculative icon change made in this pass. Pending question: which gesture/button/app opens this overlay? Next diagnosis should compare the actual app-list provider and icon source with package, launch activity and TaskDescription; do not infer OEM caching or clear user settings. Android documents TaskDescription's separate resource icon: https://developer.android.com/reference/android/app/ActivityManager.TaskDescription.Builder .

## Save/Cancel return behavior

New user requirement supersedes the prior Save-exits-catalogue behavior: adding one machine returns to the full equipment catalogue so more can be added. Preserve query, body-area/category filters, sort direction and scroll position. This applies to both Gym entry and the workout's Full equipment list route.

EquipmentCatalogueDialog now stays composed while its visible dialog is replaced by EquipmentEditor. Its browsing state, including a retained LazyListState, survives both Save and Cancel. Selecting an entry no longer removes the catalogue from composition. The successful new-equipment callback returns to it. Workout origin and selected workout/routine scope remain active until the user closes the catalogue; each successful save still registers the physical machine in that gym and adds it to the draft, optionally updating its routine, in one phone-local state save. Existing-equipment details editing still closes its editor normally. Explicit catalogue Close returns to the workout picker when opened from there.

WorkoutEquipmentTest now has four integration cases. It checks successful return, repeated filtered/sorted additions with scope preserved, and Cancel without losing the query. These tests are compiled only until a coordinated device window. No core/storage architecture changes; no ADB, device control or installation while Pete tests. AI editing of existing workouts/routines remains Phase 2; camera held and cardio future-phase decisions remain unchanged.

Build outcome/hashes: artifacts/catalogue-return-validation-2026-11-24.json. New local APK is separate from the previously delivered Drive APK; no cloud file update is authorized while its sharing decision remains unresolved. Next: verify catalogue behavior on the phone when available; continue icon diagnosis after overlay identification.
