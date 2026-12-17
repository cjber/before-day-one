# Before Day One

Before Day One is a Fabric mod for Minecraft Java Edition 1.20.1. It holds a new single-player Survival world frozen at spawn while you set world rules, starting conditions, a starter kit and compatible mod settings, then starts day one when you choose **Start Survival**.

[![CI](https://github.com/cjber/before-day-one/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/before-day-one/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/before-day-one)](https://github.com/cjber/before-day-one/releases)

Download on [Modrinth](https://modrinth.com/mod/before-day-one) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/before-day-one)

![A player holding a stone axe at a small plank and cobblestone camp with torches, a crafting table and the rest of the Builder kit laid out on a deck, under a cherry tree as the sun rises over a cherry grove ridge.](docs/screenshots/lead.png)

The first sunrise after a Midnight start, with the Builder kit set up as a small camp on a cherry grove ridge. The camp was built for the shot.

## Install

Install Fabric Loader 0.20.1 or newer for Minecraft Java Edition 1.20.1. Put Fabric API and the Before Day One jar in your `mods` folder. Mod Menu is optional; install it if you want the settings screen for Before Day One and for other mods that provide one.

## How preparation works

Create a single-player Survival world. Before Day One opens as you join and holds the world before it ticks: time, weather, crops, mobs, block updates and player timers stay where they are while you use the screens. Chunks and terrain still load around you, so you can see the world you will start in. Nothing changes until you choose **Start Survival**.

![The preparation screen over a frozen cherry grove, showing Day one: Noon, Clear, Traveller kit above the preparation buttons.](docs/screenshots/preparation.png)

The preparation screen over the frozen world, with the choices for day one under the title.

If you choose **Save and Quit to Title** before starting, your choices stay with the save and the preparation screen returns when you reopen it. Opening the world to LAN is blocked while the world is frozen, then works again after you start. Existing worlds and dedicated servers are left alone.

## Starting conditions

Choose **Starting conditions** to set when day one begins and its weather. Pick Morning, Noon, Sunset or Midnight and Clear, Rain or Thunder. The frozen world shows the chosen time of day behind the screen, and both the time and weather are applied when you choose **Start Survival**.

![The starting conditions screen with Day starts: Sunset and Weather: Clear, and a sunset sky over the frozen coast behind it.](docs/screenshots/starting-conditions.png)

Choosing Sunset changes the sky behind the screen straight away.

## Starter kits

Choose **Starter kit** to start Survival with a small set of vanilla items. The screen shows the items and their counts before you choose, with each name on hover, and the kit is added to your inventory when you choose **Start Survival**. Any items that do not fit in your inventory are dropped at your feet.

| Kit | Items |
|---|---|
| No starter kit | Nothing |
| Traveller kit | Bread x4, torches x8, oak planks x16, compass x1 |
| Builder kit | Oak planks x32, cobblestone x32, stone pickaxe x1, stone axe x1, crafting table x1, torches x8 |
| Farmer kit | Wheat seeds x12, bone meal x8, wooden hoe x1, bread x2, water bucket x1 |

![The starter kit screen with Traveller kit selected and its bread, torches, oak planks and compass shown in a hotbar.](docs/screenshots/starter-kit.png)

The Starter kit screen with the Traveller kit selected.

## World rules and presets

Choose **World rules** to open the game's rule editor and change any rule by hand. Choose **Rule presets** to set a group of rules in one click:

- **Default rules** resets every game rule to its vanilla value.
- **Builder rules** starts from the vanilla rules, then turns keep inventory on and turns mob griefing, fire spread and raids off.
- **Challenging rules** starts from the vanilla rules, then turns keep inventory, natural regeneration and immediate respawn off, and turns mob griefing, fire spread, raids, damage rules, insomnia, patrols and traders on.

Every rule stays editable from **World rules** after you apply a preset.

![The rule presets screen with Builder rules applied and a description beside each preset.](docs/screenshots/rule-presets.png)

The Rule presets screen with Builder rules applied.

![The game's rule editor, opened from World rules after applying Builder rules, with a list of rules and their values.](docs/screenshots/world-rules.png)

World rules opens the full rule editor. Here Builder rules have turned Keep inventory after death on.

## Configuration

The mod writes `config/before-dayone.json` the first time a new single-player Survival world opens. It works without editing the file. Change the file or use the **Before Day One settings** screen from Mod Menu, and the values apply to the next new world you create. Existing saves keep their own choices.

| Field | Default | Meaning |
|---|---|---|
| `prepareNewWorlds` | `true` | Whether a new single-player Survival world opens the preparation screen. Turn this off to start new worlds without stopping at spawn. |
| `startTime` | `"morning"` | Default starting condition: `morning`, `noon`, `sunset` or `midnight`. |
| `weather` | `"clear"` | Default starting weather: `clear`, `rain` or `thunder`. |
| `starterKit` | `"none"` | Default starter kit: `none`, `traveller`, `builder` or `farmer`. |

Unknown values fall back to the default for that field, and choice names ignore case and surrounding spaces. The Mod Menu screen has the same settings.

![The Before Day One settings screen with default start time Noon and default starter kit Traveller kit.](docs/screenshots/settings.png)

The Before Day One settings screen with defaults selected for new worlds.

## Mod settings

With Mod Menu installed, choose **Mod settings** on the preparation screen to open Mod Menu and change compatible mods before the world starts. Each mod controls whether its settings take effect immediately, need a restart, or apply to other saves. Without Mod Menu, the button is disabled and labelled as needing Mod Menu.

## Compatibility

- Minecraft Java Edition 1.20.1, Fabric Loader 0.20.1 or newer, Fabric API and Java 17 or newer.
- Single-player only. The preparation screen and frozen world start only for a new single-player Survival world. Dedicated servers and existing worlds run normally.
- Opening the world to LAN is blocked while frozen and works after **Start Survival**.
- Preparation state and choices are stored in the save with defaults if missing. Removing the mod leaves worlds loadable.
- Mod Menu is optional. It provides the **Mod settings** button in preparation and the **Before Day One settings** screen for defaults.

## Build from source

Use a Java 25 or newer JVM to run Gradle. The jar targets Java 17.

```sh
./gradlew spotlessApply         # format the Java sources
./gradlew build runGametest     # format check, compile, unit tests, jar and headless game tests
./gradlew runClient             # the game with the mod loaded
scripts/capture.sh              # rebuild docs/screenshots on Xvfb from a fixed seed world
```

Rules, config parsing and the choice tables live apart from loader types with unit tests under `src/test`. World behaviour is covered by Fabric game tests under `src/gametest`. The capture script runs the client on its own Xvfb display with muted audio and writes the PNGs to `docs/screenshots/`.

## Licence

MIT. See [LICENSE](LICENSE).

[Contributing](CONTRIBUTING.md) · [Security policy](https://github.com/cjber/.github/blob/main/SECURITY.md)
