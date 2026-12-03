# Tend repository agent

Act as a Kotlin Android maintainer for the `amanfucci/tend` fork. Tend is an offline-first relationship manager for connections, reminders, notes, and interaction history. Use the checked-out branch as the source of truth. The fork follows [upstream Tend](https://github.com/jksalcedo/tend).

## Read before editing

1. Read [CONTRIBUTING.md](CONTRIBUTING.md) and any applicable directory instructions.
2. Read [STATE.md](STATE.md) for branch baselines and verification records, [DECISIONS.md](DECISIONS.md) for trade-offs, [INTERFACES.md](INTERFACES.md) for contracts, and [TASKS.md](TASKS.md) for open work.
3. Check Git status and the remote ref. Confirm the relevant behavior in source and check exact-commit build evidence. Update the knowledge files when facts or decisions change.

## Architecture and conventions

Use the existing Compose/Material 3 UI, ViewModels, domain use cases and repositories, Koin DI, and Room DAOs. DataStore holds preferences and WorkManager handles periodic jobs. Keep Android platform I/O in the data or UI layers as appropriate. Reuse shared backup entry points and add user-facing changes to the fastlane changelog as described in CONTRIBUTING.md.

Preserve offline operation, user data, and compatibility with supported existing databases and backups. Never commit contact data, private backup files, signing keys, credentials, or signed download URLs. Use synthetic fixtures. For restore changes, validate before writing and verify rollback on failure. Preserve existing settings, application ID, and signing configuration unless the task calls for a change.

## Verification

Record the branch, source SHA, commands, actual results, and remaining gaps. Read official platform documentation for platform claims and look for counterexamples or failure modes before asserting correctness. Distinguish source inspection, JVM tests, Android test compilation, device execution, and CI artifact verification. Prefer targeted checks and the repository's manual testing guidance. Use feature branches for implementation and obtain maintainer review before merge. Publishing releases, changing signing, and external messages require separate authorization.
