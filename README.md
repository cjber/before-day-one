# Before Day One

Before Day One holds a new single-player Survival world frozen at spawn while you set world rules, starting conditions, starter kit and mod settings. Choose Start Survival when you are ready and the world begins.

[![CI](https://github.com/cjber/before-day-one/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/before-day-one/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/before-day-one)](https://github.com/cjber/before-day-one/releases)

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/before-day-one)

![The preparation screen over a frozen plains field showing Day one: Noon, Clear, Traveller kit and the preparation buttons.](docs/screenshots/preparation.png)

## Play

1. Install Fabric Loader 0.20.1 or newer for Minecraft Java 1.20.1 with Fabric API. Put Fabric API and the Before Day One jar in your mods folder. Install Mod Menu if you want the Mod settings button.
2. Create a single-player Survival world. Before Day One opens as you join and freezes time, crops, mobs and player timers until you start.
3. Choose **Starting conditions** to pick when day one begins and its weather. Changes show in the frozen world behind the screen.
4. Choose **Starter kit** to pick the items you start with. The screen previews them and they are added to your inventory on Start Survival.
5. Choose **World rules** to edit any game rule, or **Rule presets** to apply a set of rules in one click. You can still edit individual rules after a preset.
6. With Mod Menu installed, choose **Mod settings** to open the settings screens provided by your other mods. Each mod controls when its settings take effect and whether they apply to other saves.
7. Choose **Start Survival** to apply the starting conditions, grant the kit and let the world tick. To come back later before starting, choose **Save and Quit to Title**. Your choices stay with the save.

## Starting conditions

Choose Morning, Noon, Sunset or Midnight for the start of day one, and Clear, Rain or Thunder for its weather. The frozen world shows the chosen time of day behind the screen. The saved time and weather are applied when you choose Start Survival.

![The starting conditions screen with Day starts: Noon and Weather: Clear over a frozen plains field in daylight.](docs/screenshots/starting-conditions.png)

## Starter kits

Kits give a small set of vanilla items on Start Survival:

| Kit | Items |
|---|---|
| Traveller kit | Bread x4, torches x8, oak planks x16, compass |
| Builder kit | Oak planks x32, cobblestone x32, stone pickaxe, stone axe, crafting table, torches x8 |
| Farmer kit | Wheat seeds x12, bone meal x8, wooden hoe, bread x2, water bucket |

No starter kit leaves your inventory empty. The screen shows the items and counts for each kit before you choose.

![The starter kit screen with Traveller kit selected and the item preview showing Bread x4, Torch x8, Oak Planks x16, Compass x1.](docs/screenshots/starter-kit.png)

## Rule presets

Rule presets set a group of vanilla game rules in one click:

- **Default rules** reset every game rule to its vanilla default.
- **Builder rules** turn keep inventory on and mob griefing, fire spread and raids off.
- **Challenging rules** turn keep inventory and natural regeneration off, with mob griefing, fire spread, raids and damage rules on.

After a preset you can open **World rules** and change any rule by hand.

![The rule presets screen with Builder rules applied and highlighted.](docs/screenshots/rule-presets.png)

## Compatibility

- Minecraft Java 1.20.1, Fabric Loader 0.20.1 or newer, Fabric API and Java 17 or newer.
- Mod Menu is optional. Without it, the Mod settings button is disabled and shows a note.
- Single-player only. The preparation screen and frozen world start only for a new single-player Survival world. Dedicated servers and existing worlds run normally.
- Opening the world to LAN is blocked while your world is frozen, then works after Start Survival.
- Preparation state and choices are stored in the save with defaults if missing. Removing the mod leaves existing worlds loadable.

![Day one in Survival at noon in a plains landscape with the Traveller kit in the hotbar after Start Survival.](docs/screenshots/day-one.png)

## Build from source

Use a Java 25 or newer JVM to run Gradle. The jar targets Java 17.

```sh
./gradlew spotlessCheck build   # format check, compile, unit tests, jar in build/libs
./gradlew runGametest           # headless Fabric game tests
./gradlew runClient             # the game with the mod loaded
scripts/capture.sh              # rebuild docs/screenshots on Xvfb from a fixed seed world
```

[Contributing](CONTRIBUTING.md) · [Security policy](https://github.com/cjber/.github/blob/main/SECURITY.md) · [MIT licence](LICENSE)
