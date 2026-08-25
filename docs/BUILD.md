# Build and run

## Supported baseline

- JDK 17 is the documented build JDK and the CI JDK.
- Gradle 8.14.5 is pinned by the committed wrapper, including the distribution checksum.
- libGDX 1.14.2 is pinned for core, FreeType, headless, and LWJGL3 artifacts.
- Production bytecode is compiled with `--release 8`.

`projectVersion` in root `gradle.properties` is the single authoritative project version. The build expands that value, together with the pinned `upstreamCommit`, into a deterministic `build-info.properties` resource consumed by `BuildInfo`; no timestamp or machine path is embedded. The distribution verifier rejects a JAR whose runtime version/provenance differs from the Gradle configuration.

The audit found no lambdas, records, modules, switch expressions, or other post-Java-8 language features in the 1,017 upstream Java files. libGDX 1.14.2 itself targets Java 8. JDK 17 is a conservative LTS build runtime, while Gradle 8.14.5 avoids imposing a Gradle 9 migration and remains compatible with modern JDKs. Only stable releases are used.

## Clean checkout commands

On Linux/macOS:

```sh
./gradlew clean test
./gradlew lwjgl3:run
./gradlew lwjgl3:dist
./gradlew checkAll
```

On Windows PowerShell:

```powershell
.\gradlew.bat clean test
.\gradlew.bat lwjgl3:run
.\gradlew.bat lwjgl3:dist
.\gradlew.bat checkAll
```

`lwjgl3:run` starts the existing game in offline/single-player development mode. `lwjgl3:dist` creates the reproducible fat JAR under `lwjgl3/build/libs/`, with runtime dependencies, assets, deterministic build metadata, and `META-INF/NOTICE_NONCOMMERCIAL.md` included. `checkAll` runs core/tool tests, atlas verification, desktop compilation, the distribution task, and distribution-content verification.

Do not run the checked-in `AtlasTextureCreator.jar` as part of a build. Use the tasks documented in `docs/ART_PIPELINE.md`.

## Upstream bootstrap deviations

The build keeps root `src/` and `assets/` in place. The only core-source deviations needed for desktop bootstrap are:

1. a build-version log at application creation;
2. a launcher-set offline-start flag consumed by the existing initial-menu selection;
3. `InputProcessor.touchCancelled`, required by current libGDX;
4. replacement of removed `com.badlogic.gdx.utils.StringBuilder` with `java.lang.StringBuilder`;
5. MP3 selection on PC because this upstream snapshot contains MP3 sounds and no OGG sounds.
6. lifecycle-owned sound worker shutdown and sound-resource disposal from `YioGdxGame.dispose()`, covering both the in-game exit request and native window close;
7. line-ending-independent atlas manifest parsing, while preserving the legacy manifest bytes in Git.

The desktop module implements the exact upstream sign-in and billing interfaces. Clipboard and URI handling are already libGDX APIs, and the default offline mode prevents an unsolicited socket attempt. No gameplay code is stubbed or replaced.
