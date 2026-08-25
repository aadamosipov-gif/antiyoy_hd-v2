# Milestone 0 manual desktop smoke test

Record OS, JDK, commit, window scale, and the exact result of each step. Start from a clean checkout with no prior build output.

1. Run `./gradlew clean test` and confirm it succeeds.
2. Run `./gradlew lwjgl3:run` on a machine with a working graphical display.
3. Confirm a responsive **Antiyoy HD** window opens, the console prints the build/upstream version, and the existing main menu appears without a server connection attempt.
4. From the main menu choose the existing offline/single-player flow.
5. Create a **small** single-player game using existing/default rules and existing units only.
6. Play several turns: select provinces/units, perform ordinary legal moves or builds, and end at least three turns. Note any visual, audio, input, or exception issue.
7. Open the pause menu and save to an ordinary save slot. Record the slot name.
8. Return to the menu through the existing UI.
9. Open the load flow and load the same slot. Confirm map, turn, ownership, money, and visible pieces match the saved state.
10. Return to the main menu again through the existing UI.
11. Exit using the in-game quit/exit control. Confirm the window closes without an exception or orphaned process.
12. Run `./gradlew lwjgl3:dist` and `./gradlew checkAll`; confirm both succeed.
13. Run `git status --short`; confirm the build and runtime created no uncommitted files.

A compile-only or headless-only run is not a substitute for steps 2–11.

## Recorded Windows result — 2026-08-25

The tester reported the following observations from a real Windows desktop run of the Milestone 0 build.

### PASS

- The real Windows desktop build launched successfully.
- The game rendered correctly and remained responsive.
- Existing single-player gameplay was observed and appeared normal.
- No obvious rendering problems were observed.
- No obvious input problems were observed.

### Unresolved — not reported as tested

- Playing at least three turns.
- Completing at least one normal move or build action.
- Creating a manual save.
- Returning to the main menu through the game UI.
- Loading the same manual save.
- Verifying that turn, map, ownership, money, units, and buildings remained correct after loading.
- Exiting cleanly through the game UI.

The exact JDK, commit displayed by the build log, window scale, save slot, and detailed step-by-step observations were not supplied with this result. The unresolved items must not be treated as passes.
