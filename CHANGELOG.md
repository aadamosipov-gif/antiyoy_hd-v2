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
- Explicit sound-worker shutdown and native sound disposal through the application lifecycle.
- Immutable upstream level-code compatibility fixture and semantic import coverage.
- Runtime atlas parser regression coverage for CRLF and LF manifests.
- Distribution-content verification for runtime build metadata and the non-commercial notice.

### Changed

- Desktop audio uses the MP3 files present in this upstream asset snapshot.
- Core source has the two minimal compatibility updates required by current libGDX: Java's standard `StringBuilder` and `InputProcessor.touchCancelled`.
- Atlas manifests are protected from Git line-ending normalization, while runtime parsing accepts CRLF and LF without truncation.
- Runtime build information is generated from the authoritative Gradle version/provenance properties.

### Removed

- Committed `.DS_Store` metadata files.
