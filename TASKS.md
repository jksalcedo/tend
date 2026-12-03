# Tasks

These are open work items, with no scheduled delivery. Check STATE.md before changing a branch.

| Priority | Task | Acceptance criteria |
| --- | --- | --- |
| High | Run Android backup/restore verification on a disposable device or emulator | Run BackupRestoreTest. Verify a complete round trip, rollback after an injected insert failure, both backup entry points, archived contacts, legacy import, and invalid input without data loss. |
| High | Verify daily folder behavior on Android | Confirm persisted access across restart, writing with the app closed, successful rotation of the oldest eligible file, retention of manual files, and behavior after provider errors or revoked access. |
| Medium | Verify interaction logging and reminder edge cases | Exercise date picker, multiple methods, same-day merge, legacy rows, DST, concurrent saves, and first backdated logs after legacy restore. Decide how to distinguish real restored contact dates from initial placeholders before changing policy. |
| Medium | Resolve branch integration with maintainer | Review the combined branch and decide what to merge. Verify CI, upgrade behavior, and changelog on the intended base. |
| On request | Define signing and legacy format support | Agree on signing ownership and a secure process before changing signing. Require a verified mapping and synthetic fixtures before supporting any obfuscated legacy schema. |
