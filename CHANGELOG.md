# Changelog

All notable fork changes are recorded here. Upstream history before the fork baseline remains in Git and is identified by the annotated tag `upstream-yiotro-120bd3c`.

## Unreleased

### Added

- Gradle wrapper and multi-module `core`, `lwjgl3`, and `tools` build.
- Offline-first LWJGL3 launcher and desktop sign-in/billing implementations.
- Headless JUnit smoke tests and level-code export/import round-trip coverage.
- Deterministic atlas verification/rebuild tooling.
- Ubuntu/Windows continuous integration and project governance documentation.
- Startup build/version logging.

### Changed

- Desktop audio uses the MP3 files present in this upstream asset snapshot.
- Core source has the two minimal compatibility updates required by current libGDX: Java's standard `StringBuilder` and `InputProcessor.touchCancelled`.

### Removed

- Committed `.DS_Store` metadata files.
