# Contributing

This is a private, non-commercial Antiyoy HD expansion. By contributing, you agree to preserve yiotro's attribution and the non-commercial restriction described in `NOTICE_NONCOMMERCIAL.md`.

## Workflow

1. Start from `develop` and create one scoped feature branch for the active milestone.
2. Read `AGENTS.md` and the relevant documents under `docs/`.
3. Keep the change focused; avoid source moves, broad reformatting, and unrelated cleanup.
4. Run `./gradlew clean test`, `./gradlew lwjgl3:dist`, and `./gradlew checkAll`.
5. For runtime-facing changes, complete the relevant manual test checklist.
6. Open a pull request into `develop` and fill every section of the template.

`main` remains the stable upstream baseline. Do not target it with gameplay work.

## Commit guidance

Prefer reviewable commits grouped by concern, such as build/bootstrap, tests/tooling, and governance/docs. Do not commit Gradle caches, module `build/` directories, local preferences, crash logs, or operating-system metadata.

## Compatibility review

Any persisted-data change must identify its format version, deterministic encoding order, legacy read behavior, migration path, and round-trip tests. Any art change must follow `docs/ART_PIPELINE.md`.
