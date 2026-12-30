> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Large-photo import — 1 December 2026

Implemented in local source after Pete confirmed High. Documentation/handoff updates were then authorized by Pete's Go response to the Medium checkpoint. No setting change is claimed by the agent.

## Behavior

The production gallery path no longer rejects originals at 20 MiB. Exact gallery bytes are staged in cache using a 64 KiB buffer, decoded at preview resolution for validation, then copied atomically into private media and independently checksum-verified before saving training JSON. Staging files are removed when the operation returns. A 512 MiB per-original safeguard and existing 250-million-pixel header bound remain; this is not an unlimited-file-size promise.

Previews and target/reference AI images decode from saved files rather than whole-original byte arrays. Preview long edge stays at 2048 pixels; AI long edge stays at 1600 with the existing oriented, metadata-free JPEG derivative. Originals are not resampled. Report export/restore and original-media checksums also use streams. Schema, file names and hash-addressed original identities are unchanged. The old small in-memory compatibility APIs retain their 20 MiB guard; production gallery/preview/AI/report paths do not use them.

An unreadable or unsupported gallery selection is skipped, with its one-based selection number in a bounded summary, and later selections are attempted. Cache/output/private-media/metadata-save failures stop the remaining work and retain earlier durable imports. A failure must not be represented as successful import or silently discard saved records. Preserve every gym's data, including newly created gyms, as well as protected Pump identities.

## Verification

169 core tests and 12 Node checks passed (10 report-reader and 2 production-data-policy checks). App and native-test Kotlin compilation passed; lint passed with 0 errors/30 warnings. The new core regressions cover a streamed original above 20 MiB, hash compatibility, byte limits and corruption rejection through report streaming. Android regressions cover a padded JPEG above 20 MiB, orientation/AI sizing/exact-original hashes, interrupted original writes, and a bad selection between valid imports. Android tests compiled but were NOT executed. Real camera/200 MP format, large-photo report/restore and phone memory/visual acceptance remain pending.

Local evidence: artifacts/large-photo-import-validation-2026-12-01.json and artifacts/large-photo-import-checks-2026-12-01.log. These private local artifacts are excluded from GitHub. No phone/ADB access, production mutation, live AI request, APK build/upload, source commit or push occurred in this fix phase. Delivered APK 0.7.5/code16 remains unchanged and does NOT contain the fix.

## Next

Source work and this local record update are complete. Commit/push or APK delivery only when requested. The next requested APK must use a higher version/code than 0.7.5/code16. Coordinate phone access and independently verify a fresh recoverable training JSON/originals backup before installation or other data-risk work. Do not infer that the delivered APK was installed. GitHub public-visibility change separately awaits Pete's email verification; it has not been verified public.
