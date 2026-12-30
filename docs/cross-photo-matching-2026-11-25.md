> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Cross-photo equipment matching — 25 November 2026

## 1. Current source behavior (item 4)

Source version remains 0.7.4-photo-capabilities/code 15. It now includes visual match suggestions across photos, in addition to the earlier Assistant text-retention and multifunction exercise work. Pete confirmed High for the implementation and later confirmed returning to Medium for project records.

For each target photo, PhotoMatching selects at most 36 reference views from the same gym. It prefers already-linked views of that target, matching user area labels and recent views, deduplicates recorded equipment, and excludes removed equipment and ignored proposals. Earlier pending proposals from other photos may be references so a batch of overlapping imports can converge on one identity after review. This is a bounded subset, not a comparison against every saved view or an exhaustive recognition guarantee.

The controller independently checks each referenced original's checksum. Missing/corrupt reference media is skipped; the target analysis can continue and reports how many views were actually supplied. Metadata-free, oriented reference derivatives have yellow outlines and are arranged four per labeled sheet. Image 1 remains the target; at most nine reference sheets follow within the existing ten-image/24-MB request bounds. Original bytes and saved photo regions are not rewritten. Review/settings text discloses that analysis may send saved views from this gym as well as the target.

The model returns a request-local view key and a short evidence/uncertainty explanation. It cannot supply a trusted equipment identity. Unknown keys or malformed match fields are rejected. Rectangles must describe image 1. The prompt asks for frame, pulley/seat/stack, distinctive-mark and room-anchor comparisons; shared name/color/model alone is insufficient evidence. This instruction is not proof of model compliance.

Possible matches remain pending. Compare possible match shows both saved originals with the relevant outlines and enlargement controls. Same equipment — link view explicitly resolves the reference again and attaches the new view to the existing stable equipment ID. Name, units, area, existing notes, routines, finished history, active draft and rest are retained; additional movements require separate checked choices. A false-positive match can instead be rejected through Different equipment / confirm as new. Existing manual matching remains available. No saved identities are merged or removed automatically.

If a reference is still an earlier pending proposal, the UI offers Review earlier proposal and cannot yet link it. After that proposal is explicitly confirmed, its stable equipment ID resolves for the later view. Ignored, deleted or removed references become unavailable and fall back to manual review. Deleting a reference does not invalidate unrelated saved training. Reanalysis of an identical saved region reuses that region rather than adding duplicate links. Match evidence survives durable queue serialization/recovery; replay does not repeat an already-applied result.

Longer image preparation also checks request cancellation before/between reference groups and again after the AI operation registers itself, before validation/authorization/network work. This closes the cancellation gap before a request existed. It is source-reviewed and has a compiled isolated regression; it has not been exercised live on the phone.

## 2. Verification and limits

- 149 core tests pass (0 failures/errors/skips), including eight new matching cases for request-key binding, explicit confirmation, training preservation, pending-source resolution, rejecting a false positive, stale/foreign references, bounded selection and durable replay/region reuse.
- 9 independent report-reader tests pass, including compatibility with capability and possible-match metadata plus checksum-verified PNG media.
- App and native test code compile. Four native cases were added in this phase: compare/explicit link, earlier-pending review, oriented reference crop/sheet/original preservation, and cancellation before a request starts. They were NOT executed. Together with the earlier editor/capability work, seven new native regressions are compiled but unexecuted.
- Final source lint passes with 0 errors and 32 warnings. The two added warnings recommend KTX createBitmap helpers; the other warnings and the Kotlin condition warning at ChatGptClient line 125 are outside this change's behavior. No dependency upgrade was made.
- The checked Gradle graph used core:test, compileDebugKotlin, compileDebugAndroidTestKotlin and lintDebug. It contained no app/test APK assembly/packaging task. The pre-existing local draft APK's SHA256 and modification time are unchanged.
- No phone/ADB use, production-data mutation, APK build/upload or live model inference occurred in this matching phase. Real-photo recognition quality, overlap/occlusion performance, exact UI layout and interruption behavior still need device/model validation.

Machine-readable evidence and source hashes: artifacts/photo-matching-validation-2026-11-25.json. Command/log: artifacts/check-photo-matching.cmd and artifacts/photo-matching-checks-2026-11-25.log. Task graph: artifacts/photo-matching-dry-run-2026-11-25.log.

## 3. Release and next actions

Last verified installation remains 0.7.2/code 13. Last delivered download remains 0.7.3/code 14, with installation/device acceptance unverified. The local 0.7.4 draft APK predates this matching work and is not a package of the current source. Do not distribute it as current. No further APK build or upload unless Pete explicitly requests one.

The next acceptance work is a real cable-machine/multifunction result, overlapping views of the same machine, visibly different similar machines, repeated-unit/rack grouping, and actual-media interruption/report publication. It needs Pete's feedback or a newly coordinated phone window. Before any installation/data-risk operation, independently verify a fresh recoverable phone-local training JSON plus referenced-original-media backup and protect Pump's stable identity and all user data. Phone remains released. Camera remains ON HOLD, cardio a FUTURE PHASE, and AI editing of existing workouts Phase 2. Further source work can proceed independently when a concrete defect or requirement is identified; do not repeat passing checks without a reason.
