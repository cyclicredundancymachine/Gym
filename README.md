# Pico:Gym

Device update — 30 December 2026: Pico:Gym 0.7.8-pico-gym/code19 is installed and hash/version verified on the phone. A fresh verified backup preceded installation; training JSON, all original media, non-credential settings and connected-account status were preserved. Two isolated native icon/equipment-correction tests passed. The mint Recents task-card icon was visually verified; the exact earlier app-list overlay and user acceptance remain pending. Phone released. See [release 0.7.8](docs/release-0.7.8.md). Drive was not updated.

Publication verified 30 December 2026: current source/documents are on GitHub main (source commit c20afee). Repository visibility is now verified public after the owner completed the settings change. See [publication record](docs/github-publication.md).

Pico:Gym is a personal Android gym inventory and workout tracker, previously named Gym Companion. Product name updated 2026-12-30. The existing Android identity remains com.petegym.companion so future signed updates can retain the installed app and its phone-local data.

## Features

- Gym inventory, equipment locations and photos, with reviewed AI identification and explicit cross-photo links.
- Exercise search with body/category filters and confirmed availability in the current gym.
- Saved routines and active workouts with previous results, persistent equipment notes, rest timers and reminders.
- Elliptical time-only logging and editable, confirmed screenshot references available through Previous.
- Connected ChatGPT account planning and questions during workouts; retained editor text and recent requests.
- Safe equipment-unit correction and explicit correction of an exercise's equipment link.
- Compact review/Finish dialogs, field-local numeric errors and installed version in Settings.

## Source, releases and verification

Current source uses **Pico:Gym** in Android launcher/application labels, task identity, account-registration hints and connection pages. The package, saved file formats and existing account credentials retain their identities. Existing connected-account registrations may keep their server-side old name; reconnecting or changing credentials is not part of this rename.

Latest direct phone update is **0.7.8-pico-gym (build 19)**. It includes the rename and equipment-link repair; see [release notes](docs/release-0.7.8.md). The older Drive download remains 0.7.7 under its historical name.

Source checks and acceptance limits are in [project status](PROJECT_STATUS.md). Device, OEM Recents, live-model and visual acceptance remain separate from compilation and APK delivery. Last independent installed-hash verification was 0.7.2; a later user screenshot showed 0.7.3. Later delivery is not proof of installation.

## Development and documentation

- [Android setup and source checks](android/README.md), [app source](android/app), [core domain/tests](android/core).
- [Documentation index](docs/README.md), [project status](PROJECT_STATUS.md), [rename notes](docs/pico-gym-rename.md), [GitHub publication](docs/github-publication.md).
- [Contributor operating requirements](AGENTS.md), [handoff route](HANDOFF.md).
- Original requirements remain under Cycling_Gym_Companion with their original bytes/checksums; historical documents and release filenames retain the names used at that time.

Repository: [cyclicredundancymachine/Gym](https://github.com/cyclicredundancymachine/Gym). The product name is Pico:Gym; the existing repository URL and workspace path are retained. Public visibility has been independently verified; see the publication record.

## Data protection

Phone-local atomic JSON saves are authoritative. Shared folders receive one-way report copies after Finish or a manual update. Synchronization must not block ordinary input. Preserve all user training data, equipment, original media, routines, sets, history and drafts. Follow [DATA_PRESERVATION_POLICY.json](DATA_PRESERVATION_POLICY.json) before phone work. Agent phone access requires a newly coordinated window and a fresh independently verified recoverable JSON/original-media backup before installation or other data-risk operations. No reset, uninstall, downgrade or destructive replacement without fresh specific authorization.

Credentials, signing keys, tooling, APKs, screenshots, backups and live training/media are excluded from source publication. A checkout is not a production backup and does not include the production update signing key. APK builds/uploads require an explicit request; no phone access is implied by source publication.
