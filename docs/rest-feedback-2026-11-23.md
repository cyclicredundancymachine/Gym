> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Compact UI and rest-interaction update

23 November 2026, Asia/Bangkok. Medium confirmed; Pete explicitly said ready for installation. Installed APK SHA256 3e384d7425865b607a61f3e96e249a44840c29803eff1d78b373d84d079a8b4f. In-place install preserved the working-folder preference checksum; pre-install saved state checked. No training edits or inference were performed. PHONE CONTROL IS RELEASED.

## Included changes

Includes the preceding compact Material source changes: smaller type/spacing, underline-style equipment fields without surrounding boxes, removed example/reminder text and extra Workout headings, refined form buttons, functioning private available-time preference with presets/custom1–1440 minutes. This is now installed code; the earlier image was only a proposal. Exact generated-image pixel matching is not claimed.

1. Unique five-second warning: independently synthesized0.92-second ascending three-tone WAV, packaged in res/raw/rest_warning.wav. New stable resource-name sound URI and notification channel v2 are needed because Android retains existing channel sounds. Migration carries prior channel importance/blocking and vibration/light settings; volume/DND still apply. No alarm-clock mode or power exemption. Actual new sound has not yet been heard/validated on the phone.
2. Rest clears on focus into a different set's load/reps, tapping another exercise card/location link, or Add set. The original rest source's own controls do not cancel it. Add set clears rest atomically with the set addition. Training/checked state is otherwise unchanged. Paused rests are also cleared when moving on. Stopping the service removes the old warning notification.
3. Checkbox has a56dp parent tap target with a single accessible checkbox action and centered visual checkbox. All input/persistence validation still applies; this does not bypass read-only protection.
4. Routine Saved to working folder/ready success text remains debug-only. Release builds still show opening/importing/saving/unconfigured/read-only states as applicable, and save errors remain displayed. Release UI was not executed on-device.
5. Active workout header is one compact row: gym, elapsed time, Finish and Settings. Removed visible Workout time label while retaining spoken elapsed-time semantics; no duplicate gym-selector/header row. No animated collapse behavior was added.

## Verification

79 JVM tests passed,0 failures/errors/skips. New rest tests cover moving to another set/exercise without changing training, plus source/invalid target preservation. Existing deadline, warning deduplication, recovery, persistence/corruption and catalogue checks passed. App/test APK builds and lint passed (0 errors/32 warnings), artifacts/rest-interaction-build.log. The preceding two available-time UI tests compiled but were not executed on the phone. Build checks are distinct from native audio/interaction proof.

Post-install app-only UI read confirmed Saved to working folder, no storage error, Finish visible and old Workout time label absent. Evidence: artifacts/rest-interaction-install.json and rest-update-ui-validation.json. No automated functional training test was run in this installation; user-led checks are preferred to reduce tokens. Existing recovery/setup and isolated synthetic set proof remain in docs/recovery-setup-compact-2026-11-23.md.

## Next

Pete checks checkbox ease, rest cancellation on next-set focus/Add set/another exercise, new cue via Settings Test10s rest, compact form/home and available-time chooser. Audio respects phone notification volume and DND. Report exact remaining error/behavior; no background/device work is active. If save latency returns, measure before broader persistence changes. Old missing-media dataset remains archived, not reintroduced.
