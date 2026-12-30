# Pico:Gym — current handoff

Publication verified 30 December 2026: current source/documents are on GitHub main (source commit c20afee). Repository visibility remains private; owner action in GitHub settings is needed because browser control is unsupported. See docs/github-publication.md.

Updated 2026-12-30. Workspace/execution host: local Windows, C:\Data\Applications\Gym. Canonical handoff is this file; HANDOFF.md routes here. Read AGENTS.md and both exact local governance files before substantive continuation, then PROJECT_STATUS.md and DATA_PRESERVATION_POLICY.json. No delegated agents are authorized. Current rename/publication request authorizes source/doc publication and public visibility, but not a new APK or phone work.

## Current objective and state

Rename application to Pico:Gym, refresh all current documentation, publish all accumulated local source changes to cyclicredundancymachine/Gym and make it public. Repository URL/workspace path and Android package com.petegym.companion are retained. Product labels/connection text changed; account storage and training format are retained. See docs/pico-gym-rename.md and docs/github-publication.md for verification.

All December source edits were preserved: streamed large-photo import, accurate queue status, elliptical time/results, unit correction, Recents raster artwork/build guard and safe equipment-link repair. The link repair was completed on High with 188 core tests and app/native-test/lint checks passing; earlier prompt text saying awaiting High is superseded. User has not established whether the wrong link originated from AI or Add exercise. Do not infer phone records from names or rewrite history.

Latest delivered APK is 0.7.7-recents-icon/code18, former Gym Companion name; SHA256 0d2c34abc8a7eff7bf07c70a6501b38ba95f35ef9d84973c57b0a202df60ec75. The rename and equipment-link repair are not in it. Last independently installed/hash-tested version was 0.7.2; user later showed 0.7.3. Native compilation is not device execution. Exact OEM Recents acceptance remains pending.

## Tooling and checks

Use cmd.exe with login:false to avoid slow PowerShell profiles. JDK21/SDK36/Gradle caches live under .tooling (ignored). Source tasks: :core:test :app:compileDebugKotlin :app:compileDebugAndroidTestKotlin :app:lintDebug. Node: node --test scripts/read-gym-folder.test.mjs scripts/phone-data-policy.test.cjs. scripts/build-android.ps1 defaults package APKs; do not use defaults without a build request. Gradle preBuild verifies icon raster/vector consistency and package/round/activity bindings via scripts/RenderGymIcon.java. Do not bypass it.

Rename source checks completed on 30 December 2026: 188 core tests passed, 13 Node checks passed, app/native-test Kotlin compilation passed, icon build guard passed, lint 0 errors/30 warnings and whitespace checks passed. Native tests were compiled, not executed. No APK, phone access or production mutation.

## Protection and boundaries

Preserve every user-entered record and original media. Pump identity and historical protection/backup evidence are in DATA_PRESERVATION_POLICY.json; old sample flags do not permit disposal. Phone is released. Coordinate any new phone window and independently verify a fresh complete recoverable JSON/original-media backup before installation/data-risk work; credentials are excluded. Never reset/uninstall/downgrade to solve an icon or linking problem. Phone-local atomic JSON is live authority; shared folder is a one-way report destination.

Camera is on hold; broader cardio future; elliptical specifically in scope; AI editing existing workouts Phase 2. Retain all stable feedback IDs and nine-item list in PROJECT_STATUS.md. Public repository excludes artifacts, tooling, screenshots, user data and keys. Existing debug update certificate: 6270de127d789e70a25897d620ed64198b90ef580488b19b836df97388b68140; private signing material is not published.

## Next

Refresh git status/remote and publication verification before claiming completed upload or public visibility. Preserve newer user edits. If GitHub demands identity verification, ask Pete to complete that browser step; source publication can proceed independently. Do not re-request already authorized public visibility. Next requested APK must use a higher code than18 and show Pico:Gym. No background checks remain once this request is complete. Future handoffs should update this canonical file and give a complete continuation prompt in chat when a handoff is requested.
