> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Gallery and supported ChatGPT integration

23 November 2026, Asia/Bangkok. Development build0.4.0-gallery/code4. Gallery testing is in scope; camera capture/testing is deferred until Pete is at a gym. No new pictures were generated or shown.

Current result: real sign-in and GPT-6.1 Terra image analysis are VERIFIED on installed0cdcb064aae9039fafa78a6cf1ab4505c79a866172aa7d288835f0e10a275aa8. Original media reached the Windows receiver with matching checksum; old records are preserved. One sample item is explicitly confirmed and synced; one proposal remains pending. Earlier pending notes are historical and superseded by later verification sections. Current installed build is ed974ae0; the analysis proof above refers to its earlier gallery revision. See the final follow-up and PROJECT_STATUS.md for the current checkpoint.

Implemented source and installed build:
- Gallery photo picker (up to5); original bytes saved into the authoritative selected folder, hash/readback checked, previews normalized for EXIF orientation, bounded JPEG derivative for analysis. Sample/test mode creates/selects a separate sample gym; sample assets cannot belong to real gyms.
- Metadata schema2 with explicit in-memory v1 migration; old history/identities retained. Original media must validate before completion markers are acknowledged and during readers' reconstruction. Independent Windows reader now supports v1/v2 and checks media hashes/references.
- Pending photo candidates, strict JSON response validation, manual correction and explicit confirmation, existing-machine linking without identity/unit changes, Resolve later, original-photo highlight and deterministic close-up. Nothing becomes eligible inventory merely because AI proposed it.
- Supported ChatGPT direct-plan client with per-app registration, browser/loopback PKCE, state/nonce/account binding, Nimbus RS256/JWKS identity validation, private AndroidKeyStore-backed credentials, serialized rotating refresh, cancellation, account model catalog and completed-only Responses SSE. Credentials and registrations are outside Syncthing and device/cloud backup. No paid fallback or existing-product credential reuse.

Evidence completed:
-54 JVM tests passed,0 failures/errors (41 prior +8 photo-domain +5 media-publication tests).
-3 independent Node reader tests passed: v1/v2 media reconstruction, missing/corrupt-media ancestor retention/retry, sample-isolation rejection.
-App and instrumentation APKs build; lint0 errors/22 warnings. Debug signature verified. Installed APK SHA2560cdd1ae9e0d615cfc93601db0238b778cd91f223f6cedece52a74f490c5cfd77.
-20 isolated/offline S24 Ultra tests passed:9 auth-security,3 photo-media,4 navigation,4 equipment UI. Media tests cover eight EXIF rotations/mirrors, byte preservation, original dimensions, resized AI JPEG/aspect/metadata stripping and oversize/invalid rejection. Auth tests use synthetic identities/ciphertext and loopback only; no actual account or OpenAI request.
-Update installed with -r after Pete explicitly approved installation/offline tests. Automatic approval review initially rejected the combined phone action after interpreting the hands-off notice as missing permission; no phone action occurred on that rejected attempt. Subsequent explicit approval authorized the completed install/test.
-Version4 confirmed; existing folder URI/recovery hints preserved. Initial folder readiness check was early; a follow-up showed Saved to working folder. No production training metadata or account grant was modified by offline tests. Phone was explicitly released IN CAPITAL LETTERS for Pete's sign-in.

Logs: artifacts/gallery-integration-build-retry.log, artifacts/gallery-host-validation.json, artifacts/gallery-reader-validation.json, artifacts/gallery-phone-tests.log, before/after folder preference XML. Source includes one parser-parenthesis compile correction; no other build error remains in the installed artifact.

Still UNPROVEN: an entitled image-capable model response and a real selected-gallery-image/strict-schema inference. Real account consent/callback/token/identity/save and nonempty model catalog are now verified by the final section; offline tests alone did not establish them. Next select an account model and explicitly analyze a sample photo. Do not call image identification working until a successful real terminal response is observed.

Actual full gallery picker/import/review on Pete's photos, corresponding media receipt through Syncthing, permission interruption cases and visual/accessibility review also remain to demonstrate. No automatic camera or AI workout-planning feature is claimed. Native rest timers remain later work. All future exclusive phone control and release notices must be IN CAPITAL LETTERS.

## Live sign-in attempt and diagnostic

Pete reached the127.0.0.1 callback page, but app Settings remained Not connected and reported Cannot reach OpenAI securely. This is a failed back-channel request, not evidence of account ineligibility. Root inspected only the app's non-secret error text; no callback URL/code or credential file was read.

Added safe exception-class diagnostics to transport errors, and refreshed account status after model/analysis authorization errors. Diagnostic build/lint passed. On the phone a credential-free public check returned discovery=HTTPS_JSON_OK and token-route-get=HTTP405 (expected method rejection, with an HTTP response). No TLS verification was disabled, no tokens/codes were used and no registration/inference occurred in this diagnostic. Evidence: artifacts/auth-diagnostic-build.log and artifacts/auth-public-connectivity.log.

