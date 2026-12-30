> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Release 0.7.5 — 29 November 2026

Latest delivered Android release: **0.7.5-workout-usability (build 16)**, 29 November 2026. SHA256: e532e735a9e63a4194e4890ad6f396766b15a2de314a8b9d2974d63c1d201930. [APK download](https://drive.google.com/file/d/1zw5vaAhS2qraUZdy-DejRzx7S51O747e/view?usp=drivesdk). Build, app/native-test compilation and lint passed (0 errors/32 warnings). Latest core checkpoint: 166 passing tests; independent report-reader checkpoint: 10 passing tests. Native regressions for the latest changes compiled but were not executed. Delivery does not establish installation or user acceptance. Last independently hash/device-tested install: 0.7.2/code13; Pete later supplied Android App info showing 0.7.3. No independent installation/device verification of 0.7.5.

## Included changes

- Gym/equipment inventory with stable physical-machine identities, locations and original photos.
- Routines and active workouts with separate movement histories, load/reps/set logging, previous results, rest timers and reminders.
- Full exercise search, body/category filters and optional confirmed availability in the current gym.
- Persistent equipment reminders and selected-exercise setup disclosure.
- Gallery imports without the previous five-photo app cap; compact equipment review, opt-in multifunction movements, reanalysis and explicit cross-photo linking.
- Connected ChatGPT account discovery/planning and answer-only questions during workouts; editor retention and 24-hour request history.
- Installed-version label in Settings, field-local validation and compact Finish choices.

No production data reset, phone installation or live AI/device acceptance was performed for this release. Signing certificate matches the established update identity. Check Settings after installation for Version 0.7.5-workout-usability (build 16). Source builds on another machine may use a different debug key; signing material is intentionally local-only.
