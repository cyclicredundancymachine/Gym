> Pico:Gym historical storage experiment. Current Android authority is phone-local atomic JSON with one-way report copies; see [current status](../../PROJECT_STATUS.md).

# Portable folder feasibility prototype

Run from C:\Data\Applications\Gym with Node 24 (built-in libraries only):

    node --test spikes/portable-store/store.test.mjs
    node spikes/portable-store/read-folder.mjs <folder>

Validation on 22 November 2026: 11 tests passed, 0 failed, Node v24.22.1 on Windows. Tests create synthetic folders in the OS temporary directory; no real training records, photographs or credentials are used.

The reader validates hash-addressed snapshots, explicit media references, parent-linked commit markers and single-writer sequences. Payloads precede completion markers. Incomplete or corrupt revisions produce warnings and preserve the previous complete ancestor. Missing first revisions report pending, not an empty successful reconstruction. Forks raise an error. Unknown schemas and conflict files block new publication. Paths are restricted to generated namespace/digest paths. Same-process publication is serialized and stale-parent attempts are rejected.

Snapshots have schemaVersion:1, records (an object), and mediaRefs (a unique list of SHA-256 digests). File names are snapshots/<digest>.json, media/<digest>.blob and commits/<digest>.json. The .blob extension and generic records shape are prototype choices; the production schema must describe original image types/paths and validate all domain identities, units and references. Each commit lists parent, sequence, writerId, stateHash and media digests. Digests cover exact UTF-8 bytes rather than reserialized JSON.

These tests prove selected protocol properties on the Windows filesystem. They do not prove Android SAF stream durability, provider behavior, persisted grants, actual Syncthing receipt, native timers, app history semantics, token security or a complete application. AT-22 remains pending. SHA-256 detects corruption, not malicious modification or authorship. Single-writer ownership is a design constraint, not a security mechanism or multi-process lock. Independent processes and SAF writer exclusion remain native work. A production reader must validate the full domain schema and reject symlinks/provider anomalies as appropriate.

Test coverage: independent folder readback; interruption after every write; marker-before-payload arrival; truncated snapshots; unknown schema and missing ancestors; divergent complete histories; different writer rejection; conflict copies; uncommitted media references; traversal rejection; concurrent stale-parent rejection. No retention cleanup or migrations are implemented. Retain previous complete revisions.
