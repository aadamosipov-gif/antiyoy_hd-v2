# Art and atlas pipeline

## Audit result

The upstream `AtlasTextureCreator.jar` appears in:

- `assets/game/atlas/`;
- `assets/game/rough_atlas/`;
- `assets/menu/gameplay/`.

All three copies are identical (SHA-256 `2fe648cd7fd9cf4f1019ebd4d8178dc5a0a06427158ceefcbab3540bf52fa086`). The manifest names `FirstInterface` as its main class; its bytecode targets Java 8. It is a Swing-only GUI with no CLI. Its button sorts sprites by descending height, packs rows with a one-pixel gap, and overwrites `atlas_texture.png` plus `atlas_structure.txt`. Equal-height ordering depends on filesystem enumeration, so the JAR is not suitable for headless reproducible builds.

## Reproducible tasks

Verify every atlas without modifying files:

```sh
./gradlew atlasVerify
```

Rebuild the three directories that contain source sprites:

```sh
./gradlew atlasRebuild
./gradlew atlasVerify
```

The replacement sorts by descending height then filename, applies the upstream one-pixel packing rule, preserves `compression` and `rows`, renders with Java ARGB/ImageIO, and compares decoded pixels rather than encoder metadata. The verification task also checks every packed-only entry stays inside its texture bounds.

The nine directories under `assets/game/skins/` contain only packed textures and structures, not their source sprites. They can be structurally validated but cannot be regenerated from this checkout. Obtain and approve their source asset set before changing those atlases.

Legacy `atlas_structure.txt` files are CRLF byte sequences. A specific `.gitattributes` rule marks every `assets/**/atlas_structure.txt` as `-text`, so checkout/staging does not normalize those committed bytes. The runtime parser and replacement atlas tool both accept CRLF and LF without truncating coordinates or dimensions; parser regressions cover `rows=1024` and an entry height of `160` in both forms.

## Change policy

- Never hand-edit `atlas_texture.png` or packed coordinates.
- Start with reviewed source sprites and an approved art manifest.
- Run `atlasRebuild`, review changes to both PNG and structure, then run `atlasVerify` and the game smoke checklist.
- Do not use `AtlasTextureCreator.jar` for committed output; retain it only as upstream provenance until a separate approved cleanup removes it.
- Do not replace original art or add final generated art without the approval and provenance required by `AGENTS.md`.
