> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

# Recents app-list icon recurrence — 2 December 2026

Pete's new screenshot shows the old blue Gym Companion icon in the OEM Recents app-list overlay. This is user-reported evidence that the requested color change is not visible on that surface. The screenshot alone does not establish the installed APK version or the cause. Do not mark the icon issue resolved.

The [24 November record](photo-analysis-icon-2026-11-24.md) already distinguished the package-icon consumer in this overlay from the launcher and task-card surfaces. It required observing this exact overlay before claiming resolution. The latest update visually inspected only a rendered vector and compiled resources; that did not satisfy the existing device acceptance requirement. This earlier requirement was missed in the latest icon pass.

Current source sets the application icon, roundIcon and activity icon to the adaptive ic_launcher resource. MainActivity also sets TaskDescription from ic_launcher. Density-specific ic_app/ic_app_round PNGs still contain the earlier artwork. The earlier candidate fix used those raster resources for package-icon consumers; the latest update changed application references to adaptive resources. Stale raster artwork and OEM icon caching/selection are investigation targets, not a confirmed diagnosis. No phone was accessed to reproduce this report.

## Required follow-through

1. Trace and update all package, round, activity, task and density-specific icon variants so no shipped path retains the old theme. Inspect the packaged resource references and artwork, not just source previews.
2. Preserve the earlier OEM/package-icon findings when choosing raster versus adaptive resources. Source cleanup can proceed locally without phone access.
3. In a coordinated phone window, verify installed version, then observe launcher, task card and this exact Recents app-list overlay separately. Do not reset or uninstall the production app to clear an icon cache. If data-risk work is needed, follow the fresh-backup policy.
4. Keep device verification and user acceptance pending until the reported surface is observed with the intended icon. Another APK build/upload requires an explicit request.

The permanent prevention rule is in AGENTS.md under Ongoing feedback. This record documents the recurrence and next work; no source fix, APK or device verification is claimed.

## Subsequent source correction — 2 December 2026

After Pete asked why correction had not continued, the source was corrected: all ten density-specific ic_app/ic_app_round PNGs now use the current mint/navy vector theme. Application icon and roundIcon again reference these raster resources, preserving the earlier package-consumer setup. MainActivity and its TaskDescription retain the matching adaptive ic_launcher resource. The round bitmap was visually inspected.

scripts/RenderGymIcon.java reproducibly renders the bitmap variants from current vector artwork. Run `java scripts/RenderGymIcon.java` from the repository root after changing vectors. Its `--check` mode compares every raster's decoded pixels with a fresh render and verifies application/round/activity manifest bindings. Gradle app preBuild now depends on verifyPackageIcons, so stale artwork or the adaptive-package-reference regression fails before packaging. This check accepts the current fixture and rejected deliberately stale raster and wrong-manifest fixtures in isolation. The existing native PackageIconTest now checks predominantly mint artwork as well as BitmapDrawable package / adaptive activity types.

Final checks passed: 183 core tests (task up to date), app/native-test compilation, Gradle-integrated icon guard, lint 0 errors/30 warnings and whitespace checks. Native tests were compiled, not executed. Log: artifacts/recents-icon-checks-2026-12-02.log. Guard fixture evidence: artifacts/check-icon-guard.cjs (ignored local evidence).

Source correction is complete locally, but exact OEM behavior remains unverified. No new APK was built/uploaded; delivered 0.7.6 does not contain this correction. Source remains uncommitted/unpushed. Next: explicitly requested higher-version APK, then coordinated installation/Recents-list verification with fresh verified backup before data-risk operations. No production or phone data was touched.

## 0.7.8 device checkpoint

The corrected package bitmap/adaptive activity icon regression passed on the phone, and the actual Recents task card visibly showed the mint icon. The exact app-list overlay from Pete's earlier screenshot remains separately pending. See [release 0.7.8](release-0.7.8.md); do not collapse these acceptance states.
