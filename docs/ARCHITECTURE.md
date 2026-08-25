# Architecture

## Repository layout

The upstream snapshot intentionally placed all Java under root `src/` and all runtime data under root `assets/`. Milestone 0 preserves that layout:

- `core` maps its main Java source set to root `src/` and resources to root `assets/`.
- `lwjgl3` contains only desktop startup and platform implementations.
- `tools` contains build-time atlas code and is not shipped as gameplay code.
- `core/src/test` contains automated tests without replacing upstream `src/.../game/tests` simulation classes.

This mapping avoids moving or rewriting more than one thousand upstream Java files and hundreds of assets.

## Runtime boundaries

`YioGdxGame` is the libGDX application listener and owns the game, view, menu, loading, sound, and network roots. `GameController`/`ObjectsLayer` bridge the runtime to the `CoreModel`. The core model owns hexes, entities, provinces, turns, events, rulesets, diplomacy, and encoding state. Menus and views present or manipulate that state; they must not become the sole owner of gameplay state.

The desktop launcher uses the actual upstream platform contract:

| Concern | Existing contract | Desktop behavior |
| --- | --- | --- |
| Sign-in | `ISignInManagerYio` | Ready no-token provider; unused in default offline mode |
| Billing | `IBillingManagerYio` | Explicit no-store implementation |
| Clipboard | libGDX `Gdx.app.getClipboard()` | Supplied by LWJGL3 |
| URI/network | libGDX `Gdx.net` and JDK sockets | URI support is supplied by LWJGL3; socket connection is bypassed by offline startup |
| Audio | `SoundManager` | Uses committed MP3 assets on PC |

## Desktop startup

`Lwjgl3Launcher` sets `PlatformType.pc`, installs the two desktop platform managers, enables offline startup, configures a 1280×720 resizable window, and passes the unmodified zero-argument `YioGdxGame` instance to LWJGL3. After resource initialization, the existing menu controller enters the existing main lobby without attempting the hard-coded upstream server.

No gameplay rules, entities, AI, terrain, resources, or diplomacy behavior are introduced by this bootstrap.
