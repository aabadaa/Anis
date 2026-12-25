# Tasks

- [x] Data and domain: `whats-new.json`, `VersionNotes`, `GitHubReleases.notes`, `UpdateRepository.whatsNew`. Verified: unit tests.
- [x] Presentation: the bead ring and the What's new list, strings (English, Arabic). Verified: unit test of the ViewModel, on the emulator with a local copy of the notes.
- [x] Release workflow: fail when `whats-new.json` has no lines for the tag. Verified: the jq check run by hand.
- [ ] Read the notes of a published release from GitHub. Verified: on a watch, once a release has `whats-new.json`.