Phone released IN CAPITAL LETTERS. Pete was asked to retry sign-in once and report only app status/error; that result is pending. Public connectivity at the time of the check does not establish token exchange, account eligibility or image inference.

Diagnostic installed APK SHA256e04934d40d5a941c64ff455e7b7429cbe2eced9bacd7ea0d8704517b1c73125b, same version0.4.0/code4. The earlier20 offline tests apply to the preceding APK; diagnostic build/lint and credential-free public connectivity check passed. Cryptographic/media implementation did not change in this diagnostic.

## Latest diagnostic and new-chat handoff

The once-requested retry completed: Settings still Not connected; app error included UnknownHostException. Pete then turned Private DNS off and retried with no change. Those earlier pending-retry notes are superseded; no user action is currently pending.

Latest diagnostics build installed with -r, preserving app data: SHA256b4220cd7307dd47d44bfdc647dd10c3078d5d9e552236dff451eeca803d40ccf, same0.4.0/code4. Build/lint passed (artifacts/auth-context-diagnostic-build.log). OpenAiTransport now attaches safe route/stage, exception-class causes and public numeric errno only; it does not log exception messages, credentials, callback URLs or response bodies. PublicConnectivity exposes credential-free discovery, discovered JWKS and token-route GET checks in normal app context. Controller delays the probe three seconds to permit a background comparison and supports cancellation. No actual sign-in has yet exercised the latest route/stage diagnostic. The20 offline tests were not rerun on this revision.

With Pete's explicit two-minute hands-off window, both normal-app checks completed:
- Foreground: pid22576, uid10382, importance100; discovery HTTPS_JSON_OK; JWKS HTTPS_JSON_OK (4keys); token GET HTTP405 expected.
- Background: same pid/uid, importance400; all three outcomes identical. Before/after network reported active/validated internet, unmetered Wi-Fi, restrictBackground1.
- Evidence: artifacts/auth-normal-foreground.txt and artifacts/auth-normal-background.txt. These checks used no credentials and performed no authorization, token POST or image inference. They do not establish the cause of the real failure; a general background-network block was not reproduced.

An earlier automation attempt stopped when another app appeared; a tap may have landed there. Pete was told immediately and a fresh explicit hands-off window obtained. Current guard checks Gym Companion foreground before every tap; retain this protection. Phone released IN CAPITAL LETTERS after tests. No phone control remains active.

Next: one user-driven real sign-in with the latest installed diagnostic, obtain only sanitized app error/status and focus on its exact failing route/stage. Do not assume Private DNS or background restrictions caused the failure. Do not change network settings, disable TLS, hardcode DNS/IP, reuse another product's credentials, or switch to paid API usage. Account eligibility and end-to-end photo analysis remain unproven. Full handoff is PROJECT_STATUS.md.

## Resumed focused diagnosis — 23 November 2026

The requested fresh real attempt is now complete. Verified installed APK was b4220cd7307dd47d44bfdc647dd10c3078d5d9e552236dff451eeca803d40ccf. Pete reported Not connected and only the sanitized app error: TOKEN/output;causes=UnknownHostException>GaiException. Token connection setup failed without an observed HTTP response; this does not establish account rejection or successful token exchange.

Added an explicitly opt-in online instrumentation probe: synthetic loopback callback, then FIRST external request is a token POST containing only grant_type=diagnostic_unsupported, followed by GET. No account/client credentials, code, verifier, resource, registration, private storage or inference is used. Target UID10382/importance125 returned POST HTTP400/unsupported_grant_type and GET405. One selected test passed; this is connectivity evidence, not an authentication test. Main installed APK stayed b4220c. Evidence: artifacts/auth-post-context-phone.log and auth-post-context-build.log. The online test requires runAuthTransportProbe=true, so future offline suites cannot run it accidentally.

Added normal-app Settings → Test browser connection (no sign-in). The browser visits only an ephemeral loopback URL with fixed synthetic values and fresh state. Same controller worker/listener/transport then performs the invalid-grant POST before GET; no account store is accessed by the probe. Installed in place as eff7d979a27139ad3060e6ba515230ceaf849caa5d154447eea3f4f9dad9912a (same0.4.0/code4). Build/lint and one selected offline cancellation check passed; working-folder preference checksum matched before/after. Real sign-in failures also gain a safe process/network snapshot and refresh cached account status. No real sign-in behavior, network setting, or billing route was changed.

