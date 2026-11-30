> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Native Android project

This is an early native application skeleton, using the working name Cycling Gym Companion. It contains three tabs, truthful empty states, a settings summary and a condition-note field whose instance state survives navigation/recreation. It does not yet create gyms, save workouts, select a shared folder, run timers, identify equipment or connect an AI account. No fixture gym or invented training history is shown.

## Modules and checks

- `app`: Jetpack Compose Android UI. `AppNavigationTest` has four device/emulator instrumentation tests for navigation, notes across tabs, activity recreation and returning from settings.
- `core`: Kotlin/JVM code without Android dependencies. `LastUsedDateFormatterTest` has eight JUnit tests linked to UI-03/AT-24: no history, absolute date plus elapsed local calendar days, midnight, UTC/local disagreement, DST, year boundary, leap day and a future record.

From this directory with JDK and Android SDK configured:

```powershell
.\gradlew.bat :core:test :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug
```

With a connected authorized test device/emulator:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Building the instrumentation APK does not mean the device tests passed. A launcher APK does not validate storage, native timers or AI authorization. Current executed results belong in the root project status/build evidence, not in this source scaffold description.

## Pinned build baseline

| Component | Version |
| --- | --- |
| Gradle | 8.13 |
| Android Gradle Plugin | 8.11.1 |
| Kotlin / Compose compiler plugin | 2.2.21 |
| Compose BOM | 2025.11.01 |
| Activity Compose | 1.11.0 |
| Compile / target SDK | 36 |
| Minimum SDK | 26 |
| Build tools | 36.0.0 |
| JDK for Gradle | 21 (minimum required by AGP: 17) |
| Java / Kotlin bytecode target | 17 |

The conservative AGP/Gradle/Kotlin intersection is intentional. [Kotlin's compatibility table](https://kotlinlang.org/docs/gradle-configure-project.html) lists Kotlin 2.2.20–2.2.21 as fully supporting Gradle through 8.14 and AGP through 8.11.1. [AGP 8.11's compatibility table](https://developer.android.com/build/releases/agp-8-11-0-release-notes) supports API 36, Gradle 8.13 and JDK 17. [Gradle's Java compatibility table](https://docs.gradle.org/current/userguide/compatibility.html) supports running on Java 21 from Gradle 8.5 onward. [Compose uses the Kotlin compiler plugin](https://developer.android.com/jetpack/androidx/releases/compose-kotlin) for Kotlin 2.0+.

Gradle wrapper scripts/JAR came from the official [`gradle/gradle` v8.13.0 tag](https://github.com/gradle/gradle/tree/v8.13.0/gradle/wrapper). The wrapper JAR was checked against the [official Gradle checksum list](https://gradle.org/release-checksums/):

```text
gradle-wrapper.jar: 81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f
gradle-8.13-bin.zip: 20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78
```

The distribution hash is enforced by `gradle-wrapper.properties`. Official wrapper scripts contain their upstream Apache 2.0 notices. No source or assets from openGym, Flex or LiftLog were included.
