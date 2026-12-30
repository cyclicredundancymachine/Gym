# Pico:Gym 0.7.8 — 30 December 2026

**0.7.8-pico-gym (build 19)** was built and installed directly on the connected phone with Pete's authorization. Settings version and installed APK hash were independently verified. Android package com.petegym.companion and the existing signing certificate are retained.

This update includes the Pico:Gym product name, equipment-link correction, clearer exercise/equipment unit dialog and all earlier photo, elliptical and icon fixes. It replaces the independently observed 0.7.6/code17 installation. Delivery of 0.7.7 had not established installation.

APK SHA256: c9b954e9d364f3c5d484359c68edd7ac4cbe99782ca9a58804324e6262c1f8d0. Signing certificate SHA256: 6270de127d789e70a25897d620ed64198b90ef580488b19b836df97388b68140. The packaged label is Pico:Gym; all ten packaged bitmap variants matched corrected source artwork pixel-for-pixel.

A fresh recoverable phone-local training JSON/original-media backup was independently verified before the in-place installation. Complete training JSON, all original media and non-credential app settings matched the backup both after installation and after testing. The connected-account status was retained. Credential storage was not copied or read by the backup scripts. Existing production equipment links were not automatically edited.

Verification: build/core task, app/native-test compilation, icon guard and lint passed (188 core checkpoint; lint 0 errors/30 warnings). Two isolated native regressions ran and passed: PackageIconTest and WorkoutEquipmentTest#latUnitsIdentifySharedCalfLinkAndCorrectionRegistersSeparateEquipment. The latter exercised the shared calf/lat link, units dialog and separate equipment/routine correction using synthetic storage. These results do not imply execution of all other native tests.

The real Recents task card visibly displayed the mint icon. The exact OEM Recents app-list overlay originally reported by Pete remains separately unverified, and user acceptance remains pending. No live AI analysis was exercised. The phone was returned to the normal app screen and released after final data checks.

This was a direct phone update. The established Drive file was not replaced; it still refers to the prior separately delivered release. Local APK, screenshots, full backups and device logs remain excluded from GitHub. Local evidence: artifacts/pico-078-install.json, artifacts/pico-078-native-tests.log and artifacts/apk-078-build-2026-12-30.log.

Next: Pete can use Correct equipment to explicitly repair a wrong existing link and choose whether to update its saved routine. Confirm the name and icon in the exact earlier app-list overlay. Coordinate any later agent phone access and obtain a fresh backup before further data-risk work. No further APK build/upload without a request.