Pete completed the immediate normal-app browser probe. Callback and POST400/unsupported_grant_type succeeded at importance100; following GET405 completed at importance400. Evidence: artifacts/auth-browser-context-normal.txt. This does not establish sustained-background POST connectivity. The earlier normal-app background GET check waited only3 seconds. Android16 AOSP describes timed background-network firewall transitions; duration is therefore a focused hypothesis requiring reproduction, not an established explanation for this device. [AOSP policy service](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android16-release/services/core/java/com/android/server/net/NetworkPolicyManagerService.java).

Delayed probe ac2bfb75f6484aff84ab03ff9ce90bb963da959b81b0f385c2feb204f02cc9f2 is now installed with -r, same0.4.0/code4. It keeps the browser open and waits30 seconds after callback before the POST, with cancellation checks every100ms and safe before-token context. Only the diagnostic browser page gets static35-second instructions; default real-auth callback content/parser stays unchanged. Build/lint and both selected offline cancellation checks passed. Working-folder preference checksum matched before/after. Device reports Android17/SDK37, so Android16 AOSP guidance is mechanism evidence rather than a claim about its exact policy. Evidence: artifacts/auth-delayed-browser-build.log, auth-delayed-browser-offline-tests.log, auth-delayed-browser-install.txt.

Pete completed the delayed test and returned. Result independently read from only the app's SYNTHETIC_ONLY status: after30 seconds, importance400; active=false; validated=null; transport=none. Invalid-grant POST then failed at TOKEN/output with UnknownHostException>GaiException, matching the real failure. Following GET also failed. Evidence: artifacts/auth-delayed-browser-normal.txt. Thus delayed browser/background network loss is reproduced; exact Android/Samsung enforcement is not claimed.

Implemented and installed lifecycle/network-readiness fix9d628e628bacf24a2705245690973ba0433652f61acf7b3b3448e10994dffe7b, same0.4.0/code4, with -r. MainActivity resume/pause drives ForegroundRequestGate. After a validated callback and issued-registration preservation, ChatGptClient waits cancellably for Activity resume and app-visible active network before its single token POST. Code stays in memory; no preflight/retry/network-setting/billing change. Synthetic probe uses the same gate after its30-second background snapshot, permitting a controlled before/after comparison without a real grant. Build/lint passed (0errors/23warnings; new warning is a Uri.parse KTX style suggestion); six isolated offline tests passed: paused/resume, network restoration, cancellation, deadline, and cancellation before callback/during diagnostic wait. Working-folder preference hash matched before/after; installed APK hash and Gym foreground independently verified. Evidence: artifacts/auth-foreground-fix-build.log, auth-foreground-fix-offline-tests.log, auth-foreground-fix-install.txt.

Controlled verification completed successfully. The same30-second browser wait first reproduced importance400/active=false in the fixed probe; the gate then waited for manual return. Before token: importance100, active/validated Wi-Fi. POST returned400/unsupported_grant_type and following GET405. Evidence: artifacts/auth-foreground-fix-normal.txt. This confirms the gate handles the reproduced lifecycle/network boundary; it does not establish a real account grant.

First real retry with the fix reached the provider consent page. Pete's screenshot showed identity and ChatGPT-plan allowance panels plus a disabled gray spinner button, with no visible error; account identity and address-bar content were not transcribed or stored in project records. A subsequent app-only read showed Not connected / ChatGPT request timed out / no active Cancel action. The discussion/screenshot delay could exceed the five-minute app deadline, so that final timeout could not distinguish callback wait from foreground wait. Public [OpenAI status](https://status.openai.com/) reported no known issue; exact provider-page spinner internals were not established. No automated browser inspection, callback URL/code or private credential read was performed.

## Real sign-in verification

Pete made one bounded fresh attempt and returned to Gym Companion after15 seconds of consent spinner. The app completed sign-in. Pete reported Connected; independent app-only UI read confirmed:
- ChatGPT connected, with plan access enabled (account identity stripped).
- Choose a model for image analysis.
- Model chooser visible and enabled; Load account models visible; no active request.

Evidence: artifacts/auth-real-connected-status.json. Source flow reaches this state only after callback validation, token exchange, signed identity validation, protected credential save/readback and a nonempty account model catalog. These live paths are now demonstrated. This is not proof of a real refresh, revocation, image-capable model response, strict-schema inference or sample-media receipt. No inference was sent and no paid fallback was enabled.

Latest installed APK remains9d628e628bacf24a2705245690973ba0433652f61acf7b3b3448e10994dffe7b, same0.4.0/code4. Build/lint0errors/23warnings, six selected offline checks, controlled same-delay synthetic verification and real sign-in all passed. All updates used -r; working-folder preference checksums matched before/after. Return promptly to Gym Companion after browser approval, including when the consent page keeps loading. Preserve the connected session; no sign-in request is pending. PHONE CONTROL IS RELEASED.


## Live gallery and response-stream verification

