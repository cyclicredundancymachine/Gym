# Pico:Gym Android application

Updated 2026-12-30. Package com.petegym.companion retained for update/data continuity. Product display name is Pico:Gym. Pico:Gym 0.7.8/code19 is now independently installed/version-verified, including the rename/equipment-link repair. Two targeted native tests passed; see release-0.7.8.md for scope. See [current status](../PROJECT_STATUS.md).

## Large originals (local source after 0.7.5)

PhotoMedia.stagePhoto streams original bytes to cache, then PrivateMediaFolder atomically installs a verified immutable original. Production decoding uses File overloads with bounded bitmap targets. FolderAccess.openRead/writeNewStream support report media; production Android implementations override the in-memory compatibility defaults. See [large-photo validation](../docs/large-photo-import-2026-12-01.md).

## Modules

Icon changes: run `java scripts/RenderGymIcon.java` from the repository root to refresh all package bitmap densities from current vectors. Gradle preBuild checks pixel consistency and manifest icon bindings automatically. See [Recents regression notes](../docs/recents-icon-regression-2026-12-02.md); launcher, task-card and OEM app-list acceptance remain separate.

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

Schema 3 uses additive defaults for movement associations, exercise classification, per-exercise setups, equipment reminders, duration rows/modes, saved target units and confirmed elliptical screenshot references. Legacy strength histories and entered drafts retain their representation. See the 2 December source note for migration and verification limits. LiveTrainingStore/PrivateTrainingFiles own the live phone state; PortableStore/SafFolder publish report copies. Credentials remain separate and are never included in reports or backups.
