> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Native baseline validation

Validated locally on Windows 11, 22 November 2026 (Asia/Bangkok). This validates a starter Android application, not the completed gym workflow.

- Portable Temurin JDK 21.0.13.1+2 and Google command-line tools 15859902 installed under .tooling; both downloaded archives matched pinned SHA-256 checksums. SDK platform 36, build-tools 36.0.0 and platform-tools installed; toolchain manifest independently reopened.
- Gradle 8.13 distribution checksum verified by wrapper. AGP 8.11.1, Kotlin/Compose compiler 2.2.21, Compose BOM 2025.11.01. JVM target 17; Android min 26, target/compile 36.
- scripts/build-android.ps1 completed successfully: :core:test, :app:assembleDebug, :app:assembleDebugAndroidTest, :app:lintDebug. Final run took 1m15s; 75 tasks, 11 executed and 64 up-to-date.
- Eight JVM date-boundary tests passed with no failures/errors. Four Compose instrumentation scenarios compiled into a test APK; they have not run on an Android device.
- Android lint: 0 errors, 6 warnings (tool/dependency version suggestions, backup extraction rules, missing final icon). Reports are in android/app/build/reports/lint-results-debug.xml and its HTML/text siblings; this is not release readiness.
- Application APK: android/app/build/outputs/apk/debug/app-debug.apk. SHA-256: 112b062bc5c96b0728cdb004eb21e69894d356b51e3c068ff71d240b2c8f7e4b. Android apksigner verification passed. This is a debug-signed development build.
- Test APK: android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk.
- Full logs: artifacts/baseline-build.log (initial configuration failure), artifacts/baseline-build-retry.log (theme lint failure), artifacts/baseline-build-final.log (successful run).

Resolved issues: resumable fixed-size download chunks completed stalled tool transfers; removed deprecated ANDROID_PREFS_ROOT injection alongside ANDROID_USER_HOME; removed an unnecessary API27 theme attribute from base API26 resources. Build scripts restore process environment changes and keep tooling/caches in this project.

No S24 Ultra installation, visual/accessibility validation, actual Syncthing receiver check, native five-second warning, production portable store, exact-machine history workflow or authorized AI request has been demonstrated. The earlier 11 desktop protocol tests remain separate feasibility evidence. All 26 end-to-end application acceptance scenarios remain pending.

Reproduce from project root with scripts/setup-android-toolchain.ps1, then scripts/build-android.ps1. Preserve the downloaded tools/cache for subsequent builds. No remote repository or publishing was configured.
