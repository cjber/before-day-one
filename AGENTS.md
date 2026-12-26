# Before Day One

Before Day One is a multiloader mod for Minecraft 1.20.1, 1.21.1, 1.21.11 and 26.4.1 (Fabric, Forge and NeoForge) that freezes a new single-player Survival world at spawn while you choose world rules, starting conditions, a starter kit and mod settings before day one. It answers https://peon.gg/requests/26.

## Commands

```sh
./gradlew spotlessApply                      # format (google-java-format)
./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest  # one cell: compile, unit tests, jar, headless game tests
./gradlew :fabric:1.21.1:runClient           # the game with the mod loaded
xvfb-run -n "$((400 + RANDOM % 400))" -a ./gradlew :fabric:1.21.11:runClientGametest  # draws every mod screen in a real client (1.21.11 and 26.4.1)
scripts/capture.sh                           # rebuild docs/screenshots on Xvfb with muted audio from a fixed seed world
```

Run Gradle on JDK 25 or newer, with JDK 17 for 1.20.1 and JDK 21 for 1.21.1 and 1.21.11 also installed: tests and game runs use the Java each Minecraft version targets. Cells are `:fabric:<version>`, `:forge:1.20.1` and `:neoforge:<version>` for 1.20.1 Fabric/Forge, 1.21.1 Fabric/NeoForge, 1.21.11 Fabric/NeoForge and 26.4.1 Fabric/NeoForge; the unit tests live in `:<version>:test`. The game tests share `src/gametest` with loader wrappers in `fabric/`, `forge/` and `neoforge/`; the client game tests are in `fabric/src/clientGametest`. Release: set `mod_version` in `gradle.properties`, move the `## [Unreleased]` notes under `## [x.y.z]` in `CHANGELOG.md`, merge to `main`, then push a signed `vX.Y.Z` tag. `release.yml` checks the tag against `gradle.properties` and `fabric.mod.json`, builds and tests all eight cells, verifies all eight jars, publishes the GitHub release with notes from `CHANGELOG.md`, and uploads to CurseForge and Modrinth when their tokens are set. The store copy is `docs/store.md` and `docs/store.json`; `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.

## Conventions

- Shared code lives under `src/main`; client UI lives in `dev.cjber.beforedayone.client` behind `UiCanvas` and `ClientPlatform`, so shared code imports no loader classes. Loader implementations and metadata live in `fabric/src/main`, `forge/src/main` and `neoforge/src/main`.
- Version differences live behind Stonecutter `//?` markers, mostly in `Compat` and `Ids`; per-version data packs live in `src/main/resources-<minecraft>`.
- Starting time, weather, starter kit and preset tables stay free of Minecraft types in `StartTime`, `StartWeather`, `StarterKit`, `WorldRule` and `RulePreset` so JUnit covers them. Minecraft adapters live in `StarterKitItems`, `RulePresets` and `Preparation`.
- Config parsing and file IO stay free of Minecraft types in `ModConfig` and `ModConfigFile`; the file is `config/before-dayone.json` and every invalid field falls back to its default. `MinecraftServerMixin` reads it when a new single-player Survival world is created, and the client `ConfigScreen` edits it from preparation or Mod Menu.
- The starting camp: `CampLayout` (the ring of offsets, free of Minecraft types, JUnit-tested) and `Camp` (finds level ground and places the campfire, `SupplyCrateBlock` and `BedrollBlock`). The blocks register in `ModBlocks`; their art is hand-placed 16x16 pixels (see `THIRD_PARTY.md`). With no level ground the kit goes to the inventory.
- Preparation state lives in `Preparation` under the `beforedayone` persistent state key, with a default for every field, so removing the mod leaves saves loadable.
- Each mixin states why the loader API cannot do the job.
- Every player-facing change adds a bullet under `## [Unreleased]` in CHANGELOG.md.

## Standards

- `repo-standards`: RS-* requirements for cjber repositories; `audit.py` checks this repo. Settings RS-15 to RS-18 are managed outside the repo.
- `game-mod`: MOD-* requirements for cjber game mods.
- `minecraft-mod`: Fabric commands, tests, CI and release layout.

## Waivers

None.
