> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Gym/settings cleanup feedback —23 November2026

All incoming feedback retained in artifacts/active-feedback-queue.json. User confirmed Medium/proceed. No phone control, data edits or installation in this pass.

- Bottom tabs Gym, Workout, Assistant: implemented locally.
- Move Add new gym into gym dropdown: implemented; blocked during active draft to preserve existing workflow rule.
- Keep screen scrollable while keyboard is open: IME inset consumption/padding and adjustResize implemented; device keyboard review pending; referenced screenshot was not attached.
- Remove search from limited per-gym inventory: implemented; searchable Add equipment catalogue retained.
- Replace grey inventory boxes with clickable list links: implemented.
- Allow AI-identified equipment absent from catalogue: existing custom confirmation supports this; explanation moved to Help.
- Take gym-floor photos containing multiple machines and identify them: gallery multi-machine pipeline exists; direct camera capture is next feature, not implemented or camera-floor validated.
- Remove notification/debug testing from Settings: test controls removed from visible Settings, including sign-in diagnostics.
- Settings for user controls; documentation behind Help button: offline Help dialog added; storage/photo/rest explanations moved there.
- Explain report folder and make location actionable: label Desktop/web report copies and clickable folder chooser; this is a local shared-folder destination, not a web link.
- Reduce Settings spacing: spacing reduced to4dp.
- Use application icon in Recents: explicit activity icon/label and native task description added; launcher/device review pending.
- Remove letter tiles before catalogue entries: implemented.
- Cancel adding equipment returns to catalogue: separate cancel/success callbacks implemented; two isolated UI tests compiled, not executed.
- Clarify why proposed equipment names are clickable: names now plain text; explicit Show in photo button selects/highlights region.

Latest local APK b267578f3c7594a639776bda7f10970e1abf6a42b14c4b7218b018a40a3bbcbd; NOT installed. App and instrumentation APK builds/lint passed0 errors/26 warnings. Two cancel-versus-save callback tests added and compiled; no device UI tests run. Prior92 JVM tests/six phone tests belong to the unchanged storage/domain build, not this UI batch. Evidence: artifacts/gym-settings-cleanup-build.log and gym-settings-cleanup-validation.json.

Native keyboard avoidance and Recents identity are implemented but require actual device/OEM validation. The inventory search removal does not remove catalogue search. AI confirmation is not constrained to catalogue membership. Names no longer double as unexplained selection buttons; Show in photo preserves explicit original-photo highlighting. Direct camera capture remains to implement; gallery import already accepts multiple photos and multiple candidates with explicit confirmation.

NEXT: queue further remote feedback; coordinate installation and brief user-led checks when the phone is available. Camera capture is next separate development scope. Token use remains conservative; no background/device work runs after this checkpoint.
