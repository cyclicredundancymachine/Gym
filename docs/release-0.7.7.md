> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Release 0.7.7 — 2 December 2026

[Download APK 0.7.7-recents-icon (build 18)](https://drive.google.com/file/d/1zw5vaAhS2qraUZdy-DejRzx7S51O747e/view?usp=drivesdk)

Settings should show **Version 0.7.7-recents-icon (build 18)**.

Includes all 0.7.6 changes plus the Recents package-icon source correction: all ten raster variants use the mint theme, application/round references use raster resources, and activity/task icons retain matching adaptive artwork. The Gradle preBuild guard rejects stale artwork or incorrect manifest bindings. See [recurrence and prevention record](recents-icon-regression-2026-12-02.md).

Packaged manifest version and existing update signing certificate verified. All ten packaged PNGs independently decoded and matched the corrected source artwork pixel-for-pixel. APK size: 11,693,350 bytes. SHA256: 0d2c34abc8a7eff7bf07c70a6501b38ba95f35ef9d84973c57b0a202df60ec75. Signing certificate SHA256: 6270de127d789e70a25897d620ed64198b90ef580488b19b836df97388b68140.

Build/core test task, app/native-test compilation, icon guard and lint passed. Current core checkpoint: 183 tests; lint 0 errors/30 warnings. Native tests compiled but were not executed. Drive filename/size and existing worldedi.com reader sharing verified; remote byte checksum not verified. No phone access, installation, production mutation or exact Recents/device acceptance occurred. Source remains uncommitted/unpushed.

Next: user installation, Settings version confirmation and observation of the exact Recents app-list overlay. Agent device access requires a coordinated window and a fresh verified recoverable training JSON/original-media backup before installation/data-risk work. Do not reset or uninstall production to clear icon caches. No further APK builds/uploads without a new request. Local release evidence is in artifacts/apk-077-release-2026-12-02.json and artifacts/apk-077-build-2026-12-02.log.
