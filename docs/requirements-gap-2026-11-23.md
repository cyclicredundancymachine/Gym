> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Requirements gap correction: set rows, selection and save latency

23 November 2026, Asia/Bangkok. Medium retained for the independent row/selection work. High requested for the save/input-queue correction; confirmation is pending. No phone use or installation in this pass.

Pete clarified that the apparent checkbox problem is a5+second save during which the checkbox is disabled. This is not a hit-target problem. Source confirms enabled=idle where idle requires pending==0. Enlarging the target did not fix that lockout. Actual save latency and removal of unnecessary pending-write UI gating remain OPEN, not solved by these layout edits. Underlying publication checks were not changed in this pass.

Original HANDOFF.md line83 explicitly requires tapping weight/level/reps to select the entire previous value and open numeric input. Lines149/151/241/293 also establish compact workout presentation. Prior onFocusChanged selection and large Material fields were implemented but not reliably verified against this behavior. The original requirements are retained; these are implementation gaps, not new requests. Do not mark requirements fulfilled solely because code exists or compiles.

## Local correction

NumericSetCell uses a smaller outlined visual inside a48dp input area, retaining decimal/number keyboard types. Selection is applied after a frame on focus and field press-release, rather than relying solely on an early focus callback that subsequent tap cursor handling can undo. New focused UI tests check first-tap replacement and re-tapping an already focused field; tests compiled but have NOT run on the phone. Device behavior remains unverified.

Set rows no longer have12dp vertical padding around56dp inputs or a separate Remove set button below every row. Cells and checkbox target are48dp; Remove set is in the set-number menu. Row header alignment was adjusted. This is a substantive density change versus the preceding typography-only pass, not a claim of pixel-identical Strong reproduction. Normal and large-font readability still require review.

Latest local APK ceba0a48f7177a8cdfeaf2d8f44b73251b8eeafbf5c8796a2fe702f1c22a3869, NOT installed. App/test APK builds and lint passed0 errors/32 warnings. Evidence artifacts/dense-rows-build.log and dense-rows-validation.json. No domain code changed; prior79 JVM checks not repeated. Existing two chooser tests and new two numeric-cell tests were compiled, not executed. Installed APK remains3e384d7425865b607a61f3e96e249a44840c29803eff1d78b373d84d079a8b4f.

## Next

Obtain High confirmation and address save timing/input queue behavior with measured costs and preservation tests. In particular, evaluate allowing completion actions against the current in-memory state while writes serialize, rather than disabling the entire checkbox until disk catches up; do not hide save failures or weaken durable acknowledgment. Keep the phone under Pete's control. Once corrected, coordinate install and run the two targeted selection tests with synthetic text before claiming whole-value replacement verified; prefer user-led visual checks to reduce tokens. No new chat is needed.
