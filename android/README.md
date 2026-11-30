# Native Android application

Current application: Gym Companion, package com.petegym.companion. Updated 30 November 2026. See [root status](../PROJECT_STATUS.md) for release/test limits.

## Modules

- app: Compose UI, controller, protected connected-account authorization, Android storage/media and workout services.
- core: Kotlin/JVM domain, exercise catalogue, photo candidates/matching, workout planning/questions, set validation, atomic/portable storage and regression tests.

## Toolchain

| Component | Pinned version |
| --- | --- |
| Gradle | 8.13 |
| Android Gradle Plugin | 8.11.1 |
| Kotlin/Compose compiler | 2.2.21 |
| Compose BOM | 2025.11.01 |
| Activity Compose | 1.11.0 |
| Compile/target SDK and build tools | 36 / 36.0.0 |
| Minimum SDK | 26 |
| Local Gradle JDK | 21 |
| Java/Kotlin bytecode | 17 |

Configure JAVA_HOME and ANDROID_HOME locally; local.properties, .tooling, Gradle caches and build outputs are ignored. Run from this directory:

```powershell
# Source checks; no APK packaging
.\gradlew.bat :core:test :app:compileDebugKotlin :app:compileDebugAndroidTestKotlin :app:lintDebug
# Only after an explicit APK request
.\gradlew.bat :app:assembleDebug
```

From the repository root, independent portable-report checks use:

```powershell
node --test scripts/read-gym-folder.test.mjs scripts/phone-data-policy.test.cjs
```

Device instrumentation requires APK installation and a coordinated device window; compilation alone is not execution. Follow ../AGENTS.md and ../DATA_PRESERVATION_POLICY.json. Do not run historical reset fixtures on production. New-checkout debug signing may differ from the production update certificate, which is 6270de127d789e70a25897d620ed64198b90ef580488b19b836df97388b68140. Existing signing material is intentionally not committed.

Schema 3 adds backward-compatible defaults for movement associations, exercise classification, per-exercise setups and equipment reminders. LiveTrainingStore/PrivateTrainingFiles own the live phone state; PortableStore/SafFolder publish report copies. Credentials remain separate and are never included in reports or backups.
