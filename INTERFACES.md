# Interfaces

## Repository and build

- Fork: [amanfucci/tend](https://github.com/amanfucci/tend). Upstream: [jksalcedo/tend](https://github.com/jksalcedo/tend). No required sibling checkout was identified.
- Android package/application ID: `com.jksalcedo.tend`, minimum SDK 26, target 37. Read `app/build.gradle.kts`, `gradle/libs.versions.toml`, and `version.properties` for current values. Build inputs resolve from Google Maven, Maven Central, and the Gradle Plugin Portal as configured.
- The debug workflow builds with `./gradlew :app:assembleDebug --no-daemon --stacktrace`. Its GitHub Actions artifact is a ZIP named `tend-debug-<run_number>` containing the debug APK. The separate tag-release workflow includes signing and Codeberg mirroring. See STATE.md for branch availability.

## Application data contracts

- Room database `tend_database`, schema version 9 at the documented baselines. `people` contains connection fields. `check_in_history` references `people.id` and cascades on delete. History rows have ID, person ID, epoch-millisecond timestamp, nullable method text and optional note.
- Interaction-enabled branches support `CALL`, `MESSAGE`, `MEETUP`, `VIDEO_CALL`, and `OTHER`. The stored method text can be a single name or a comma-separated list. No method is represented by null. Consult `InteractionType.kt` for decoding.
- On the combined backup branch, **Export Backup** and the automatic folder worker share `ExportDataUseCase`. **Import Backup** uses `ImportDataUseCase`. Files are UTF-8 JSON. Version 1 has `version: 1`, `people: []`, and `interactionHistory: []`. See `BackupJson.kt` for exact field names and validation. History records retain input IDs, timestamps, method text and notes. References must resolve to a connection in the file. The snapshot covers connections and interaction rows. Separate app settings, tag-table definitions and photo binaries are outside this format.
- Older readable backups are arrays of connection records. Restoring a nonempty array replaces the connections and clears existing history. New versioned files require the new importer. Earlier importers expect arrays. Empty files containing a valid empty snapshot leave data untouched.
- Automatic backups use the Android folder picker and persisted URI access. The worker writes `tend_auto_backup_<local-date>_<installation-id>.json` and applies a positive retention limit defaulting to seven.