One selected gallery photo reached the receiver with original hash1ab45f4acc07fd731cc700a2d2066b634bf93733e6ef4bdf6d64239ff3ab0836 (816856 bytes), in a separate sample gym. Independent old-record comparison and media validation passed (artifacts/gallery-live-import-validation.json).

First analysis failed the Content-Type guard. A redacted diagnostic proved HTTP200;mime=MISSING;wire=sse-prefix. The fix permits missing Content-Type only with an SSE field prefix, then uses the unchanged terminal response.completed and JSON-object validation. Declared HTML/JSON responses and incomplete streams remain rejected. Seven offline protocol checks passed; the first run exposed a synthetic fixture error (plain text instead of JSON), corrected without changing runtime completion checks. Build/lint passed; installed APK0cdcb064 verified, in-place update and unchanged working-folder preference checksum. Logs: artifacts/gallery-stream-fix-build.log, gallery-stream-fix-tests.log (initial fixture failure), gallery-stream-fix-retest.log (seven passed), gallery-stream-fix-install.txt.

Real explicit Analyze with GPT-6.1 Terra succeeded: app reported2 proposals ready and no automatic inventory addition. Receiver validated2 pending proposals, equipment2, sessions3, completedSets14, original photo valid, no warnings. Deep comparison confirmed all original record fields retained and both pending proposals isolated to the sample gym with no equipment link. Evidence: artifacts/gallery-stream-fix-live-success.json and gallery-live-analysis-validation.json. Pete is reviewing one proposal for explicit confirmation; confirmation/region-link receiver verification remains pending. Reasoning returned to Medium at Pete confirmation. No phone control is active.


Final confirmation verified: Pete confirmed one sample item. Independent receiver validation at commit8c1b2574102a64df05036977827fd50a444b30178cc6b71e7b4dfb860d257d45 found equipment3, one confirmed proposal with valid sample-gym/photo-region link, one pending proposal, original media valid and no warnings. Deep comparison retained every original record field; sessions3/completedSets14 unchanged. Evidence: artifacts/gallery-live-confirmation-validation.json. Live gallery import → original-media receipt → completed image/strict-JSON inference → explicit confirmation → receiver reconstruction is now demonstrated. No phone control or user request is pending. Remaining UI issues: tall preview hides controls; model selection resets with process restart.


## Review UI and model restoration

Installed0.4.0/code4 SHA2562d5528e482b531b57b8e66a9bdf152d09d8813fea3cef90d15565029dfb1bf0d. Analyze/status precede the photo; compact preview preserves aspect ratio and region coordinates, with an Enlarge control. Selected model ID is saved in private assistant-ui preferences, revalidated against the current account catalog after restart, and cleared on explicit sign-out/unavailable selection. Automatic reload starts only while Activity is resumed. Build/lint passed. In-place install preserved working-folder preferences. Live force-stop/restart restored GPT-6.1 Terra automatically; initial photo review showed Analyze above the compact preview without scrolling and Enlarge visible. No inference/equipment mutation was triggered. Receiver remained exact commit8c1b2574102a64df05036977827fd50a444b30178cc6b71e7b4dfb860d257d45 (one confirmed item, one pending proposal; no warnings). Evidence: artifacts/gallery-ui-model-build.log, gallery-ui-model-install.json, gallery-ui-model-live-validation.json. Phone released; Medium remains appropriate for routine work.

## Current build and timer follow-up

Sign-in/gallery proof remains complete. Timer work followed the model-restoration revision. Installed APK remains ed974ae0e823b26c8023bd276fe5104eef86d5bbf67668f70a44ad286125bcd0; the newer local timer-fix APK 3c5c422654eecac192446b4150629bd2e396075dfbd9397b0ed8d45b445a5c3d is not installed. See [native timer validation](rest-timer-validation.md) for tests, receiver audit and deferred device proof. All phone control is released. No new inference or account changes occurred during phone-free review. The pending photo proposal and existing histories remain preserved.

The latest local build also includes the phone-free notification/layout/accessibility follow-up documented in native timer validation. Device checks remain deferred.

## Later reference GUI checkpoint

A subsequent phone-free GUI pass is documented in [reference GUI validation](reference-gui-validation.md), including the latest uninstalled APK and unresolved slow-save report. Earlier build hashes above identify their historical checkpoints. Installed build and existing data remain unchanged.

## Subsequent save optimization

See [save performance validation](save-performance-validation.md) for the latest uninstalled combined build,70 passing JVM tests and measured reduction in repeated photo reads. Actual phone save latency remains unmeasured. Installed build and user data remain unchanged.

## Later feedback checkpoint

The latest combined uninstalled build, all seven Gym-page requests, private gym-navigation preference,343-entry catalogue, icon and Gym Companion branding are documented in [23 November feedback](feedback-2026-11-23.md). Earlier hashes and device results above belong to their historical checkpoints. Phone control remains released.
