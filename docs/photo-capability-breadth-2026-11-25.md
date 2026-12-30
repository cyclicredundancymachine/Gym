> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Photo capability breadth — 25 November 2026

Pete clarified that one physical machine with multiple exercises works as expected. The open issue is the breadth of exercise suggestions, compared with [the separate shared chat](https://chatgpt.com/share/6b06bc17-7108-83ec-9e30-f6b22e81fd3b?ogimg=plain). The comparison is not an endorsement of every exercise in that answer.

The shared answer lists 16 main movements across upper body, lower body and core, plus an overhead triceps variation. The app screenshot is concentrated on upper body. The prior app prompt gave only upper-body cable examples; its caution about missing accessories could also discourage conditional suggestions. These are likely contributors; model choice and response variability may matter. The response schema already allows 30 additional movements, so it does not impose the observed short list.

The source prompt now asks for a systematic upper/lower/core capability review. Common removable-accessory dependencies may be listed conditionally with requirements beginning Requires verification. Actual mechanical compatibility is still required; unseen fixed structures are not invented. No target exercise count, redundant synonym padding, copied mandatory list or equipment splitting was added. The existing unchecked confirmation flow remains.

149 core tests pass, app compilation passes. No live model inference, device test, APK packaging/upload or phone access occurred for this prompt amendment. Existing delivered 0.7.4 does not contain it, and existing photo proposals will not change automatically. A future requested APK must increment version/code above 0.7.4/code 15, then a fresh analysis is needed to evaluate model coverage. Evidence: artifacts/photo-breadth-validation-2026-11-25.json.
