# Project status

Updated 30 November 2026. This is the current source/release checkpoint. Dated validation notes are historical evidence, not current instructions.

Latest delivered Android release: **0.7.5-workout-usability (build 16)**, 29 November 2026. SHA256: e532e735a9e63a4194e4890ad6f396766b15a2de314a8b9d2974d63c1d201930. [APK download](https://drive.google.com/file/d/1zw5vaAhS2qraUZdy-DejRzx7S51O747e/view?usp=drivesdk). Build, app/native-test compilation and lint passed (0 errors/32 warnings). Latest core checkpoint: 166 passing tests; independent report-reader checkpoint: 10 passing tests. Native regressions for the latest changes compiled but were not executed. Delivery does not establish installation or user acceptance. Last independently hash/device-tested install: 0.7.2/code13; Pete later supplied Android App info showing 0.7.3. No independent installation/device verification of 0.7.5.

## Implemented in delivered 0.7.5

- Gym/equipment inventory with stable physical-machine identities, locations and original photos.
- Routines and active workouts with separate movement histories, load/reps/set logging, previous results, rest timers and reminders.
- Full exercise search, body/category filters and optional confirmed availability in the current gym.
- Persistent equipment reminders and selected-exercise setup disclosure.
- Gallery imports without the previous five-photo app cap; compact equipment review, opt-in multifunction movements, reanalysis and explicit cross-photo linking.
- Connected ChatGPT account discovery/planning and answer-only questions during workouts; editor retention and 24-hour request history.
- Installed-version label in Settings, field-local validation and compact Finish choices.

## Verification boundaries

Latest checks are recorded locally in artifacts/apk-075-release-2026-11-29.json and the preceding validation JSON/logs. Local evidence, APKs, screenshots and backups are deliberately excluded from GitHub. Lint has 32 existing warnings and no errors. No phone access, production mutation or new native/device/live-model acceptance occurred during the latest source/build phases. Remote Drive filename/size/sharing were read back; independent raw-download checksum verification was unavailable.

## Remaining work — stable original numbering

1. Camera capture: ON HOLD.
2. AI creation: broader real-gym suitability/acceptance. Existing-workout AI editing is Phase 2.
3. Cardio/duration logging: FUTURE PHASE.
4. Photos: real multifunction breadth, repeated-unit/rack grouping, overlap/similar-machine matching, actual-media interruptions and visual acceptance. Model enumeration is not guaranteed exhaustive.
5. Finish reporting: additional real-media/report cases beyond synthetic verification.
6. Rest/reminders: deep idle/reboot/DND/audio/notification behavior and user acceptance.
7. Workout usability: device acceptance of filters, reminders, selected setup, Ask AI and local validation; preserve sets/history.
8. UI/release: Finish dialog at phone sizes/larger text, keyboard/gestures and installation/version confirmation.
9. Audit: documented critical-path checks do not constitute complete system certification.

## Next action and repository

Documentation has been consolidated; the private [GitHub repository](https://github.com/cyclicredundancymachine/Gym) has been created at Pete's explicit request. The initial source commit 5f53c877a4a269a8c393355a137fbc603b7817ba was pushed and independently matched to remote main; private visibility was verified through GitHub. See docs/github-publication.md. No APK or phone task is authorized by that publication request. After publication, the next product work is coordinated device/real-photo acceptance or concrete new feedback.

Production training data is non-disposable. Read [DATA_PRESERVATION_POLICY.json](DATA_PRESERVATION_POLICY.json) before phone work. Preserve Pump and every associated machine, original photo, routine, workout, set and draft. No reset, uninstall, downgrade or destructive replacement without fresh specific authorization. Phone access is released: coordinate a new window and independently verify a fresh recoverable training JSON/original-media backup before installation or other data-risk operations. Exclude credential storage from backups.

Phone-local atomic saves are authoritative. Shared folders are one-way desktop/web report copies after Finish or a manual update; synchronization must not block input. No automatic APK builds/uploads: each requires Pete's explicit request. Camera capture is on hold, cardio/duration logging is a future phase, and AI editing existing workouts is Phase 2.
