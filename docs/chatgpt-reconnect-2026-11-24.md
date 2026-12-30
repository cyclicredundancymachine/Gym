> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# ChatGPT reconnection — 24 November 2026

Resolved within the observed scope; phone control released. Installed product remains 0.6.3/code 9. No product source change, new APK, training reset or network-settings change was needed.

Pete reported failure after the authorized full app reset. Native Settings showed Not connected with sanitized diagnostic `TOKEN/status;causes=IOException>EOFException`. The app was foregrounded with validated Wi-Fi. No HTTP status/account rejection was observed. The original connection-close cause is unestablished; this was different from the historical background DNS failure.

Started one fresh Continue with ChatGPT attempt and handed browser approval to Pete. No old authorization code was replayed. Pete completed approval and reported apparent success. Independent app-only checks then confirmed ChatGPT connected with plan access and a nonempty model catalogue. After force-stop/reopen, the connected state survived and the catalogue loaded again without another sign-in. Account identity was omitted from diagnostic records; no credentials or callback URLs were read. Training-file SHA256 matched before/after reopening.

No model is selected after the reset. Pete should choose an image-analysis model in Settings before using AI. No inference was sent in this verification; live gallery/AI/media-report checks retain their prior evidence limits. This successful retry does not prove that the initial transport failure cannot recur.

Evidence: `artifacts/chatgpt-reconnect-initial-2026-11-24.json`, `artifacts/chatgpt-reconnect-status-2026-11-24.json`, `artifacts/chatgpt-reconnect-models-2026-11-24.json`, `artifacts/chatgpt-reconnect-final-2026-11-24.json`.
