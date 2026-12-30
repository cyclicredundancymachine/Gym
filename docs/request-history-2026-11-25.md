> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Recent AI requests — 25 November 2026

Local 0.7.2-request-history/code 13 adds Request history beneath the Assistant controls. It lists submitted workout prompts, newest first, with local time and source gym. Selecting one copies its full text to the editor; it does not send, change gyms, clear the current conversation or create a workout. The existing two-press Clear conversation behavior remains independent of history. Unsent drafts are not recorded; a submitted prompt remains available even if its AI request later fails/cancels.

Prompts are stored in a separate phone-private SharedPreferences file, not in credentials, training JSON or desktop reports. Up to 100 requests are retained within the last 24 hours, with a maximum 4,000 characters per request. Expired/future/invalid records are filtered. History is pruned on resume, every minute while resumed, opening history and submitting a request; the open list refreshes its time filter each second. Closed/background apps do not wake just to delete bytes, so exact physical deletion at the 24-hour instant is not claimed. Expired entries are not shown when history opens again.

Decode failures show a history warning and preserve unreadable storage rather than silently overwriting it; history failure does not prevent ordinary workout planning. This history begins with requests sent after the update; earlier conversation prompts are not reconstructed.

136 core tests pass; debug app and instrumentation APK builds pass; lint 0 errors/30 warnings. APK SHA256 7e403fce81f274401be0f63014844e89eb5622644a3a3c28d03de2da0d0489a0. Three new core cases cover exact 24-hour expiry/future timestamps; serialization/repeated prompts/newest-first order; bounded malformed-input rejection. Native SharedPreferences persistence, recall/UI, expiry while open and interaction with Clear conversation remain for coordinated phone verification.

Includes the prior named-exercise/schema3, photo highlighting/default-import and conversation-clear fixes. No phone access, install, production backup, data reset or live inference in this pass. Next: coordinate phone access, independently verify Pump training/media backup, install cumulative update and validate request history plus the pending named-exercise AI workflow. Pump's existing workouts remain untouched.
