> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# First workflow phone check

Install the version 0.2.0-workflow debug APK without clearing app data. Use a dedicated test folder that is also accessible to Syncthing. Initial fixtures should be labelled samples; do not invent Pete's gym history. No device was connected during the host build.

1. Choose working folder. Add a named gym and address without photos. Add two separately named chest presses: one kg machine and one numbered-level machine. Confirm both appear in inventory with separate reminders.
2. Add a named routine; it opens today's list. Add both machines using Update saved routine. Enter a decimal mass and reps on one, a whole-number level and reps on the other. Tap existing fields and confirm whole-value replacement with numeric keyboards. Check only selected rows; finish.
3. Restart the app, select the routine, and verify each exact machine's previous units, numbers and absolute date/days label. Complete only one machine this time; finish. The skipped machine must remain in the routine with its older actual date/results.
4. Exercise temporary and permanent additions/removals. Verify membership scope on reuse; completed history must survive permanent membership removal. Uncheck a completed row before correction. Discard an entirely unchecked session explicitly and verify no gym visit was created.
5. Archive the gym with no active draft. Confirm it leaves active choices. Restore from Archived gyms and confirm original machine identities and prior values return.
6. Recreate/kill/reopen after verified saves during a draft. Test denied/revoked folder access and missing/incomplete files only in the dedicated fixture folder; expect visible errors/read-only state, never a private replacement store. Do not remove real user records for testing.
7. Use existing Syncthing to mirror the test folder to Windows; run scripts/read-gym-folder.mjs on the actual receiving folder. Compare IDs, completed values and hashes. Record Android/One UI version, provider, folder mapping and build SHA.

Automated instrumentation scenarios currently cover navigation/notes/settings and compile successfully; they have not run on a device. The manual checks above are pending. Native rest countdown/warning, photo capture/find-machine, cardio fields and assistant authentication/planning remain unavailable. Do not depend on this build for automatic rest alerts.
