# Pico:Gym — project status

Device update — 30 December 2026: Pico:Gym 0.7.8-pico-gym/code19 is installed and hash/version verified on the phone. A fresh verified backup preceded installation; training JSON, all original media, non-credential settings and connected-account status were preserved. Two isolated native icon/equipment-correction tests passed. The mint Recents task-card icon was visually verified; the exact earlier app-list overlay and user acceptance remain pending. Phone released. See [release 0.7.8](docs/release-0.7.8.md). Drive was not updated.

Publication verified 30 December 2026: current source/documents are on GitHub main (source commit c20afee). Repository visibility is now verified public after the owner completed the settings change. See docs/github-publication.md.

Updated 2026-12-30. Current product name: Pico:Gym; Android package com.petegym.companion retained.

## Current source and delivered APK

Current source contains the Pico:Gym rename and the 5 December equipment-link repair, including a units dialog that identifies the selected exercise, actual equipment and shared links. Correct equipment can select or atomically register separate equipment; updating a saved routine is an explicit option. Checked entries cannot move; typed loads cannot silently change units. Old equipment associations stay available to historical snapshots.

Latest installed update: **0.7.8-pico-gym/code19**, SHA256 c9b954e9d364f3c5d484359c68edd7ac4cbe99782ca9a58804324e6262c1f8d0. [Release notes](docs/release-0.7.8.md). All 86 feedback IDs remain in docs/feedback-queue.json.

Latest completed source checkpoint before rename: 188 core tests passed; app/native-test compilation and lint passed (0 errors/30 warnings). Rename source checks completed on 30 December 2026: 188 core tests passed, 13 Node checks passed, app/native-test Kotlin compilation passed, icon build guard passed, lint 0 errors/30 warnings and whitespace checks passed. Native tests were compiled, not executed. No APK, phone access or production mutation. Native tests were compiled, not executed. No new device/live-model/visual acceptance or production mutation. User's bad equipment link origin remains unknown; the repair is explicit rather than an automatic data migration.

## Remaining work — stable original numbering

1. Camera capture: ON HOLD.
2. AI creation: real-gym suitability and acceptance. Existing-workout editing is Phase 2. Trace the origin of incorrect movement/equipment links if new evidence becomes available.
3. Cardio: elliptical duration and screenshot references implemented; device/live-model acceptance pending. Broader cardio remains FUTURE PHASE.
4. Photos: multifunction breadth, repeated-unit/rack grouping, overlap/similar-machine matching and actual-media interruptions/acceptance. Enumeration is not guaranteed exhaustive.
5. Finish/reporting: further real-media/report cases beyond synthetic checks.
6. Rest/reminders: deep idle, reboot, DND, audio and notification acceptance.
7. Workout usability: device acceptance of filters, reminders, selected setup, Ask AI, validation and equipment-link correction while preserving data.
8. UI/release: exact OEM Recents app-list icon, launcher/task identity, Pico:Gym label, Finish dialog sizes, keyboard/gestures and installation/version confirmation. The icon guard cannot prove OEM acceptance.
9. Audit: critical-path checks do not constitute complete system certification.

## Publication and next action

Pete requested all current source/documentation published and the existing GitHub repository made public. [Publication record](docs/github-publication.md) tracks verified remote/visibility state. Source publication excludes local private inputs and generated binaries. No APK or phone action is authorized by that request. The explicitly requested 0.7.8 direct update is complete. Next is user acceptance, including the exact earlier app-list overlay; coordinate any future phone window and obtain a fresh verified backup before data-risk work.

Preserve Pump and all other user data. [Production policy](DATA_PRESERVATION_POLICY.json) remains authoritative; phone-local atomic saves and one-way reports remain the design. [Canonical handoff](NEXT_SESSION_HANDOVER.md).
