# Pico:Gym project operating requirements

Current handoff: [HANDOFF.md](HANDOFF.md), routing to the single canonical NEXT_SESSION_HANDOVER.md. Product name changed from Gym Companion; package/storage identities remain stable. Historical release names remain historical.

## Model and reasoning-level checkpoints

- Be mindful of token use. Medium is the current default; Low or Medium is sufficient for routine notes and straightforward changes.
- Before work that warrants a different model or reasoning level, STOP and tell Pete the specific recommended setting and a brief reason. Wait for Pete to confirm the adjustment before continuing the affected work. Never claim to have changed the setting yourself.
- Put every request to switch model or reasoning level IN ALL CAPS so Pete can clearly see it. This includes requests to step down for routine work.
- Apply this checkpoint when escalating for difficult unresolved authentication, security, or persistence diagnosis, and when stepping down after that phase before routine implementation, cleanup, or project-note updates.
- Do not request a change when the current setting is already appropriate. Keep recommendations and bookkeeping concise.

## Stopping and next actions

- Never stop or end a work turn without clearly stating what comes next. Identify the next concrete task, whether it can proceed independently, and any user action, decision, model adjustment or device availability required to resume.
- Explain why work is stopping. Distinguish a completed checkpoint from work blocked on a dependency; do not leave Pete to infer whether work is continuing in the background.
- If authorized, independent work remains available, continue it rather than stopping solely because another task needs the phone or user input. Respect explicit pause requests, reasoning-level checkpoints and available execution limits.

## APK delivery for 25 November 2026

- **Superseding instruction, 25 November:** Do not build an APK unless Pete explicitly asks. Continue source work and checks that do not package APKs. Do not upload a new APK without a request. This replaces the earlier automatic APK delivery requirement while Pete is AFK.
- The phone remains released. Coordinate a new window before any phone access; do not assume later availability. When Pete requests an APK, provide a versioned download with build/device-test status.
- The existing Drive APK file ID 1zw5vaAhS2qraUZdy-DejRzx7S51O747e is the established download route. Pete previously explicitly approved retaining its worldedi.com reader access. Preserve sharing and verify upload metadata; do not request the same sharing approval again for this route.

## Ongoing feedback

- **Icon regression prevention, 2 December 2026:** Read docs/photo-analysis-icon-2026-11-24.md and docs/recents-icon-regression-2026-12-02.md before any icon change or APK release involving icons. Audit application icon, roundIcon, activity/launcher icon, TaskDescription and all density-specific raster/adaptive/monochrome resources for stale artwork. Verify the packaged resource paths. Launcher artwork or a vector preview does not verify the OEM Recents app-list overlay. Keep that exact surface explicitly pending until observed on the phone; track launcher, task-card and Recents app-list separately. Never mark this recurring issue resolved from compilation or resource inspection alone. Coordinate phone access and preserve all data; no reset/uninstall as an icon-cache workaround.
- Gradle preBuild runs verifyPackageIcons to catch stale raster artwork and incorrect package/round/activity bindings. Regenerate with `java scripts/RenderGymIcon.java` from the repository root after vector edits; do not bypass this guard to ship inconsistent assets. This guard is a source/resource check, not proof of OEM Recents acceptance.

- Pete's clarification: defer means keep an item active at the bottom of the work list. Only an explicit hold or pause suspends work; camera capture remains on hold and broader cardio remains a future phase; Pete explicitly requested elliptical duration/screenshot references on 2 December.

- Treat new feedback and requests during active work as additions to the current work list, not requests to stop or discard existing work, unless Pete explicitly says otherwise. Retain all numbered items, group related work efficiently, and keep each item's implementation and verification status clear.
- While Pete is using the phone, work locally without ADB, phone inspection/control or installation. Coordinate the next phone session explicitly.

## Current data requirements (supersede the original handoff)

- **Production-data protection, effective 24 November 2026:** Pete will production-test on the morning of 25 November and create a gym named **pump**. Preserve that gym and all associated machines, photos/originals, location links, routines, workout history, sets and active drafts. Treat user-entered training data as non-disposable from now on. The earlier blanket permission to wipe app/training data is superseded.
- Current populated production Pump ID is `63db85ef-79e2-459a-b548-c9483818e59f`, renamed from Photo import test on 25 November at Pete’s request; location Chiang Mai, south side. Prior empty Pump ID `3503cccb-38e9-48af-854b-7a0d297dc451` is archived with its empty routine retained. Historical sample flags on the populated gym/photos do NOT make them disposable. Read `DATA_PRESERVATION_POLICY.json` before phone work. No app-wide reset, `pm clear`, uninstall of Gym Companion, destructive dataset replacement, downgrade, or production deletion for testing without fresh explicit authorization from Pete for that particular action. Do not bypass the phone helper's production-data guard to run historical reset scripts.
- Before installation, migration, or any development operation that could alter persisted production data, coordinate phone access, obtain and independently verify a recoverable backup of phone-local training JSON and referenced original media, then verify the protected records/media after the operation. Preserve account settings; do not copy credential storage into backups. Report copies are not a substitute for a complete recoverable backup. Use isolated fixtures or a separate explicit test gym for testing.
- Pump identity, requested rename/location and complete production backup were independently verified on 25 November; see `DATA_PRESERVATION_POLICY.json` and `NEXT_SESSION_HANDOVER.md` for IDs and evidence. Protection follows the populated gym identity through any rename. Re-read current state and verify a fresh backup before future data-risk work; checkpoint counts/backups are not proof of the phone’s later state.
- Phone-local atomic saves are the live training authority. The shared folder is a one-way desktop/web reporting destination, updated after completed workouts or manually. Syncthing runs continuously but must not block ordinary input/saves. Do not restore the earlier shared-folder-as-live-authority design from historical documents.
- Use the original requirements plus Pete's later corrections as the baseline. Strong screenshots guide catalogue interaction and compact row density. Distinguish implemented, device-verified and visually accepted; compilation alone does not fulfill a behavior requirement.

- For an authorized phone task, explicitly launching Gym Companion is allowed. The foreground guard prevents taps in another app; it must not itself prevent the app launch. Ask for unlocking only when the lock screen prevents access.
