> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Reference GUI pass and slow-save report

23 November 2026, Asia/Bangkok. Phone-free work; Medium retained. Pete requested closer matching to the supplied reference pictures and reported that saving takes a very long time.

## Save performance — subsequent optimization

Pete confirmed High and the measured shared-photo verification bottleneck was optimized. The24-revision synthetic fixture fell from50 photo reads to3 per save, with fresh verification on every scan and unchanged recovery/conflict checks. All70 JVM tests and builds/lint passed. Actual phone save time remains unmeasured; metadata scans and per-edit snapshots remain. See [save performance validation](save-performance-validation.md) for evidence, latest local APK and remaining work. The GUI build evidence below describes its earlier checkpoint, retained in the newer combined build.

## GUI implemented locally

Reviewed the actual bundled home, active-workout and inventory PNGs, plus HANDOFF.md screen specifications. Added electric-blue accents, graphite surfaces, rounded shapes and stronger typography; native line icons replace letter-only tabs. Gym selection is a full-width outlined control. Active workouts show elapsed time and Finish in the header, routine/set progress, compact responsive machine/location/last-used metadata, reminder surfaces, previous results beside load/reps, green checked rows and a blue-bordered rest panel. Home has reference-style headings, routine cards and a clearly unavailable AI-planning action. No time limit is shown as the current fixed behavior; no unsupported duration setting is implied. Inventory includes name/exercise search and a notes card, retaining Pete's later name-only inventory preference.

No generated imagery, fictional training records, automatic AI requests or new dependency was added. Camera, cardio, planning and history remain deferred. This is a first reference-alignment pass, not visual acceptance or complete implementation of every reference control. Small-screen/large-text layouts, accessibility, input widths and photo flows require later device or faithful emulator review.

## Checks and handoff

Final app and instrumentation APK builds passed; lint 0 errors/26 warnings. Initial build passed, then a small UI change moved previous-result lookup outside individual set rows; final build covers the final source. See artifacts/reference-gui-build.log, artifacts/reference-gui-final-build.log and artifacts/reference-gui-validation.json. Domain/reader code is unchanged; prior66 JVM/5 reader tests were not rerun for presentation edits. Instrumentation APK build does not imply device tests ran.

Latest local APK SHA256 de48bd3ef8b316668441523fa784b22ac5b20f3d730d2a18686aff8685a1a532; NOT installed. Installed APK remains ed974ae0e823b26c8023bd276fe5104eef86d5bbf67668f70a44ad286125bcd0. Phone control remains released. No ADB, inference, receiver writes or settings changes were used. Retain existing records, connected session, pending photo proposal and synthetic draft until later explicitly authorized device cleanup.

## In-place installation verified

Pete plugged in the phone and explicitly authorized installation. Installed APK SHA256 ee611e06a9864e3c755aa0a6d83e0ee9abb24fd0f15cdf95212bf18b8205a24b matches the local build. adb install -r succeeded without clearing app data; the working-folder preference checksum matched before/after. Gym Companion launched in the foreground and its app-only sanitized status showed Saved to working folder, no pending save/loading/read-only state and no visible save/open error. Navigation labels were present. Evidence: artifacts/save-performance-install.json and artifacts/save-performance-installed-ui.json.

No taps, training edits, inference, account inspection or device-setting changes were made. The UI read did not show a synthetic routine/draft, so this check does not establish its current presence or cleanup; do not infer that the installer removed it. Real save elapsed time and visual/accessibility acceptance remain unmeasured. PHONE CONTROL IS RELEASED.

Next: Pete reviews the updated GUI and observes save responsiveness during normal use. If saving still stalls, capture a bounded reproducible delay before further optimization. Deferred timer validation and any remaining synthetic-draft cleanup need a separately coordinated device session.

## Later feedback checkpoint

The latest combined uninstalled build, all seven Gym-page requests, private gym-navigation preference,343-entry catalogue, icon and Gym Companion branding are documented in [23 November feedback](feedback-2026-11-23.md). Earlier hashes and device results above belong to their historical checkpoints. Phone control remains released.
