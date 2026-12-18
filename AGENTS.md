# Before Day One

Before Day One is a Fabric mod for Minecraft 1.20.1 (Java 17) that freezes a new single-player Survival world at spawn while you choose world rules, starting conditions, a starter kit and mod settings before day one. It answers https://peon.gg/requests/26.

## Commands

```sh
./gradlew spotlessApply                      # format (google-java-format)
./gradlew --no-daemon build runGametest      # gate: format check, compile, unit tests, jar, headless game tests
./gradlew runClient                          # the game with the mod loaded
scripts/capture.sh                           # rebuild docs/screenshots on Xvfb with muted audio from a fixed seed world
```

Use a Java 25 or newer JVM to run Gradle; the jar targets Java 17. Release: set `version` in `gradle.properties`, move the `## [Unreleased]` notes under `## [x.y.z]` in `CHANGELOG.md`, merge to `main`, then push a signed `vX.Y.Z` tag. `release.yml` checks the tag against `gradle.properties` and `fabric.mod.json`, builds the jar, publishes the GitHub release with notes from `CHANGELOG.md`, and uploads to CurseForge when `CURSEFORGE_TOKEN` is set. The store copy is `docs/store.md` and `docs/store.json`; `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.

## Conventions

- Common code (`src/main`) never imports client classes; client-only code lives in `src/client`.
- Starting time, weather, starter kit and preset tables stay free of Minecraft types in `StartTime`, `StartWeather`, `StarterKit`, `WorldRule` and `RulePreset` so JUnit covers them. Minecraft adapters live in `StarterKitItems`, `RulePresets` and `Preparation`.
- Config parsing and file IO stay free of Minecraft types in `ModConfig` and `ModConfigFile`; the file is `config/before-dayone.json` and every invalid field falls back to its default. `MinecraftServerMixin` reads it when a new single-player Survival world is created, and the Mod Menu `ConfigScreen` edits it.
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
