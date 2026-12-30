> Product name update: this project is now **Pico:Gym** (formerly Gym Companion). [Current rename/status](pico-gym-rename.md). Historical release names, filenames, UI labels and verification below describe their original checkpoint.

> Historical design/validation record. Current behavior, release status and data rules are in [PROJECT_STATUS.md](../PROJECT_STATUS.md), [NEXT_SESSION_HANDOVER.md](../NEXT_SESSION_HANDOVER.md) and [DATA_PRESERVATION_POLICY.json](../DATA_PRESERVATION_POLICY.json). Older reset/build/sync instructions here are not current authorization. Local artifacts/screenshots referenced below are excluded from GitHub.

# Compact photo review — 29 November 2026

Items 4/8: Pete requested less text, closer links and less scrolling on the Nexus seated-row review screen. The pending-review view now omits the disabled Analyze again control, completed-analysis status, generic model-ready messages and repeated confirmation/footer guidance. Analysis consent/context and connection guidance remain visible before an analysis can be started. Live errors and interrupted/running/saving status remain visible. Model identification questions, specific exercise suggestions and match evidence remain available.

Photo actions share a wrapping row; candidate actions use shorter labels in a wrapping row. Links use compact padding/type with a minimum 48 dp height. Outer spacing is 4 dp, card spacing 2 dp, card padding 10 dp and preview maximum height 180 dp. Original numbering/highlight, enlargement, explicit machine confirmation, selectable movement setup requirements, manual/suggested linking, Ignore and confirmed Delete photo behavior remain. The footer is Review later. Existing native selectors were updated for the shorter labels; their behavior assertions were retained.

App/native test compilation and lint passed (0 errors/32 warnings); native checks were NOT executed, and the new layout has not been visually accepted on the phone. No new tests were added for this reversible presentation change. No core/domain/storage changes, production-data mutation, phone access or APK packaging/upload occurred. The existing 0.7.4 APK is unchanged and does not contain this layout.

Next requested APK must increment version/code and include compact review, gallery-cap removal and the broader exercise-discovery amendment. Evidence: artifacts/compact-photo-review-validation-2026-11-29.json.
