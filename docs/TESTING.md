# Testing

## Automated verification

Run the independent test baseline:

```sh
./gradlew clean test
```

Run the complete Milestone 0 gate:

```sh
./gradlew checkAll
```

The core test suite includes:

- a headless libGDX backend smoke test for core initialization-safe utilities;
- a deterministic level-code smoke test that exports a small core model, loads the existing core sections through the real import workers, and verifies exact re-export.

The tools suite tests deterministic atlas ordering/layout and pixel verification. `checkAll` also compiles the LWJGL3 launcher and builds its distribution. HTML results are written under each module's `build/reports/tests/test/` directory.

## Existing upstream simulations

The classes under `src/yio/tro/onliyoy/game/tests/` remain production/debug harnesses tied to a fully initialized graphical `GameController`; they are not JUnit tests and were not deleted or rewritten. To expose them through the existing UI:

1. run `./gradlew lwjgl3:run`;
2. wait for the main menu;
3. press `0` on the number row to open the existing debug test scene;
4. choose the intended simulation and supply an iteration count when requested.

These simulations may be long-running and may affect local preferences. Record the selected class, iteration count, platform, duration, and result in the pull request. They are intentionally not part of CI because they depend on graphical/application state and some are large stress fixtures.

## Graphical testing

Compilation and headless success do not prove a window can open. For desktop-facing work, run `lwjgl3:run` on a machine with a display, confirm the build string appears in the console, and complete `docs/manual-test-m0.md`. CI does not use Xvfb because the stable gate does not require a graphical smoke path.
