> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Architecture decision 001: focused native Android project

Decided 22 November 2026 (Asia/Bangkok).

Decision: start a native Kotlin Android application from scratch, with Jetpack Compose for the approved responsive UI, a separately testable domain module, and native adapters for SAF, timers, notifications and supported AI authorization. Pete explicitly authorized starting from scratch when an existing base is unsuitable. No upstream source or media has been copied.

Reason: each assessed candidate needs substantial changes to physical-machine identity and authoritative shared-folder storage. Replacing these core boundaries while preserving an unrelated application's behavior adds compatibility work. The strongest objection is the cost of rebuilding mature workout inputs/accessibility. Keep the first slice small and require real build/device evidence before expanding it. See repository-assessment.md for pinned sources, licenses and comparison.

Preserve the approved product requirements and screen interactions. Exercise, exact physical equipment, saved routine and session remain separate identities. Completed results retain historical units/context. Skip does not change routine membership or last-used history. Archive preserves IDs and completed results. No substantial history screen, new pictures or instructional assets are authorized by this decision.

The selected shared folder remains authoritative for durable data and original photos. Immutable snapshots/media with validated parent-linked commits are the initial protocol candidate. The desktop spike passes 11 tests, but SAF provider semantics and real Syncthing receiver readback remain unproven. Do not promote the generic prototype record shape to the final schema.

Use native deadline-based rest timing and a visible notification. The foreground-service/power strategy remains provisional pending Samsung device tests; Android alarm throttling and Doze are material limits. No claim that screen-off five-second audio works yet. See android-feasibility.md.

Use the documented ChatGPT-plan direct sign-in route first, with app-specific registration, loopback/PKCE and private credentials. Android callback, account admission and image plus structured response require a real authorized test. No paid fallback is selected. See ai-authentication-feasibility.md.

Validation: the live Requirements, Screens, Acceptance, Data model, Decisions and Open decisions tabs matched the package snapshot cell-for-cell on 22 November 2026. The local read-only snapshot is live-requirements-2026-11-22.json. No live workbook content was edited. All 26 application acceptance scenarios remain pending implementation/device evidence.

Next boundary: High reasoning for isolated JDK/Android SDK setup, native project/build configuration, reproducible baseline APK and test harness. Then Ultra for production domain/persistence invariants and the difficult native timer/authentication proofs. No Java, Android SDK or adb was found on PATH or in the checked conventional installation locations; broader installation discovery was not performed. No APK or Android test has been produced.
