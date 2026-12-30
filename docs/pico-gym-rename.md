# Pico:Gym rename and publication — 2026-12-30

Pete requested the application name Pico:Gym, updated documentation, publication of the current source and public GitHub visibility. Existing repository path cyclicredundancymachine/Gym is retained; only the product name is changed. Android app_name, connected-account registration hint for new registrations, connection status instructions and browser return-page title/text now use Pico:Gym. TaskDescription already reads app_name. Android applicationId/namespace, credential registration/storage, training files/schema, internal class/theme identifiers and signing identity remain stable. Existing server-side account registrations may display the old name; no sign-out/re-registration is performed.

Current documentation was consolidated and stale stacked checkpoints replaced. Historical validation/release documents carry a rename notice while preserving exact original versions, filenames, reported labels and test scope. Original baseline documents/checksum inputs and archive snapshots are retained unchanged. All feedback IDs remain present. The equipment-link repair from 5 December is documented as implemented and source-checked, not as a production repair. No APK, phone access or production mutation occurred during the rename/publication.

Latest delivered APK is 0.7.7-recents-icon/code18 under the former name. This request does not build a renamed APK; a future explicit build must increment the version/code and verify Pico:Gym in packaged application/activity labels and task identity. Exact Recents behavior still needs coordinated device acceptance.

Public source excludes credentials, signing keys, APKs/tooling, attachments, live training/media, backups and private local artifacts. Source/audit checks and remote/visibility outcomes are recorded in PROJECT_STATUS.md and docs/github-publication.md.

## Completed verification

Rename source checks completed on 30 December 2026: 188 core tests passed, 13 Node checks passed, app/native-test Kotlin compilation passed, icon build guard passed, lint 0 errors/30 warnings and whitespace checks passed. Native tests were compiled, not executed. No APK, phone access or production mutation.

GitHub repository visibility was read back as private. Browser control stopped because URL-policy enforcement is unsupported for the current Windows browser. No visibility change was performed. The owner must use the repository Settings → General → Danger Zone → Change repository visibility → Public; do not claim public until read back. Git source publication proceeds independently.

Source publication verified: commit c20afee17a98d5c62beb3bab04877e50842fc3d4 matched remote main; remote strings.xml independently reads Pico:Gym. Visibility remained private on final connector readback. Only the public-visibility step still requires owner action.

## Public visibility completed

Public visibility verified through the GitHub connector after Pete changed the repository settings. Repository: https://github.com/cyclicredundancymachine/Gym. Source publication and public visibility are complete. Next product step is an explicitly requested APK containing the Pico:Gym rename and equipment-link repair; device acceptance remains pending.

## Direct phone update

The rename and equipment-link repair were subsequently built and installed as 0.7.8/code19 with a fresh verified backup and post-install data checks. See [release 0.7.8](release-0.7.8.md). The earlier source-only/no-APK statements describe the publication phase.
