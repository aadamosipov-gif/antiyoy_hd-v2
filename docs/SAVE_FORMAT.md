# Save and level-code format

## Current upstream format

The existing exporter emits a text envelope beginning with `onliyoy_level_code`. Named sections use the form `#name:value`, and the code ends with `#`. Important sections include:

- `client_init`: level-size enum and AI version code;
- `camera`: camera state when present;
- `core_init`: world bounds and hex radius;
- `hexes`, `core_current_ids`, `player_entities`, `provinces`, `ready`;
- `rules`: ruleset identifier and ruleset version;
- `turn`, `diplomacy`, `mail_basket`, `fog`;
- optional history, editor, campaign, and pause-name sections.

Inner records use upstream comma, space, `>`, `<`, `@`, and `%` delimiters. Readers search by section name, so section order is conventional but not the only lookup mechanism. Some subsystems already carry versions (`rules` and the AI version in `client_init`), but the envelope itself has no explicit schema version in this baseline.

## Milestone 0 guarantee

Milestone 0 does not change the format. `LevelCodeRoundTripSmokeTest` checks deterministic export/import/re-export of representative core sections using the real workers. No migration is introduced.

## Rules for future changes

Before adding persisted state:

1. assign an explicit schema/section version;
2. define stable field and collection ordering;
3. keep a legacy/classic read path unless the approved milestone explicitly ends it;
4. specify defaults for missing fields and behavior for unknown versions;
5. add old-to-new load tests and deterministic round-trip tests;
6. report save impact and migration behavior in the pull request.

Never derive authoritative gameplay state only from UI state, because it cannot be serialized reliably.
