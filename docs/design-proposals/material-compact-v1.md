> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](../pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Compact Material 3 proposal — awaiting review

23 November 2026, Asia/Bangkok. Pete requested a proposed screenshot BEFORE Material visual changes. Existing app already uses androidx.compose.material3.MaterialTheme. This is a generated design mockup, not a screenshot of implemented behavior. No application source or installed build changed for this proposal; no phone action occurred.

Preview: material-compact-v1.png. Generated with the built-in imagegen tool and visually inspected. Prompt: material-compact-v1-prompt.txt. Example field values/routine details in the mockup are illustrative, not new user records.

## Requested design

- Add equipment: smaller, grouped form; underlined equipment/exercise inputs without enclosing boxes; refined compact action buttons; remove the Reminders for next time hint.
- Workout: reduce typography/spacing; group fields/routines; remove standalone Available time and Anything to account for headings. Put Available time inside a real clickable chooser showing No time limit or a selected duration. Proposal options: No time limit,30/45/60/90 minutes and Custom.
- The chooser must actually open and retain a selection when implemented. Time-aware AI planning remains unavailable and must not be implied by this preference alone. Keep its unsupported action clearly disabled.

## Next

Await Pete's visual review before applying this Material treatment. Once accepted, implement the compact form, requested label removals and functioning time selector; verify relevant local behavior and later review on the phone only after coordinating availability. Current built catalogue/icon/Gym-page APK remains unchanged and uninstalled. All existing records and account state remain untouched.
