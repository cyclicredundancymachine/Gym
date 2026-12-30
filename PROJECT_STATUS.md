# Pico:Gym — project status

Publication verified 30 December 2026: current source/documents are on GitHub main (source commit c20afee). Repository visibility remains private; owner action in GitHub settings is needed because browser control is unsupported. See docs/github-publication.md.

Updated 2026-12-30. Current product name: Pico:Gym; Android package com.petegym.companion retained.

## Current source and delivered APK

Current source contains the Pico:Gym rename and the 5 December equipment-link repair, including a units dialog that identifies the selected exercise, actual equipment and shared links. Correct equipment can select or atomically register separate equipment; updating a saved routine is an explicit option. Checked entries cannot move; typed loads cannot silently change units. Old equipment associations stay available to historical snapshots.

Latest delivered APK: **0.7.7-recents-icon/code18**, SHA256 0d2c34abc8a7eff7bf07c70a6501b38ba95f35ef9d84973c57b0a202df60ec75. [Release notes](docs/release-0.7.7.md). This APK predates the equipment-link repair and rename. No rename APK built. See [README](README.md) for implemented features and [full feedback queue](docs/feedback-queue.json) for stable IDs.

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

Pete requested all current source/documentation published and the existing GitHub repository made public. [Publication record](docs/github-publication.md) tracks verified remote/visibility state. Source publication excludes local private inputs and generated binaries. No APK or phone action is authorized by that request. Next product step after publication is an explicitly requested higher-version APK or coordinated acceptance; a fresh verified backup is required before data-risk phone work.

Preserve Pump and all other user data. [Production policy](DATA_PRESERVATION_POLICY.json) remains authoritative; phone-local atomic saves and one-way reports remain the design. [Canonical handoff](NEXT_SESSION_HANDOVER.md).
