> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# AI authentication feasibility

Verified against official OpenAI documentation on 22 November 2026 (Asia/Bangkok). Scope: AI-01, AI-12–16 and HANDOFF section 13. Documentation research only: no sign-in, client registration, credentials, inference request or purchase was performed.

## Decision

Keep supported Sign in with ChatGPT plan usage as the first integration path. The supplied official page is real and currently documents direct inference for open-source and locally hosted apps. Separate API billing is therefore **not established as mandatory** for this project. The route remains a preview, and this particular Android installation, account eligibility and complete image/proposal request have not been demonstrated.

**Assumption:** The app remains a personal, locally executing Android app. **Why:** The documented direct flow targets open-source/local apps; paid or remotely hosted offerings have a separate interest process. This is an architectural fit inference, not confirmation that OpenAI has approved this app. Plan usage does not expose this chat, other ChatGPT conversations, Drive or Vault context. [Overview](https://developers.openai.com/siwc/token-sharing-open-source)

## Supported flow and Android boundary

Use an app-specific stable opaque host ID and first-time dynamic public-client registration. The system browser performs authorization; each attempt uses fresh state, nonce and S256 PKCE. Save the **issued** client ID, validate the ID-token signature/issuer/audience/expiry/nonce, and check returned plan-use permission. No client secret or partner API key is required for this direct flow.

Required identity scopes are `openid profile email`; plan-use scopes are `offline_access resource.invoke chatgpt.tokens.use.direct`. The resource is `https://api.openai.com/v1`.

The documented callback is HTTP loopback on **127.0.0.1**, with a listener started before opening the browser. Scheme, host and path stay fixed after initial registration; only the port can vary. Do not substitute an Android custom scheme, `localhost`, another product's OAuth client or an undocumented endpoint. **Unproven Android integration:** prove a loopback-only listener survives browser switching, receives the exact redirect and shuts down on completion/cancellation. The supplied guide does not provide an Android implementation or certify the Samsung browser/device combination. [Registration and sign-in](https://developers.openai.com/siwc/token-sharing-open-source/sign-in)

## Models, images and structured proposals

Discover models using the signed-in account's current `/v1/models` catalog. Display server-provided names and send the corresponding slug; do not hard-code example model names as Pete's entitlement. Send inference to the public `POST https://api.openai.com/v1/responses`, using the authorized bearer token. HTTP inference requires `store:false` and `stream:true`; only a terminal `response.completed` proves success. Handle failure, incompletion and interrupted streams separately. [Models and inference](https://developers.openai.com/siwc/token-sharing-open-source/models-and-inference)

Text, image and file inputs are documented when accepted by the chosen model. The flow does **not** support audio/video input, the Files upload API or transcription API. Use Android's appropriate dictation path independently; do not promise SIWC audio transcription. Send needed context as an input array and use instructions/developer messages. Persist app conversation context locally: HTTP `previous_response_id` and `conversation` are unavailable here. Native image generation, file search, Code Interpreter, hosted connectors and `tool_search` are unsupported. Function/custom tools require the documented namespace/additional-tools arrangement. [Preview limitations](https://developers.openai.com/siwc/token-sharing-open-source/preview-limitations)

For proposed workout/equipment changes, prefer a strict JSON Schema `text.format` response, then locally validate gym, stable IDs, equipment confirmation, units and requested scope. Display the proposal and require explicit approval before durable mutation. General Responses documentation describes schema-constrained outputs and requires separate handling of refusals, incomplete responses and business rules. **Inference requiring a live test:** strict schema plus image input appears compatible with the preview's documented restrictions, but those guides do not constitute a successful account-specific Android request. The spike must demonstrate both together. [Structured outputs](https://developers.openai.com/api/docs/guides/structured-outputs)

## Credentials, usage and failure behavior

Use private protected Android storage backed by appropriate platform encryption/key management. Keep tokens, OAuth registration and host identity out of the synchronized training folder, logs and source control. Serialize rotating-token refresh; update the token set together. Revoke the renewable session on sign-out, then clear local tokens; if revocation cannot be confirmed, report that fact. User disconnection in ChatGPT settings must be handled on the next detected failure. Current docs describe shared five-hour limits across apps for Plus and no such five-hour limit for Pro; these facts do not establish Pete's plan or allowance. [Accounts and sessions](https://developers.openai.com/siwc/token-sharing-open-source/profiles-and-sessions)

Current reference lifetimes: access token one hour; refresh token 30 days, replaced on successful refresh with a fresh lifetime. Use actual server expiry information rather than relying solely on those defaults. [Token reference](https://developers.openai.com/siwc/token-sharing-open-source/token-reference)

Show Continue with ChatGPT in settings/onboarding, disclose plan use after first authorization, identify active plan use near the assistant, and link Manage usage to ChatGPT settings. Credits may be involved depending on the user's settings; no claim of unlimited or free usage is justified. Do not enable a paid fallback automatically. [UI/UX guidelines](https://developers.openai.com/siwc/ui-ux-guidelines)

Missing `chatgpt.tokens.use.direct` means identity sign-in alone is insufficient. Eligibility can fail for user, workspace or policy; region/policy and direct-route availability can also block admission. Preserve diagnostic status/code/request ID without token data. Limit or unavailable errors must preserve training data, pause requests and offer usage management/retry as appropriate. Never silently change the billing path. [Errors and recovery](https://developers.openai.com/siwc/token-sharing-open-source/errors-and-recovery)

## Exact next proof and remaining blockers

1. Implement the isolated Android browser/loopback/PKCE test with private credentials, cancellation, state mismatch rejection and verified account binding. Bind only to loopback.
2. Pete completes explicit in-app sign-in/consent. No credentials should be pasted into chat or shared data.
3. List current entitled models; select one supporting images and structured outputs. Send a labelled sample image and strict proposal schema, consume SSE through completion and validate the result without changing durable records.
4. Exercise refresh rotation, denied consent, limit/policy errors, interrupted streams and revocation. Record actual device/OS/browser and redacted evidence.

**Present blocker:** there is no Android auth implementation, registered app/account grant or successful authorized request yet. This is an unperformed technical proof, not a finding that the documented capability is unavailable. Parent's environment/device assessment controls when the test can run.

If this supported route fails eligibility or capabilities, offer a separately billed supported API/provider integration with visible usage/cost controls. Provider, credentials, spending arrangement and any paid request require Pete's choice; no fallback has been enabled. Local domain, folder, timer and UI work can proceed independently.
