# Repository working agreement

These rules apply to every contributor and automated coding agent in this repository.

## Branch and scope policy

- Keep `main` as the stable upstream baseline.
- Use `develop` as the integration branch.
- Use one feature branch per milestone; do not push gameplay changes directly to `main`.
- Keep each pull request within its stated milestone. Do not perform unrelated refactors, formatting sweeps, or file moves.
- Preserve upstream attribution and the non-commercial restriction in `README.md` and `NOTICE_NONCOMMERCIAL.md`.

## Architecture and compatibility

- Gameplay state must live in the model/domain layer; it must never be owned only by UI code.
- Serialization must be deterministic and explicitly versioned before new persisted fields or sections are introduced.
- Preserve legacy/classic behavior and compatibility unless an approved milestone explicitly changes it.
- Treat existing level codes and saves as compatibility inputs. Document migration, fallback, and round-trip effects.
- Keep desktop offline/single-player startup as the safe development default unless a scoped milestone says otherwise.

## Art pipeline

- Do not add final generated art without an approved art manifest recording source, prompt/process, ownership, review, and target asset names.
- Never edit a packed `atlas_texture.png` or its packed coordinates manually.
- Change source sprites, then use `./gradlew atlasRebuild` and `./gradlew atlasVerify`; review visual and binary diffs.
- Do not replace original game art as part of unrelated work.

## Pull requests

Every pull request must report:

- exact tests run and their results;
- save/serialization impact, including compatibility and migrations;
- performance impact, including “not measured/no expected impact” when appropriate;
- art impact, including atlas/manifest changes or “none.”

Use `./gradlew checkAll` before review. If a graphical path changed, also complete the applicable manual checklist. Never claim a graphical runtime passed when only compilation or headless tests ran.
