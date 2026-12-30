> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Native portable metadata format, version 1

The selected Android document-tree folder is the working authority. No private database or export-only substitute is used. Private preferences contain only the selected URI and this device's last verified commit hint. The hint detects a temporarily missing/older view; it cannot reconstruct or replace training data. No AI credentials are involved in this slice.

Each save publishes a complete UTF-8 GymState JSON snapshot as state-<SHA256>.json, then a commit-<SHA256>.json marker. SHA-256 covers exact file bytes. A partially written, uncommitted snapshot is preserved; a retry may create state-<SHA256>-<32 hex UUID>.json. The commit's stateFile selects that exact copy. Both snapshot and marker are independently reopened before a save is acknowledged. No atomic rename or folder-wide transaction is assumed.

Commit fields: schemaVersion=1, parent (previous commit hash or null at sequence1), sequence, writerId (logical single-writer identity), stateHash and stateFile. Readers verify the marker filename/hash, schema, snapshot filename/hash, complete parent chain, writer continuity and domain relationships. A marker arriving before its payload is incomplete, not an empty state. A previous complete ancestor remains readable, with a visible read-only warning. Unknown schemas, corrupt referenced files and conflict copies block new writes; multiple complete heads raise a conflict. New writes require the exact previously loaded head.

GymState fields: schemaVersion=1; selectedGymId; gyms; equipment; exercises; routines; sessions; draft; dailyCondition. Default values are explicitly serialized by the Android writer. All identities are stable UUID strings. Timestamps are ISO-8601 UTC instants; date labels use the viewing device's local calendar.

| Record | Meaning |
| --- | --- |
| Gym | Stable id, name, address, notes, archived flag. Archive never deletes records. |
| Equipment | Physical machine id, gymId, name, exerciseId, LB/KG/LEVEL scale, notes, area. First slice maps one exercise per machine; multi-exercise mappings remain future work. |
| Exercise | Separate movement id and name. Matching names may share exercise identity; equipment identities never merge. |
| Routine | Stable id/name/gymId and reusable items with targets. Targets cannot carry completion timestamps. |
| DraftSession | Stable id, gym/routine references, gym-name snapshot, start instant and independent SessionItems. Draft set rows retain entered values and explicit completion timestamps. |
| SessionItem | Exercise/equipment references plus name, units, notes and area snapshots, and planned set rows. |
| FinishedSession | Start/finish instants, gym-name snapshot, full planned context and a separate completed list containing only checked rows. |
| CompletedEntry | Stable row id, session item/exercise/equipment identity, historical names/scale, load string, reps string and completion instant. |

Mass values accept nonnegative decimal strings. LEVEL accepts nonnegative whole numbers and is never converted to mass. Pete explicitly uses Level0 for bodyweight-only work; no new load mode or schema is introduced. Repetitions must be positive whole numbers to complete a set. Draft fields may be blank; blank values cannot be completed. Checked rows must be unchecked before correcting/removing them. Entirely unchecked workouts require explicit discard and do not record a visit. A saved routine and its session copy remain separate; adding/removing membership permanently requires the explicit Update saved routine action.

Name/note/location corrections retain record IDs and completed snapshots. Correcting the shared Exercise name updates current uses of that exercise ID without merging other IDs. A resistance-scale edit applies to future entries only, leaves completed values/units untouched and clears load targets for that physical machine while keeping repetition targets and routine/set IDs. Changing units is blocked while that machine is in an active draft. Prior results in a different scale are displayed with their original unit and are not silently used as new-scale prefill.

Kotlin GymDomain.validate is the full relationship/numeric/timestamp validator. scripts/read-gym-folder.mjs is an independent, read-only Windows/Node reader checking byte integrity, chain completeness and major references; it is not a substitute for the full Kotlin validator. Example:

    node scripts/read-gym-folder.mjs C:\path\to\received\folder

The application serializes writes across activity instances in one process, rejects stale heads and never silently merges external writers. Multi-process/device semantic merging is not implemented. All previous revisions remain retained; no pruning, compaction or conflict-file deletion occurs. Full-snapshot validation and retention need a measured scaling/retention pass before large histories. Photos, cardio, native rest timers and AI records are outside this first format slice; do not infer they are implemented from the format's extensibility.

Host fault-injection tests verify interruption, corrupt snapshots, reordered arrivals, unknown schemas, stale heads, fork conflicts and uncommitted-blob recovery. Actual SAF provider durability, persisted permission/revocation and Syncthing receiver evidence still require the selected phone/folder. A host fixture is not real sync evidence.
