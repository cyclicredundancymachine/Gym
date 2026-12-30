> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Save performance validation

23 November 2026, Asia/Bangkok. Pete reported very slow saving and explicitly confirmed High for diagnosis. He subsequently confirmed Medium for these notes. Future model/reasoning-switch requests must be IN ALL CAPS, as recorded in AGENTS.md.

## Measured bottleneck and change

Every controller edit still queues a complete snapshot. PortableStore.save performs a full preflight load and a full final readback load. Previously, each load read and hashed every photo again for every historical snapshot referencing it. The receiver directory contained108 commit files when counted read-only; this is context, not a device timing measurement.

PortableStore.load now remembers successful MediaRef verification only within that one scan. Each referenced filename and expected digest is still validated; a shared original is read/hash-checked once per scan. The set is recreated on every load. Proposed-snapshot media verification remains separate, and final publication readback uses a new scan. No long-lived media cache was introduced.

Snapshot and marker checksums, schema/domain validation, full history traversal, ancestor/writer continuity, expected-head checks, conflict detection, immutable publication and independent final readback remain in place. No schema or file-format change, queue batching, authority change, pruning or data migration was made.

## Synthetic provider-I/O evidence

A counting FolderAccess fixture used one synthetic1MiB byte array shared across historical revisions. These are counted provider reads/bytes, not phone elapsed times.

| Prior revisions | Photo reads before | Photo reads after | Photo bytes before | Photo bytes after |
| --- | --- | --- | --- | --- |
| 1 | 4 | 3 | 4 MiB | 3 MiB |
| 8 | 18 | 3 | 18 MiB | 3 MiB |
| 24 | 50 | 3 | 50 MiB | 3 MiB |

At24 revisions, photo I/O fell94%. This does not establish a94% reduction in total save time. A standalone full load now reads the shared original once, independent of fixture history length.

70 JVM tests passed with0 failures/errors/skips, including four new performance/integrity checks. New checks cover bounded media reads as history grows, corruption between separate loads, corruption during publication caught by final readback, and incompatible expected digests not hidden by deduplication. Existing tests retain coverage of interrupted publication, corrupt snapshots, missing ancestors, reordered delivery, stale heads and conflicting branches. App/test APK builds and lint passed (0 errors/26 warnings). Instrumentation was compiled, not run on a device.

Evidence: artifacts/save-performance-baseline.log, save-performance-baseline-results.json, save-performance-build.log and save-performance-validation.json. The baseline was measured before changing PortableStore; the full suite then measured the changed implementation. Prior independent Node reader tests were not rerun because reader code and format were unchanged.

## Current build and remaining work

Latest APK SHA256 `ee611e06a9864e3c755aa0a6d83e0ee9abb24fd0f15cdf95212bf18b8205a24b`, including reference GUI and earlier timer fixes, is now installed in place. See the installation verification below; the earlier installed build was `ed974ae0e823b26c8023bd276fe5104eef86d5bbf67668f70a44ad286125bcd0`. Phone control remains released. No ADB, inference, receiver writes, settings changes or user-data changes occurred.

History metadata is still scanned twice per save and individual edits still queue snapshots. Actual phone latency remains unmeasured. When Pete explicitly makes the phone available, install in place preserving app data, measure saving with the current data, review the reference GUI at normal/large text, and complete the deferred timer checks and synthetic-draft cleanup. If saving remains slow, measure metadata/provider costs and queued-edit volume before selecting further changes. Do not call the overall slow-save issue resolved from synthetic byte counts alone.

## In-place installation verified

Pete plugged in the phone and explicitly authorized installation. Installed APK SHA256 ee611e06a9864e3c755aa0a6d83e0ee9abb24fd0f15cdf95212bf18b8205a24b matches the local build. adb install -r succeeded without clearing app data; the working-folder preference checksum matched before/after. Gym Companion launched in the foreground and its app-only sanitized status showed Saved to working folder, no pending save/loading/read-only state and no visible save/open error. Navigation labels were present. Evidence: artifacts/save-performance-install.json and artifacts/save-performance-installed-ui.json.

No taps, training edits, inference, account inspection or device-setting changes were made. The UI read did not show a synthetic routine/draft, so this check does not establish its current presence or cleanup; do not infer that the installer removed it. Real save elapsed time and visual/accessibility acceptance remain unmeasured. PHONE CONTROL IS RELEASED.

Next: Pete reviews the updated GUI and observes save responsiveness during normal use. If saving still stalls, capture a bounded reproducible delay before further optimization. Deferred timer validation and any remaining synthetic-draft cleanup need a separately coordinated device session.

## Later feedback checkpoint

The latest combined uninstalled build, all seven Gym-page requests, private gym-navigation preference,343-entry catalogue, icon and Gym Companion branding are documented in [23 November feedback](feedback-2026-11-23.md). Earlier hashes and device results above belong to their historical checkpoints. Phone control remains released.
