> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Production device checkpoint — 25 November 2026

Completed on the coordinated, High-authorized phone window. **PHONE CONTROL RELEASED.** Version 0.7.2-request-history/code 13 installed in place; base.apk SHA256 independently verified as `7e403fce81f274401be0f63014844e89eb5622644a3a3c28d03de2da0d0489a0`. Signing certificate matches 0.6.3. No app reset, credential-file access or Gallery/report-folder deletion.

## Production protection and requested gym edit

Pre-update backup: `artifacts/production-backup-2026-11-25-1795577650655`. Training JSON read back/hash checked; all 23 original media files independently matched both filenames/metadata checksums and phone checksums. Non-credential analysis/cleanup journals were included when present. Installation and first launch preserved every training record exactly, and account connected status remained true.

Pete then explicitly requested removing Pump if empty and renaming Photo import test to Pump at Chiang Mai, south side. The original Pump ID `3503cccb-38e9-48af-854b-7a0d297dc451` had zero equipment/photos/sessions and one empty day 1 routine. It was archived, retaining that routine. Populated gym ID `63db85ef-79e2-459a-b548-c9483818e59f` is now **Pump**, address **Chiang Mai, south side**, selected and active. All its 23 equipment records and 23 photos kept the same IDs/associations. No photos, equipment, routines or completed history were moved or deleted. Existing sample flags were retained; these production records must never be considered disposable because of their historical flags/labels.

Final backup: `artifacts/production-backup-2026-11-25-1795579445391`, independently verified. Counts: 3 gyms (only populated Pump active), 24 equipment (23 production + 1 archived validation gym machine), 23 photos, 4 routines including retained session-only/archived records, 0 completed sessions and no draft/rest. The extra synthetic gym Validation Cable 25Nov is archived. No synthetic completed history was created. All original records were compared against the pre-update backup, allowing only the requested gym metadata/archive changes and new schema defaults. All original photo checksums matched again.

## Device results and boundaries

28 distinct native regression checks passed. Initial suite passed 26/27: an old photo test expected renumbering after reviewed items disappeared, contrary to the new stable-number requirement. The test assertion was corrected. A first test-only rebuild still held a temporary wrong photo-ID assertion; the final corrected/rebuilt class passed all 9 cases, including one new selection/number/title/screenshot case (7 overlap with initial successes). Product APK was unchanged throughout these test-only corrections. Native tests used isolated fixtures, and real training-file hashes matched before/after each completed suite.

Coverage includes photo deletion/failure retention/shared originals, completed/ignored import hiding, automatic-analysis opt-in/queue fixtures, package icons, filtered catalogue Save/Cancel, machine location, Remove/Restore safeguards, reminders, Finish choices and the new manual movement-on-existing-machine route. The numbered yellow selected outline/name was visually checked in a synthetic image on the actual device; changing selection opened the correct original number/name in the enlarged viewer. Existing production photos had no pending proposals, so no real proposal confirmation/ignore was performed.

Live normal UI verified Sample / test photos defaults OFF. Created a separate synthetic gym/cable station with explicit synthetic capabilities and used the connected ChatGPT account for one real request. Preview and applied workout contained Cable squat, Cable pull-through and Standing cable leg curl, each 2×10, all attached to the same machine ID and distinct exercise IDs. Cold reopening retained the applied named-movement draft. No Pump equipment was used for the synthetic plan.

Request history successfully recalled that submitted prompt and survived cold process restart. First Clear conversation retained the recalled editable text while removing AI turns; the second cleared the text. The history entry remained available independently. Exact 24-hour cutoff/bounds/serialization passed core tests; a full 24-hour real-device wait was not performed.

Observed follow-up: the editor text is currently lost when leaving/recreating the Assistant tab, although submitted text can be recovered from Request history. Recorded as outstanding. An automation attempt also queried cold-start UI before readiness; retrying after startup completed verified history. Android's accessibility dump intermittently returned no app nodes while the active elapsed timer ran; screenshot-grounded, foreground-guarded taps cleared only the unchecked synthetic draft. Do not interpret those empty automation dumps as proof of a blank or broken app screen.

Account connection remained active at handback. The separate instrumentation APK was removed. One clearly labelled synthetic submitted request remains in the 24-hour history. No phone operations continue after release.

## Scope still open

Automatic photo discovery of multiple supported functions, free-weight photo grouping, cross-photo physical-machine matching, long-content/release execution and deeper idle/reboot/audio policies retain their documented limits. Camera remains on hold; cardio logging is a future phase; AI editing existing workouts remains Phase 2. User acceptance of these new installed behaviors is pending normal use.

Pete will be AFK for the rest of 25 November. He clarified **no APK is needed for this installed update**; deliver APKs only if another update follows after this window. The Drive download was inspected but not changed and still contains 0.6.3. Preserve its previously approved sharing if a future APK is delivered there. Do not assume further phone access.

Evidence: `artifacts/production-072-install.json`, `production-072-device-tests.json`, `production-072-device-tests.log`, `production-072-photo-rerun.log`, `production-072-live-validation.json`, `production-072-live-preview.json`, `production-072-applied-plan.json`, `production-072-gym-rename.json`, `production-072-phone-handback.json`, `production-backup-latest.json` and the corresponding screenshots.

Next: Pete tests installed 0.7.2 during normal use. Further local work can address the remaining recorded photo/editor gaps; provide a versioned APK if another update is needed while he is away. Verify a fresh production backup before any later installation/data-risk operation.
