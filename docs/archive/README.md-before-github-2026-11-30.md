> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Cycling Gym Companion

Personal Android project for cycling-supporting gym training. This is a working name.

The implementation starts fresh in Kotlin/Jetpack Compose. The authoritative baseline is the handover in Cycling_Gym_Companion; current progress and the exact next task are in PROJECT_STATUS.md. The repository comparison and architecture decision are under docs. No candidate application code or instructional media was copied.

## Local development

Windows tooling is installed per project under .tooling, with process-only environment changes. Run from PowerShell in the project root:

    ./scripts/setup-android-toolchain.ps1
    ./scripts/build-android.ps1
    node --test spikes/portable-store/store.test.mjs

The native source lives under android with app and core modules. Default build tasks run JVM core tests, assemble debug application and instrumentation-test APKs, and run Android lint. Compiling instrumentation tests does not mean they ran on a device. Build outputs and downloaded tools are ignored by Git. No remote repository or deployment is configured.

The portable-store spike is an executable design experiment, not production Android storage. Its README states the validation limits. Shared-folder authority, exact-machine history, screen-off warnings and supported AI authorization require the native work described in docs. No API spending or paid fallback is enabled.

The version 0.2.0-workflow build now implements the first manual gym/machine/routine/set-logging flow and native SAF metadata adapter. Host validation: 34 JVM tests pass, debug app/test APKs build and lint has zero errors. Phone validation is pending. See docs/workflow-validation.md, docs/portable-format-v1.md and docs/workflow-phone-check.md. scripts/read-gym-folder.mjs independently validates a received native metadata folder; the earlier spikes/portable-store reader targets a separate experimental format.

No new pictures should be generated or shown without Pete's request. Keep all credentials outside the synchronized training folder and source control. Preserve original handover files, exact-machine identities, routine/session separation and archived history.
